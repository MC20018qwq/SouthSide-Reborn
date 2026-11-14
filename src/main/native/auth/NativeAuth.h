#pragma once
#include <cstdint>
#include <functional>
#include <future>
#include <mutex>
#include <optional>
#include <string>
#include <nlohmann/json.hpp>

namespace southside::auth {
class NativeAuth {
public:
    using Connect = std::function<void(const std::string&, const std::string&)>;
    using Send = std::function<void(const std::string&)>;
    NativeAuth(Connect connect, Send send);
    std::string login(const std::string& username, const std::string& password,
        bool remember, bool automatic, std::string& expiry);
    std::string registerUser(const std::string& username, const std::string& password, const std::string& card);
    std::string topUp(const std::string& username, const std::string& password, const std::string& card);
    void receive(const std::string& ciphertext);
    void reopen();
    bool authenticated();
    void disconnected();
    void chat(const std::string& message);
    void presence(const std::string& uuid, bool enabled);
private:
    struct Profile {
        std::int64_t id = 0, tokenExpiry = 0;
        std::optional<std::int64_t> accessExpiry;
        std::string username, hardware, token;
        bool idPresent = false, enabled = false;
    };
    bool request(int type, const std::string& username, const std::string& password, const std::string& card);
    std::string encode(const nlohmann::json& packet) const;
    void send(const nlohmann::json& packet);
    void dispatch(const nlohmann::json& packet);
    void profileResponse(int type, const nlohmann::json& packet);
    void finish(bool success);
    void reject(std::string error);
    std::string failure(const char* fallback);
    std::mutex mutex_;
    Connect connect_;
    Send send_;
    std::promise<bool> result_;
    bool pending_ = false, profileComplete_ = false;
    bool authenticated_ = false;
    Profile profile_;
    std::string currentToken_, encodedToken_, error_, pendingCiphertext_;
    std::string requestUsername_, requestPasswordHash_;
};
}
