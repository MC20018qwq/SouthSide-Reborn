#include "LoginWindow.h"
#include "NativeAuth.h"
#include "CredentialStore.h"
#include <jni.h>
#include <atomic>
#include <iostream>
#include <memory>
#include <mutex>
#include <stdexcept>
#include <unordered_map>

namespace southside::auth {
namespace {
JavaVM* runtime = nullptr;
class Environment {
public:
    JNIEnv* env = nullptr;
    bool attached = false;
    Environment() {
        const auto result = runtime->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6);
        if (result == JNI_OK) return;
        if (result != JNI_EDETACHED || runtime->AttachCurrentThread(reinterpret_cast<void**>(&env), nullptr) != JNI_OK)
            throw std::runtime_error("AttachCurrentThread failed");
        attached = true;
    }
    ~Environment() { if (attached) runtime->DetachCurrentThread(); }
    void clearException() {
        if (env->ExceptionCheck()) { env->ExceptionDescribe(); env->ExceptionClear(); }
    }
};
struct Session : std::enable_shared_from_this<Session> {
    jobject transport = nullptr;
    jmethodID connectMethod = nullptr, sendMethod = nullptr, deliverMethod = nullptr;
    std::mutex mutex;
    std::optional<std::string> firstPacket;
    std::unique_ptr<NativeAuth> auth;

    void initialize() {
        // A registry handle replaces the original single global state. Weak
        // captures avoid cycles; workers hold the session while they finish.
        const auto weak = weak_from_this();
        auth = std::make_unique<NativeAuth>(
            [weak](const std::string& endpoint, const std::string& packet) {
                if (auto self = weak.lock()) self->connect(endpoint, packet);
            }, [weak](const std::string& packet) {
                if (auto self = weak.lock()) return self->send(packet);
                return false;
            }, [weak](int type, const std::string& payload) {
                if (auto self = weak.lock()) self->deliver(type, payload);
            });
    }
    void connect(const std::string& endpoint, const std::string& packet) {
        { std::lock_guard lock(mutex); firstPacket = packet; }
        Environment access;
        jstring url = access.env->NewStringUTF(endpoint.c_str());
        if (url) access.env->CallVoidMethod(transport, connectMethod, url);
        const bool failed = !url || access.env->ExceptionCheck();
        access.clearException();
        if (url) access.env->DeleteLocalRef(url);
        if (failed) {
            std::lock_guard lock(mutex);
            firstPacket.reset();
            throw std::runtime_error("Java WebSocket connection failed");
        }
    }
    bool send(const std::string& packet) {
        Environment access;
        const auto text = access.env->NewStringUTF(packet.c_str());
        const bool accepted = text && access.env->CallBooleanMethod(transport, sendMethod, text) == JNI_TRUE;
        access.clearException();
        if (text) access.env->DeleteLocalRef(text);
        return accepted;
    }
    void deliver(int type, const std::string& payload) {
        Environment access;
        const auto size = static_cast<jsize>(payload.size());
        const auto bytes = access.env->NewByteArray(size);
        if (bytes) {
            access.env->SetByteArrayRegion(bytes, 0, size, reinterpret_cast<const jbyte*>(payload.data()));
            if (!access.env->ExceptionCheck()) access.env->CallVoidMethod(transport, deliverMethod, type, bytes);
            access.env->DeleteLocalRef(bytes);
        }
        access.clearException();
    }
    void opened() {
        std::optional<std::string> packet;
        { std::lock_guard lock(mutex); packet = std::move(firstPacket); firstPacket.reset(); }
        if (!packet || !send(*packet)) auth->disconnected();
    }
    ~Session() {
        if (!transport) return;
        try { Environment access; access.env->DeleteGlobalRef(transport); } catch (...) {}
    }
};
std::mutex sessionsMutex;
std::unordered_map<jlong, std::shared_ptr<Session>> sessions;
std::atomic<jlong> nextHandle{1};
std::shared_ptr<Session> session(jlong handle) {
    std::lock_guard lock(sessionsMutex);
    const auto found = sessions.find(handle);
    return found == sessions.end() ? nullptr : found->second;
}
void throwJava(JNIEnv* env, const char* message) {
    if (env->ExceptionCheck()) return;
    auto type = env->FindClass("java/lang/IllegalStateException");
    if (type) { env->ThrowNew(type, message); env->DeleteLocalRef(type); }
}
std::string stringBytes(JNIEnv* env, jstring value) {
    if (!value) throw std::invalid_argument("Null native string");
    const char* text = env->GetStringUTFChars(value, nullptr);
    if (!text) throw std::runtime_error("GetStringUTFChars failed");
    std::string result(text, env->GetStringUTFLength(value));
    env->ReleaseStringUTFChars(value, text);
    return result;
}
}
}

extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void*) {
    southside::auth::runtime = vm;
    return JNI_VERSION_1_6;
}

extern "C" JNIEXPORT jlong JNICALL
Java_wtf_southside_NativeWebsocketClient_create0(JNIEnv* env, jobject object) {
    using namespace southside::auth;
    try {
        auto self = std::make_shared<Session>();
        self->transport = env->NewGlobalRef(object);
        auto type = env->GetObjectClass(object);
        self->connectMethod = env->GetMethodID(type, "connectTransport", "(Ljava/lang/String;)V");
        self->sendMethod = env->GetMethodID(type, "sendServerMessage", "(Ljava/lang/String;)Z");
        self->deliverMethod = env->GetMethodID(type, "receiveApplicationPacket", "(I[B)V");
        env->DeleteLocalRef(type);
        if (!self->transport || !self->connectMethod || !self->sendMethod || !self->deliverMethod)
            throw std::runtime_error("Native login transport methods are missing");
        self->initialize();
        const auto handle = nextHandle.fetch_add(1);
        std::lock_guard lock(sessionsMutex);
        sessions.emplace(handle, std::move(self));
        return handle;
    } catch (const std::exception& failure) { throwJava(env, failure.what()); return 0; }
}

extern "C" JNIEXPORT jboolean JNICALL
Java_wtf_southside_NativeWebsocketClient_showLogin0(JNIEnv* env, jobject, jlong handle) {
    using namespace southside::auth;
    try {
        const auto self = session(handle);
        if (!self) throw std::runtime_error("Native login session is closed");
        LoginOperations operations;
        operations.login = [self](const std::string& user, const std::string& pass, bool remember,
                                   bool automatic, std::string& expiry) {
            return self->auth->login(user, pass, remember, automatic, expiry);
        };
        operations.registerUser = [self](const std::string& user, const std::string& pass, const std::string& card) {
            return self->auth->registerUser(user, pass, card);
        };
        operations.topUp = [self](const std::string& user, const std::string& pass, const std::string& card) {
            return self->auth->topUp(user, pass, card);
        };
        return runLoginWindow(std::move(operations), readSavedCredentials()) ? JNI_TRUE : JNI_FALSE;
    } catch (const std::exception& failure) { throwJava(env, failure.what()); return JNI_FALSE; }
}

extern "C" JNIEXPORT void JNICALL
Java_wtf_southside_NativeWebsocketClient_onOpen0(JNIEnv* env, jobject, jlong handle) {
    using namespace southside::auth;
    try { if (auto self = session(handle)) self->opened(); }
    catch (const std::exception& failure) { throwJava(env, failure.what()); }
}
extern "C" JNIEXPORT jboolean JNICALL
Java_wtf_southside_NativeWebsocketClient_reconnect0(JNIEnv* env, jobject, jlong handle) {
    using namespace southside::auth;
    try { if (auto self = session(handle)) return self->auth->reconnect() ? JNI_TRUE : JNI_FALSE; }
    catch (const std::exception& failure) { throwJava(env, failure.what()); }
    return JNI_FALSE;
}
extern "C" JNIEXPORT void JNICALL
Java_wtf_southside_NativeWebsocketClient_receive0(JNIEnv* env, jobject, jlong handle, jstring packet) {
    using namespace southside::auth;
    try { if (auto self = session(handle)) self->auth->receive(stringBytes(env, packet)); }
    catch (const std::exception& failure) { throwJava(env, failure.what()); }
}
extern "C" JNIEXPORT void JNICALL
Java_wtf_southside_NativeWebsocketClient_disconnected0(JNIEnv*, jobject, jlong handle) {
    if (auto self = southside::auth::session(handle)) self->auth->disconnected();
}
extern "C" JNIEXPORT jboolean JNICALL
Java_wtf_southside_NativeWebsocketClient_authenticated0(JNIEnv*, jobject, jlong handle) {
    if (auto self = southside::auth::session(handle)) return self->auth->authenticated() ? JNI_TRUE : JNI_FALSE;
    return JNI_FALSE;
}
extern "C" JNIEXPORT void JNICALL
Java_wtf_southside_NativeWebsocketClient_release0(JNIEnv*, jobject, jlong handle) {
    using namespace southside::auth;
    std::shared_ptr<Session> old;
    { std::lock_guard lock(sessionsMutex); const auto found = sessions.find(handle);
      if (found != sessions.end()) { old = std::move(found->second); sessions.erase(found); } }
    if (old) old->auth->disconnected();
}
extern "C" JNIEXPORT jboolean JNICALL
Java_wtf_southside_NativeWebsocketClient_chat0(JNIEnv* env, jobject, jlong handle, jbyteArray text) {
    using namespace southside::auth;
    try {
        if (auto self = session(handle)) {
            const auto size = env->GetArrayLength(text);
            std::string message(size, '\0');
            env->GetByteArrayRegion(text, 0, size, reinterpret_cast<jbyte*>(message.data()));
            if (!env->ExceptionCheck() && self->auth->chat(message)) return JNI_TRUE;
        }
    } catch (const std::exception& failure) { throwJava(env, failure.what()); }
    return JNI_FALSE;
}
extern "C" JNIEXPORT jboolean JNICALL
Java_wtf_southside_NativeWebsocketClient_presence0(JNIEnv* env, jobject, jlong handle, jstring uuid, jboolean enabled) {
    using namespace southside::auth;
    try {
        if (auto self = session(handle))
            return self->auth->presence(stringBytes(env, uuid), enabled == JNI_TRUE) ? JNI_TRUE : JNI_FALSE;
    } catch (const std::exception& failure) { throwJava(env, failure.what()); }
    return JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_wtf_southside_NativeWebsocketClient_skin0(JNIEnv* env, jobject, jlong handle, jbyteArray text) {
    using namespace southside::auth;
    try {
        if (auto self = session(handle)) {
            if (text == nullptr) return JNI_FALSE;
            const auto size = env->GetArrayLength(text);
            if (size < 1 || size > 8192) return JNI_FALSE;
            std::string request(size, '\0');
            env->GetByteArrayRegion(text, 0, size, reinterpret_cast<jbyte*>(request.data()));
            if (!env->ExceptionCheck() && self->auth->skin(request)) return JNI_TRUE;
        }
    } catch (const std::exception& failure) { throwJava(env, failure.what()); }
    return JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_wtf_southside_NativeWebsocketClient_access0(JNIEnv*, jobject, jlong handle, jint capability) {
    if (auto self = southside::auth::session(handle)) return self->auth->access(capability) ? JNI_TRUE : JNI_FALSE;
    return JNI_FALSE;
}
extern "C" JNIEXPORT jboolean JNICALL
Java_wtf_southside_NativeWebsocketClient_renewAccess0(JNIEnv* env, jobject, jlong handle) {
    try { if (auto self = southside::auth::session(handle)) return self->auth->renewAccess() ? JNI_TRUE : JNI_FALSE; }
    catch (const std::exception& failure) { southside::auth::throwJava(env, failure.what()); }
    return JNI_FALSE;
}
