#include "NativeAuth.h"
#include "CredentialStore.h"
#include "Crypto.h"
#include "HardwareId.h"
#include "LoginToken.h"
#include <algorithm>
#include <bit>
#include <chrono>
#include <cmath>
#include <ctime>
#include <iostream>
#include <limits>

namespace southside::auth {
namespace {
using Json = nlohmann::json;
// Read-only defaults copied by original constructor 0xA34C0.
constexpr auto incomingKey = "L+akszqYQPkvoQg/JGdk0uEU/HT158mJa+t/iyOmvFg=";
constexpr auto outgoingKey = "hwoa1+KlkH0kkkQYH7u1jbInVdZbDBbg/I9Z72iZIJk=";
constexpr auto signingKey = "YUCcKp93q0whbW7ce07VbfM0NOsAZCLHnlA9KwaPAvU=";
// Fixed public authentication and IRC endpoint.
constexpr auto endpoint = "wss://wss.fandmc.cn/ws/secure";
// Public verification key only. The private key never leaves the service host.
constexpr auto accessPublicXY = "PAsz0XncOOX0h8vXrU6kHk1VqvU0X1jmERA3rgAkaqyLoV2+UUiI/O2xXEdz9Bu9k1y9I48WEy6E6+10L84GhA==";
std::int64_t milliseconds() {
    return std::chrono::duration_cast<std::chrono::milliseconds>(
        std::chrono::system_clock::now().time_since_epoch()).count();
}
std::int64_t number(const Json& value) {
    if (value.is_number_unsigned()) return std::bit_cast<std::int64_t>(value.get<std::uint64_t>());
    if (value.is_number_integer()) return value.get<std::int64_t>();
    if (value.is_number_float()) {
        const auto decimal = value.get<double>();
        // Original x64 CVTTSD2SI returns INT64_MIN for out-of-range input.
        if (!std::isfinite(decimal) || decimal < -9223372036854775808.0 || decimal >= 9223372036854775808.0)
            return std::numeric_limits<std::int64_t>::min();
        return static_cast<std::int64_t>(decimal);
    }
    throw std::invalid_argument("Expected a numeric authentication field");
}
bool timestampAccepted(std::int64_t timestamp) {
    const auto difference = std::bit_cast<std::int64_t>(
        static_cast<std::uint64_t>(timestamp) - static_cast<std::uint64_t>(milliseconds()));
    return difference >= -300000 && difference <= 300000;
}
Json credentialPacket(int type, const std::string& username, const std::string& hash, const std::string& card) {
    const auto hardware = currentHardwareId();
    const auto now = milliseconds();
    auto material = username + hash + hardware;
    if (type == 4 || type == 5) material += card;
    material += std::to_string(now);
    Json packet = {{"t", type}, {"u", username}, {"p", hash}, {"h", hardware}, {"ts", now},
        {"s", crypto::filteredHmacSha256(signingKey, material)}};
    if (type == 4 || type == 5) packet["ck"] = card;
    return packet;
}
}

NativeAuth::NativeAuth(Connect connect, Send send, Deliver deliver)
    : connect_(std::move(connect)), send_(std::move(send)), deliver_(std::move(deliver)) {}

std::string NativeAuth::encode(const Json& packet) const {
    // std::map-backed JSON preserves the original sorted, compact UTF-8 form.
    const auto text = packet.dump();
    crypto::Bytes padded(text.begin(), text.end());
    const auto padding = static_cast<std::uint8_t>(16 - padded.size() % 16);
    padded.insert(padded.end(), padding, padding);
    return crypto::base64Encode(crypto::aes256Ecb(padded, crypto::base64Decode(outgoingKey), true));
}
bool NativeAuth::send(const Json& packet) { return send_(encode(packet)); }

bool NativeAuth::request(int type, const std::string& username, const std::string& passwordHash, const std::string& card,
    std::chrono::seconds timeout, bool preserveLease) {
    std::future<bool> future;
    std::string firstPacket;
    {
        std::lock_guard lock(mutex_);
        firstPacket = encode(credentialPacket(type, username, passwordHash, card));
        error_.clear();
        pendingCiphertext_.clear();
        profile_ = {};
        profileComplete_ = false;
        currentToken_.clear();
        encodedToken_.clear();
        authenticated_ = false;
        // Reconnecting the same account does not invalidate its already verified
        // lease. Keep its original monotonic expiry; never extend it locally.
        if (!preserveLease) revokeLease();
        else leaseChallenge_.clear();
        result_ = std::promise<bool>();
        future = result_.get_future();
        pending_ = true;
    }
    try {
        connect_(endpoint, firstPacket);
    } catch (const std::exception& failure) {
        std::cerr << "[Native Connect Error] " << failure.what() << '\n';
        std::lock_guard lock(mutex_);
        if (pending_) reject("无法连接登录服务器，请稍后重试。", false);
    }
    if (future.wait_for(timeout) != std::future_status::ready) {
        std::lock_guard lock(mutex_);
        if (pending_) reject("登录服务器响应超时，请重试。", false);
    }
    if (!future.get()) return false;
    std::lock_guard lock(mutex_);
    authenticatedUsername_ = username;
    authenticatedPasswordHash_ = passwordHash;
    return true;
}

std::string NativeAuth::failure(const char* fallback) {
    std::lock_guard lock(mutex_);
    return error_.empty() ? fallback : error_;
}
std::string NativeAuth::login(const std::string& username, const std::string& password,
    bool remember, bool automatic, std::string& expiry) {
    if (!request(1, username, crypto::lowercaseHex(crypto::sha256(password)), {})) return failure("Login failed. Check console.");
    saveCredentials({username, password, remember, automatic});
    std::lock_guard lock(mutex_);
    if (profile_.accessExpiry) {
        const std::time_t seconds = *profile_.accessExpiry / 1000;
        std::tm local{};
        char text[64]{};
        if (localtime_s(&local, &seconds) == 0) std::strftime(text, sizeof(text), "%Y-%m-%d %H:%M:%S", &local);
        expiry = text;
    } else expiry = "我也不知道什么时候到期~\n也许不会到期呢 >_<";
    return {};
}
std::string NativeAuth::registerUser(const std::string& username, const std::string& password, const std::string& card) {
    return request(4, username, crypto::lowercaseHex(crypto::sha256(password)), card) ? std::string{} : failure("Registration failed.");
}
std::string NativeAuth::topUp(const std::string& username, const std::string& password, const std::string& card) {
    return request(5, username, crypto::lowercaseHex(crypto::sha256(password)), card) ? std::string{} : failure("Top-up failed.");
}
bool NativeAuth::reconnect() {
    std::string username, passwordHash;
    {
        std::lock_guard lock(mutex_);
        username = authenticatedUsername_;
        passwordHash = authenticatedPasswordHash_;
    }
    return !username.empty() && !passwordHash.empty() && request(1, username, passwordHash, {}, std::chrono::seconds(10), true);
}
bool NativeAuth::hasLease(int capability) const {
    return capability > 0 && (capability & ~7) == 0 && (leaseCapabilities_ & capability) == capability
        && std::chrono::steady_clock::now() < leaseExpiry_;
}
void NativeAuth::revokeLease() { leaseCapabilities_ = 0; leaseExpiry_ = {}; leaseChallenge_.clear(); }
// Local capabilities follow the verified lease; live IRC still requires an
// authenticated transport in authenticated(), chat() and presence().
bool NativeAuth::access(int capability) { std::lock_guard lock(mutex_); return hasLease(capability); }
bool NativeAuth::authenticated() { std::lock_guard lock(mutex_); return authenticated_ && hasLease(7); }
bool NativeAuth::acceptLease(const Json& packet) {
    try {
        const auto payload = packet.at("lp").get<std::string>();
        const auto signature = packet.at("ls").get<std::string>();
        if (leaseChallenge_.empty() || payload.size() > 8192 || signature.size() > 128) return false;
        const auto raw = crypto::base64Decode(payload);
        if (!crypto::verifyP256(crypto::base64Decode(accessPublicXY), raw, crypto::base64Decode(signature))) return false;
        const auto lease = Json::parse(raw.begin(), raw.end());
        if (!lease.at("issued").is_number_integer() || !lease.at("expires").is_number_integer()) return false;
        const auto issued = lease.at("issued").get<std::int64_t>();
        const auto expires = lease.at("expires").get<std::int64_t>();
        const auto now = milliseconds();
        if (lease.at("v") != 1 || lease.at("aud") != "southside-client" || lease.at("id") != profile_.id
                || lease.at("user") != profile_.username || lease.at("hardware") != currentHardwareId()
                || lease.at("session") != currentToken_ || lease.at("nonce") != leaseChallenge_
                || lease.at("capabilities") != 7 || !profile_.enabled
                || issued < now - 30000 || issued > now + 30000 || expires <= now
                || expires <= issued || expires - issued > 90000 || expires > profile_.tokenExpiry) return false;
        leaseCapabilities_ = 7;
        leaseExpiry_ = std::chrono::steady_clock::now() + std::chrono::milliseconds(std::min<std::int64_t>(90000, expires - now));
        leaseChallenge_.clear();
        return true;
    } catch (const std::exception&) { return false; }
}
bool NativeAuth::renewAccess() {
    std::lock_guard lock(mutex_);
    if (!authenticated_) return false;
    const auto now = std::chrono::steady_clock::now();
    if (leaseExpiry_ - now > std::chrono::seconds(60)) return true;
    if (!leaseChallenge_.empty() && now - leaseRequestAt_ < std::chrono::seconds(15)) return hasLease(7);
    leaseChallenge_ = crypto::lowercaseHex(crypto::randomBytes(32));
    leaseRequestAt_ = now;
    return send({{"t", 25}, {"cn", leaseChallenge_}});
}
void NativeAuth::disconnected(bool revokeAccess) {
    std::lock_guard lock(mutex_);
    authenticated_ = false;
    if (revokeAccess) revokeLease();
    else leaseChallenge_.clear();
    if (pending_) reject("与登录服务器的连接已断开，请重试。", revokeAccess);
}
bool NativeAuth::chat(const std::string& message) {
    std::lock_guard lock(mutex_);
    return authenticated_ && hasLease(1) && send({{"t", 7}, {"m", message}});
}
bool NativeAuth::cloud(const std::string& request) {
    std::lock_guard lock(mutex_);
    if (!authenticated_ || !hasLease(7) || request.size() > 2048) return false;
    auto packet = Json::parse(request);
    if (!packet.is_object()) return false;
    packet["t"] = 30;
    return send(packet);
}
bool NativeAuth::presence(const std::string& uuid, bool enabled) {
    std::lock_guard lock(mutex_);
    return authenticated_ && hasLease(1) && send({{"t", 6}, {"ui", uuid}, {"a", enabled}});
}

// The caller holds mutex_. A reply, disconnect, or timeout can complete a request once.
void NativeAuth::finish(bool success) {
    if (!pending_) return;
    pending_ = false;
    authenticated_ = success;
    result_.set_value(success);
}
void NativeAuth::reject(std::string error, bool revokeAccess) {
    if (revokeAccess) revokeLease();
    else leaseChallenge_.clear();
    authenticated_ = false;
    error_ = std::move(error);
    std::cerr << error_ << '\n';
    finish(false);
}
void NativeAuth::profileResponse(int type, const Json& packet) {
    const auto timestamp = number(packet.at("ts"));
    if (!timestampAccepted(timestamp)) { reject("Invalid Packet."); return; }
    const auto id = number(packet.at("i"));
    const auto username = packet.at("u").get<std::string>();
    if (type == 16) currentToken_ = packet.at("tk").get<std::string>();
    const auto tokenExpiry = number(packet.at("te"));
    const auto hardware = packet.at("h").get<std::string>();
    const auto& rawAccess = packet.at("ae");
    const auto accessText = rawAccess.is_number() ? std::to_string(number(rawAccess)) : "null";
    const auto enabled = packet.at("a").get<bool>();
    const auto signature = packet.at("s").get<std::string>();
    const auto material = std::to_string(id) + username + (type == 16 ? currentToken_ : "")
        + std::to_string(tokenExpiry) + hardware + accessText + (enabled ? "true" : "false") + std::to_string(timestamp);
    if (crypto::filteredHmacSha256(signingKey, material) != signature) { reject("Invalid access."); return; }
    if (type == 16) {
        send({{"t", 11}, {"v", "9999"}});
        const auto now = milliseconds();
        send({{"t", 2}, {"u", username}, {"tk", currentToken_}, {"ts", now},
            {"s", crypto::filteredHmacSha256(signingKey, username + currentToken_ + std::to_string(now))}});
    } else {
        // These writes precede the ae conversion, including its exception path.
        profile_.idPresent = true;
        profile_.id = id;
        profile_.username = username;
        profile_.hardware = hardware;
        if (!rawAccess.is_null()) profile_.accessExpiry = number(rawAccess);
        profile_.enabled = enabled;
        profile_.token = currentToken_;
        profile_.tokenExpiry = tokenExpiry;
        profileComplete_ = true;
        leaseChallenge_ = crypto::lowercaseHex(crypto::randomBytes(32));
        leaseRequestAt_ = std::chrono::steady_clock::now();
        send({{"t", 12}, {"ct", "crc_salt"}, {"cn", leaseChallenge_}});
    }
}
std::optional<std::pair<int, std::string>> NativeAuth::dispatch(const Json& packet) {
    const auto type = number(packet.at("t"));
    switch (type) {
    case 16: case 17:
        if (pending_) profileResponse(static_cast<int>(type), packet);
        break;
    case 19:
        if (!pending_ || !profileComplete_) break;
        if (packet.contains("tk")) encodedToken_ = packet.at("tk").get<std::string>();
        if (matchesLoginToken(decodeLoginToken(encodedToken_), currentHardwareId(), profile_.username,
                profile_.token, milliseconds()) && acceptLease(packet)) finish(true);
        else reject("服务器授权校验失败，请更新客户端后重试。");
        break;
    case 26:
        if (authenticated_ && !acceptLease(packet)) reject("服务器授权续期校验失败，请重新登录。");
        break;
    case 20: {
        auto message = packet.value("m", std::string("Unknown Error"));
        if (authenticated_) return std::pair{20, std::move(message)};
        else reject(std::move(message));
        break;
    }
    case 21:
        if (authenticated_) return std::pair{21, packet.at("ul").get<std::string>()};
        break;
    case 31:
        if (authenticated_ && hasLease(7)) return std::pair{31, packet.at("m").get<std::string>()};
        break;
    case 22:
        if (authenticated_) return std::pair{22, packet.at("m").get<std::string>()};
        break;
    default: break;
    }
    return std::nullopt;
}
void NativeAuth::receive(const std::string& ciphertext) {
    std::unique_lock lock(mutex_);
    pendingCiphertext_ += ciphertext;
    try {
        const auto encrypted = crypto::base64Decode(pendingCiphertext_);
        if (encrypted.empty() || encrypted.size() % 16) return;
        auto plaintext = crypto::aes256Ecb(encrypted, crypto::base64Decode(incomingKey), false);
        const auto padding = plaintext.back();
        if (padding < 1 || padding > 16 || !std::all_of(plaintext.end() - padding, plaintext.end(),
                [padding](auto value) { return value == padding; })) return;
        plaintext.resize(plaintext.size() - padding);
        const auto packet = Json::parse(plaintext.begin(), plaintext.end());
        pendingCiphertext_.clear();
        const auto delivery = dispatch(packet);
        // Application callbacks may synchronously send another request. Never invoke
        // them while holding the mutex needed by send operations.
        lock.unlock();
        if (delivery) deliver_(delivery->first, delivery->second);
    } catch (const std::exception& error) {
        // Decode/parse failures retain the native ciphertext buffer. Successful
        // parse clears it before dispatch, so field failures do not retain it.
        std::cerr << "[Native Receive Error] " << error.what() << '\n';
    }
}
}
