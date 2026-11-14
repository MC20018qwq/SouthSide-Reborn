#include "LoginView.h"
#include "imgui.h"

#include <cstddef>

namespace southside::auth {

// Matched against the original DebugCheckVersionAndDataLayout arguments and
// field writes, not inferred from screenshots. Upstream tag: v1.92.6.
static_assert(IMGUI_VERSION_NUM == 19261);
static_assert(sizeof(ImGuiIO) == 0xBD8);
static_assert(sizeof(ImGuiStyle) == 0x510);
static_assert(sizeof(ImDrawVert) == 20 && sizeof(ImDrawIdx) == 2);
static_assert(offsetof(ImGuiIO, IniFilename) == 0x20);
static_assert(offsetof(ImGuiStyle, WindowRounding) == 0x1C);
static_assert(offsetof(ImGuiStyle, FrameRounding) == 0x54);
static_assert(offsetof(ImGuiStyle, ItemSpacing) == 0x5C);
static_assert(offsetof(ImGuiStyle, ScrollbarRounding) == 0x88);
static_assert(offsetof(ImGuiStyle, Colors) == 0x134);
static_assert(offsetof(ImGuiStyle, Colors) + ImGuiCol_WindowBg * sizeof(ImVec4) == 0x154);
static_assert(offsetof(ImGuiStyle, Colors) + ImGuiCol_FrameBg * sizeof(ImVec4) == 0x1A4);
static_assert(offsetof(ImGuiStyle, Colors) + ImGuiCol_Button * sizeof(ImVec4) == 0x284);
static_assert(offsetof(ImFontConfig, FontDataOwnedByAtlas) == 0x34);
static_assert(offsetof(ImFontConfig, PixelSnapH) == 0x36);
static_assert(offsetof(ImFontConfig, OversampleH) == 0x37);
static_assert(offsetof(ImFontConfig, OversampleV) == 0x38);
static_assert(ImGuiInputTextFlags_Password == 0x400);

void configureLoginAppearance() {
    ImGuiIO& io = ImGui::GetIO();
    io.IniFilename = nullptr;                         // 0x7631C

    ImFontConfig font;
    font.FontDataOwnedByAtlas = false;                // 0x7633C
    font.PixelSnapH = true;                           // 0x76335
    font.OversampleH = 2;                             // 0x7632C
    font.OversampleV = 2;
    // The original 2500-entry Chinese offset table matches this upstream
    // function byte-for-byte (native helper 0x118B30, table 0x321C70).
    if (!io.Fonts->AddFontFromFileTTF("C:\\Windows\\Fonts\\msyh.ttc", 17.0f,
            &font, io.Fonts->GetGlyphRangesChineseSimplifiedCommon())) {
        io.Fonts->AddFontDefault();                   // 0x76377..0x7637D
    }

    ImGuiStyle& style = ImGui::GetStyle();
    style.WindowRounding = 8.0f;                      // 0x76387
    style.FrameRounding = 6.0f;                       // 0x7638E
    style.ItemSpacing = ImVec2(8.0f, 8.0f);           // 0x76395..0x7639C
    style.ScrollbarRounding = 0.0f;                   // 0x763A5
    style.Colors[ImGuiCol_WindowBg]       = ImVec4(0.08f, 0.08f, 0.09f, 1.0f);
    style.Colors[ImGuiCol_FrameBg]        = ImVec4(0.15f, 0.16f, 0.17f, 1.0f);
    style.Colors[ImGuiCol_FrameBgHovered] = ImVec4(0.20f, 0.21f, 0.22f, 1.0f);
    style.Colors[ImGuiCol_FrameBgActive]  = ImVec4(0.28f, 0.28f, 0.28f, 1.0f);
    style.Colors[ImGuiCol_Button]         = ImVec4(0.20f, 0.40f, 0.80f, 1.0f);
    style.Colors[ImGuiCol_ButtonHovered]  = ImVec4(0.25f, 0.45f, 0.85f, 1.0f);
    style.Colors[ImGuiCol_ButtonActive]   = ImVec4(0.15f, 0.35f, 0.75f, 1.0f);
    style.Colors[ImGuiCol_Text]           = ImVec4(0.95f, 0.95f, 0.95f, 1.0f);
}

std::optional<LoginSubmission> drawLoginView(LoginViewState& state) {
    constexpr ImGuiWindowFlags flags = ImGuiWindowFlags_NoTitleBar
            | ImGuiWindowFlags_NoResize | ImGuiWindowFlags_NoMove
            | ImGuiWindowFlags_NoCollapse;
    static_assert(flags == 0x27);
    std::optional<LoginSubmission> submission;

    ImGui::SetNextWindowPos(ImVec2(0.0f, 0.0f));       // 0x76705
    ImGui::SetNextWindowSize(ImVec2(400.0f, 340.0f));  // 0x76721
    ImGui::Begin("Main UI", nullptr, flags);           // 0x76735
    ImGui::SetCursorPos(ImVec2(loginCloseLeft, 10.0f));        // 0x7674C
    if (ImGui::Button("X", ImVec2(20.0f, 20.0f)))
        state.closeRequested = true;
    ImGui::SetCursorPos(ImVec2(25.0f, loginContentTop));         // 0x7678A
    ImGui::BeginGroup();                              // 0x7678F

    if (state.showLoginSuccess) {
        const auto now = std::chrono::steady_clock::now();
        if (!state.successStarted) state.successStarted = now;
        const auto elapsed = std::chrono::duration_cast<std::chrono::seconds>(
                now - *state.successStarted).count();
        const auto remaining = 3 - elapsed;           // 0x76896..0x768A1
        if (remaining <= 0) state.closeRequested = true;
        ImGui::Spacing();
        ImGui::Spacing();
        ImGui::Spacing();
        ImGui::TextColored(ImVec4(0.2f, 0.9f, 0.4f, 1.0f), "验证通过，登录成功！");
        ImGui::Spacing();
        ImGui::Spacing();
        ImGui::Text("欢迎回来，%s", state.username.data());
        ImGui::Spacing();
        ImGui::Text("账户到期时间：");
        ImGui::TextColored(ImVec4(1.0f, 0.8f, 0.2f, 1.0f), "%s", state.expiry.c_str());
        ImGui::Dummy(ImVec2(0.0f, 60.0f));
        const std::string label = "启动游戏 (" + std::to_string(remaining) + "s)";
        if (ImGui::Button(label.c_str(), ImVec2(350.0f, 45.0f)))
            state.closeRequested = true;
    } else if (ImGui::BeginTabBar("AuthTabs")) {
        int mode = -1;
        // The original ends each tab before drawing the shared fields.
        if (ImGui::BeginTabItem("登 录")) { mode = 0; ImGui::EndTabItem(); }
        if (ImGui::BeginTabItem("注 册")) { mode = 1; ImGui::EndTabItem(); }
        if (ImGui::BeginTabItem("充 值")) { mode = 2; ImGui::EndTabItem(); }
        ImGui::Spacing();
        ImGui::Text("用户名:");
        ImGui::SetNextItemWidth(350.0f);
        ImGui::InputText("##user", state.username.data(), state.username.size());
        ImGui::Text("密码:");
        ImGui::SetNextItemWidth(350.0f);
        ImGui::InputText("##pass", state.password.data(), state.password.size(), ImGuiInputTextFlags_Password);
        if (mode == 1 || mode == 2) {
            ImGui::Text("激活码:");
            ImGui::SetNextItemWidth(350.0f);
            ImGui::InputText("##card", state.card.data(), state.card.size());
        }
        if (mode == 0) {
            ImGui::Spacing();
            if (ImGui::Checkbox("记住密码", &state.rememberPassword) && !state.rememberPassword)
                state.automaticLogin = false;
            ImGui::SameLine(150.0f, -1.0f);            // 0x76CB0..0x76CB7
            if (ImGui::Checkbox("自动登录", &state.automaticLogin) && state.automaticLogin)
                state.rememberPassword = true;
        }
        if (!state.error.empty()) {
            ImGui::PushStyleColor(ImGuiCol_Text, ImVec4(0.9f, 0.2f, 0.2f, 1.0f));
            ImGui::TextWrapped("%s", state.error.c_str());
            ImGui::PopStyleColor();
        } else {
            ImGui::Dummy(ImVec2(0.0f, 10.0f));
        }
        // Only the submit button is disabled by the original busy flag.
        ImGui::BeginDisabled(state.busy);
        const char* label = state.busy ? "网络请求中..."
                : mode == 0 ? "登  录" : mode == 1 ? "立即注册" : "确认充值";
        if (ImGui::Button(label, ImVec2(350.0f, 42.0f))) {
            if (state.username[0] == '\0' || state.password[0] == '\0') {
                state.error = "用户名和密码不能为空！";
            } else {
                submission = LoginSubmission{mode, state.username.data(), state.password.data(),
                        state.card.data(), state.rememberPassword, state.automaticLogin};
                state.busy = true;
                state.error.clear();
            }
        }
        ImGui::EndDisabled();
        ImGui::EndTabBar();
    }
    ImGui::EndGroup();                                // 0x772B4
    ImGui::End();                                     // 0x772B9
    return submission;
}

}
