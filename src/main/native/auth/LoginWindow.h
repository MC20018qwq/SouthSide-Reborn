#pragma once

#include <functional>
#include <optional>
#include <string>

namespace southside::auth {
struct SavedCredentials {
    std::string username, password;
    bool rememberPassword = false, automaticLogin = false;
};
struct LoginOperations {
    std::function<std::string(const std::string&, const std::string&, bool, bool, std::string&)> login;
    std::function<std::string(const std::string&, const std::string&, const std::string&)> registerUser;
    std::function<std::string(const std::string&, const std::string&, const std::string&)> topUp;
};
// Original window boundary 0x75FE0. The return value is the worker's success flag.
bool runLoginWindow(LoginOperations operations, const std::optional<SavedCredentials>& saved);
}
