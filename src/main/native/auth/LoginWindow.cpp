#include "LoginWindow.h"
#include "LoginView.h"
#include "imgui.h"
#include "backends/imgui_impl_win32.h"
#include "backends/imgui_impl_dx11.h"
#include <windows.h>
#include <windowsx.h>
#include <d3d11.h>
#include <algorithm>
#include <cstring>
#include <iostream>
#include <memory>
#include <mutex>
#include <stdexcept>
#include <thread>

extern IMGUI_IMPL_API LRESULT ImGui_ImplWin32_WndProcHandler(HWND, UINT, WPARAM, LPARAM);

namespace southside::auth {
namespace {
struct Graphics {
    ID3D11Device* device = nullptr;
    ID3D11DeviceContext* context = nullptr;
    IDXGISwapChain* swapChain = nullptr;
    ID3D11RenderTargetView* target = nullptr;
    void releaseTarget() { if (target) { target->Release(); target = nullptr; } }
    void createTarget() {
        ID3D11Texture2D* buffer = nullptr;
        if (SUCCEEDED(swapChain->GetBuffer(0, IID_PPV_ARGS(&buffer)))) {
            device->CreateRenderTargetView(buffer, nullptr, &target);
            buffer->Release();
        }
    }
    ~Graphics() {
        releaseTarget();
        if (swapChain) swapChain->Release();
        if (context) context->Release();
        if (device) device->Release();
    }
};
// The original keeps the device and swap chain in module globals.
Graphics* activeGraphics = nullptr;
LRESULT CALLBACK windowProcedure(HWND window, UINT message, WPARAM wparam, LPARAM lparam) {
    if (ImGui_ImplWin32_WndProcHandler(window, message, wparam, lparam)) return 1;
    switch (message) {
    case WM_SIZE:
        if (activeGraphics && activeGraphics->device && wparam != SIZE_MINIMIZED) {
            activeGraphics->releaseTarget();
            activeGraphics->swapChain->ResizeBuffers(0, LOWORD(lparam), HIWORD(lparam), DXGI_FORMAT_UNKNOWN, 0);
            activeGraphics->createTarget();
        }
        return 0;
    case WM_SYSCOMMAND:
        if ((wparam & 0xfff0) == SC_KEYMENU) return 0;
        break;
    case WM_NCHITTEST: {
        const auto hit = DefWindowProcW(window, message, wparam, lparam);
        if (hit == HTCLIENT) {
            POINT point{GET_X_LPARAM(lparam), GET_Y_LPARAM(lparam)};
            // Drag only from the blank strip, above the tabs and left of X.
            if (ScreenToClient(window, &point)
                    && point.y >= 0 && point.y < loginContentTop
                    && point.x >= 0 && point.x < loginCloseLeft) return HTCAPTION;
        }
        return hit;
    }
    }
    return DefWindowProcW(window, message, wparam, lparam);
}
struct SharedView {
    std::mutex mutex;
    LoginViewState view;
};
void submit(const std::shared_ptr<SharedView>& shared, LoginOperations operations, LoginSubmission request) {
    // Original 0x70A90/0x6FE40 starts a detached worker. Shared ownership and
    // a mutex adapt its lifetime to this source build, rather than aliasing the
    // original MSVC stack locals after the window has closed.
    std::thread([shared, operations = std::move(operations), request = std::move(request)] {
        std::string error, expiry;
        try {
            if (request.mode == 0)
                error = operations.login(request.username, request.password, request.rememberPassword, request.automaticLogin, expiry);
            else if (request.mode == 1)
                error = operations.registerUser(request.username, request.password, request.card);
            else if (request.mode == 2)
                error = operations.topUp(request.username, request.password, request.card);
        } catch (const std::exception& failure) {
            std::cerr << "[Native Login Error] " << failure.what() << '\n';
            error = "登录模块发生错误，请重试。";
        }
        std::lock_guard lock(shared->mutex);
        auto& view = shared->view;
        if (!error.empty()) view.error = std::move(error);
        else {
            view.operationSucceeded = true;
            if (request.mode == 0) {
                view.expiry = std::move(expiry);
                view.showLoginSuccess = true;
            }
            else view.closeRequested = true;
        }
        view.busy = false;
    }).detach();
}
}

bool runLoginWindow(LoginOperations operations, const std::optional<SavedCredentials>& saved) {
    const auto instance = GetModuleHandleW(nullptr);
    WNDCLASSEXW windowClass{};
    windowClass.cbSize = sizeof(windowClass);
    windowClass.style = CS_CLASSDC;
    windowClass.lpfnWndProc = windowProcedure;
    windowClass.hInstance = instance;
    windowClass.lpszClassName = L"ModernAuthClient";
    if (!RegisterClassExW(&windowClass)) throw std::runtime_error("RegisterClassExW failed");
    HWND window = CreateWindowExW(WS_EX_TOPMOST, windowClass.lpszClassName, L"Security Verification",
        WS_POPUP, (GetSystemMetrics(SM_CXSCREEN) - 400) / 2, (GetSystemMetrics(SM_CYSCREEN) - 340) / 2,
        400, 340, nullptr, nullptr, instance, nullptr);
    if (!window) { UnregisterClassW(windowClass.lpszClassName, instance); throw std::runtime_error("CreateWindowExW failed"); }
    bool succeeded = false;
    {
        Graphics graphics;
        DXGI_SWAP_CHAIN_DESC desc{};
        desc.BufferDesc.RefreshRate = {60, 1};
        desc.BufferDesc.Format = DXGI_FORMAT_R8G8B8A8_UNORM;
        desc.SampleDesc.Count = 1;
        desc.BufferUsage = DXGI_USAGE_RENDER_TARGET_OUTPUT;
        desc.BufferCount = 2;
        desc.OutputWindow = window;
        desc.Windowed = TRUE;
        desc.SwapEffect = DXGI_SWAP_EFFECT_DISCARD;
        desc.Flags = DXGI_SWAP_CHAIN_FLAG_ALLOW_MODE_SWITCH;
        const D3D_FEATURE_LEVEL levels[] = {D3D_FEATURE_LEVEL_11_0, D3D_FEATURE_LEVEL_10_0};
        D3D_FEATURE_LEVEL selected{};
        const auto result = D3D11CreateDeviceAndSwapChain(nullptr, D3D_DRIVER_TYPE_HARDWARE, nullptr, 0,
            levels, 2, D3D11_SDK_VERSION, &desc, &graphics.swapChain, &graphics.device, &selected, &graphics.context);
        if (SUCCEEDED(result)) {
            activeGraphics = &graphics;
            graphics.createTarget();
            ShowWindow(window, SW_SHOWDEFAULT);
            UpdateWindow(window);
            IMGUI_CHECKVERSION();
            ImGui::CreateContext();
            configureLoginAppearance();
            ImGui_ImplWin32_Init(window);
            ImGui_ImplDX11_Init(graphics.device, graphics.context);
            auto shared = std::make_shared<SharedView>();
            if (saved) {
                const auto copy = [](auto& out, const std::string& value) {
                    const auto count = std::min(out.size() - 1, value.size());
                    std::memcpy(out.data(), value.data(), count);
                    out[count] = 0;
                };
                copy(shared->view.username, saved->username);
                copy(shared->view.password, saved->password);
                shared->view.rememberPassword = saved->rememberPassword;
                shared->view.automaticLogin = saved->rememberPassword && saved->automaticLogin;
                if (shared->view.automaticLogin && shared->view.username[0] && shared->view.password[0]) {
                    shared->view.busy = true;
                    submit(shared, operations, LoginSubmission{0, shared->view.username.data(),
                        shared->view.password.data(), {}, true, true});
                }
            }
            bool quit = false;
            while (!quit) {
                MSG message;
                while (PeekMessageW(&message, nullptr, 0, 0, PM_REMOVE)) {
                    TranslateMessage(&message);
                    DispatchMessageW(&message);
                    if (message.message == WM_QUIT) {
                        PostQuitMessage(static_cast<int>(message.wParam));
                        quit = true;
                        break;
                    }
                }
                if (quit || !IsWindow(window)) break;
                ImGui_ImplDX11_NewFrame();
                ImGui_ImplWin32_NewFrame();
                ImGui::NewFrame();
                std::optional<LoginSubmission> request;
                {
                    std::lock_guard lock(shared->mutex);
                    request = drawLoginView(shared->view);
                    quit = shared->view.closeRequested;
                    succeeded = shared->view.operationSucceeded;
                }
                if (request) submit(shared, operations, std::move(*request));
                ImGui::Render();
                constexpr float clear[] = {0.08f, 0.08f, 0.09f, 1.0f};
                if (graphics.target) {
                    graphics.context->OMSetRenderTargets(1, &graphics.target, nullptr);
                    graphics.context->ClearRenderTargetView(graphics.target, clear);
                    ImGui_ImplDX11_RenderDrawData(ImGui::GetDrawData());
                }
                graphics.swapChain->Present(1, 0);
            }
            ImGui_ImplDX11_Shutdown();
            ImGui_ImplWin32_Shutdown();
            ImGui::DestroyContext();
            activeGraphics = nullptr;
        }
    }
    if (IsWindow(window)) DestroyWindow(window);
    UnregisterClassW(windowClass.lpszClassName, instance);
    return succeeded;
}
}
