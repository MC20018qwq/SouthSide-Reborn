#pragma once

#include <array>
#include <chrono>
#include <optional>
#include <string>

namespace southside::auth {

inline constexpr int loginContentTop = 30;
inline constexpr int loginCloseLeft = 370;

// Logical source representation of the window locals at RVA 0x75FE0.
// These types are not casts onto the original DLL's MSVC stack or STL objects.
struct LoginSubmission {
    int mode;
    std::string username;
    std::string password;
    std::string card;
    bool rememberPassword;
    bool automaticLogin;
};

struct LoginViewState {
    std::array<char, 256> username{};
    std::array<char, 256> password{};
    std::array<char, 256> card{};
    bool rememberPassword = false;
    bool automaticLogin = false;
    bool busy = false;
    bool showLoginSuccess = false;
    bool operationSucceeded = false;
    bool closeRequested = false;
    std::string error;
    std::string expiry;
    std::optional<std::chrono::steady_clock::time_point> successStarted;
};

// Actual ImGui calls reconstructed from 0x762D3..0x764E1.
// The Win32/D3D11 host creates and destroys the context around these functions.
void configureLoginAppearance();

// Actual widget sequence reconstructed from 0x766E7..0x772B9.
// A returned submission is the input to the original native worker boundary;
// drawing a frame or clicking the button never manufactures an auth result.
std::optional<LoginSubmission> drawLoginView(LoginViewState& state);

}
