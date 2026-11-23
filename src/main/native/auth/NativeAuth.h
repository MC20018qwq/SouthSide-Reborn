#pragma once
#include <chrono>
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
    using Send = std::function<bool(const std::string&)>;
    using Deliver = std::function<void(int, const std::string&)>;
    NativeAuth(Connect connect, Send send, Deliver deliver);
    std::string login(const std::string& username, const std::string& password,
        bool remember, bool automatic, std::string& expiry);
    std::string registerUser(const std::string& username, const std::string& password, const std::string& card);
    std::string topUp(const std::string& username, const std::string& password, const std::string& card);
    void receive(const std::string& ciphertext);
    bool reconnect();
    bool authenticated();
    bool access(int capability);
    bool renewAccess();
    void disconnected(bool revokeAccess = false);
    bool chat(const std::string& message);
    bool cloud(const std::string& request);
    bool presence(const std::string& uuid, bool enabled);
private:
    struct Profile {
        std::int64_t id = 0, tokenExpiry = 0;
        std::optional<std::int64_t> accessExpiry;
        std::string username, hardware, token;
        bool idPresent = false, enabled = false;
    };
    bool request(int type, const std::string& username, const std::string& passwordHash, const std::string& card,
        std::chrono::seconds timeout = std::chrono::seconds(60), bool preserveLease = false);
    std::string encode(const nlohmann::json& packet) const;
    bool send(const nlohmann::json& packet);
    std::optional<std::pair<int, std::string>> dispatch(const nlohmann::json& packet);
    void profileResponse(int type, const nlohmann::json& packet);
    void finish(bool success);
    bool acceptLease(const nlohmann::json& packet);
    bool hasLease(int capability) const;
    void revokeLease();
    void reject(std::string error, bool revokeAccess = true);
    std::string failure(const char* fallback);
    std::mutex mutex_;
    Connect connect_;
    Send send_;
    Deliver deliver_;
    std::promise<bool> result_;
    bool pending_ = false, profileComplete_ = false;
    bool authenticated_ = false;
    Profile profile_;
    int leaseCapabilities_ = 0;
    std::chrono::steady_clock::time_point leaseExpiry_{}, leaseRequestAt_{};
    std::string leaseChallenge_;
    std::string currentToken_, encodedToken_, error_, pendingCiphertext_;
    std::string authenticatedUsername_, authenticatedPasswordHash_;
};
}
