#include "LoginWindow.h"
#include "LoginView.h"
#include "imgui.h"
#include "backends/imgui_impl_win32.h"
#include "backends/imgui_impl_dx11.h"
#include <windows.h>
#include <windowsx.h>
#include <d3d11.h>
#include <dcomp.h>
#include <wrl/client.h>
#include <algorithm>
#include <cstring>
#include <iostream>
#include <memory>
#include <mutex>
#include <stdexcept>
#include <thread>

#ifndef WS_EX_NOREDIRECTIONBITMAP
#define WS_EX_NOREDIRECTIONBITMAP 0x00200000L
#endif

extern IMGUI_IMPL_API LRESULT ImGui_ImplWin32_WndProcHandler(HWND, UINT, WPARAM, LPARAM);

namespace southside::auth {
namespace {
struct Graphics {
    Microsoft::WRL::ComPtr<ID3D11Device> device;
    Microsoft::WRL::ComPtr<ID3D11DeviceContext> context;
    Microsoft::WRL::ComPtr<IDXGISwapChain1> swapChain;
    Microsoft::WRL::ComPtr<ID3D11RenderTargetView> target;
    Microsoft::WRL::ComPtr<IDCompositionDevice> composition;
    Microsoft::WRL::ComPtr<IDCompositionTarget> windowTarget;
    Microsoft::WRL::ComPtr<IDCompositionVisual> visual;

    HRESULT createTarget() {
        Microsoft::WRL::ComPtr<ID3D11Texture2D> buffer;
        const auto result = swapChain->GetBuffer(0, IID_PPV_ARGS(buffer.GetAddressOf()));
        if (FAILED(result)) return result;
        return device->CreateRenderTargetView(buffer.Get(), nullptr, target.ReleaseAndGetAddressOf());
    }

    HRESULT initialize(HWND window) {
        const D3D_FEATURE_LEVEL levels[] = {D3D_FEATURE_LEVEL_11_0, D3D_FEATURE_LEVEL_10_0};
        auto result = D3D11CreateDevice(nullptr, D3D_DRIVER_TYPE_HARDWARE, nullptr,
            D3D11_CREATE_DEVICE_BGRA_SUPPORT, levels, 2, D3D11_SDK_VERSION,
            device.GetAddressOf(), nullptr, context.GetAddressOf());
        if (FAILED(result)) return result;

        Microsoft::WRL::ComPtr<IDXGIDevice> dxgiDevice;
        Microsoft::WRL::ComPtr<IDXGIAdapter> adapter;
        Microsoft::WRL::ComPtr<IDXGIFactory2> factory;
        if (FAILED(result = device.As(&dxgiDevice))) return result;
        if (FAILED(result = dxgiDevice->GetAdapter(adapter.GetAddressOf()))) return result;
        if (FAILED(result = adapter->GetParent(IID_PPV_ARGS(factory.GetAddressOf())))) return result;

        RECT bounds{};
        GetClientRect(window, &bounds);
        DXGI_SWAP_CHAIN_DESC1 desc{};
        desc.Width = bounds.right - bounds.left;
        desc.Height = bounds.bottom - bounds.top;
        desc.Format = DXGI_FORMAT_B8G8R8A8_UNORM;
        desc.SampleDesc.Count = 1;
        desc.BufferUsage = DXGI_USAGE_RENDER_TARGET_OUTPUT;
        desc.BufferCount = 2;
        desc.Scaling = DXGI_SCALING_STRETCH;
        desc.SwapEffect = DXGI_SWAP_EFFECT_FLIP_SEQUENTIAL;
        desc.AlphaMode = DXGI_ALPHA_MODE_PREMULTIPLIED;
        if (FAILED(result = factory->CreateSwapChainForComposition(device.Get(), &desc, nullptr,
            swapChain.GetAddressOf()))) return result;
        if (FAILED(result = createTarget())) return result;
        if (FAILED(result = DCompositionCreateDevice(dxgiDevice.Get(),
            IID_PPV_ARGS(composition.GetAddressOf())))) return result;
        if (FAILED(result = composition->CreateTargetForHwnd(window, TRUE, windowTarget.GetAddressOf()))) return result;
        if (FAILED(result = composition->CreateVisual(visual.GetAddressOf()))) return result;
        if (FAILED(result = visual->SetContent(swapChain.Get()))) return result;
        if (FAILED(result = windowTarget->SetRoot(visual.Get()))) return result;
        return composition->Commit();
    }

    void resize(UINT width, UINT height) {
        if (!width || !height) return;
        context->OMSetRenderTargets(0, nullptr, nullptr);
        target.Reset();
        swapChain->ResizeBuffers(0, width, height, DXGI_FORMAT_UNKNOWN, 0);
        createTarget();
    }
};
// The original keeps the device and swap chain in module globals.
Graphics* activeGraphics = nullptr;
LRESULT CALLBACK windowProcedure(HWND window, UINT message, WPARAM wparam, LPARAM lparam) {
    if (ImGui_ImplWin32_WndProcHandler(window, message, wparam, lparam)) return 1;
    switch (message) {
    case WM_SIZE:
        if (activeGraphics && wparam != SIZE_MINIMIZED) {
            activeGraphics->resize(LOWORD(lparam), HIWORD(lparam));
        }
        return 0;
    case WM_ERASEBKGND:
        return 1;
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
    windowClass.lpfnWndProc = windowProcedure;
    windowClass.hInstance = instance;
    windowClass.lpszClassName = L"ModernAuthClient";
    if (!RegisterClassExW(&windowClass)) throw std::runtime_error("RegisterClassExW failed");
    HWND window = CreateWindowExW(WS_EX_TOPMOST | WS_EX_NOREDIRECTIONBITMAP, windowClass.lpszClassName, L"Security Verification",
        WS_POPUP, (GetSystemMetrics(SM_CXSCREEN) - 400) / 2, (GetSystemMetrics(SM_CYSCREEN) - 340) / 2,
        400, 340, nullptr, nullptr, instance, nullptr);
    if (!window) { UnregisterClassW(windowClass.lpszClassName, instance); throw std::runtime_error("CreateWindowExW failed"); }
    bool succeeded = false;
    {
        Graphics graphics;
        const auto result = graphics.initialize(window);
        if (SUCCEEDED(result)) {
            activeGraphics = &graphics;
            ShowWindow(window, SW_SHOWDEFAULT);
            UpdateWindow(window);
            IMGUI_CHECKVERSION();
            ImGui::CreateContext();
            configureLoginAppearance();
            ImGui_ImplWin32_Init(window);
            ImGui_ImplDX11_Init(graphics.device.Get(), graphics.context.Get());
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
                constexpr float clear[] = {0.0f, 0.0f, 0.0f, 0.0f};
                if (auto* target = graphics.target.Get()) {
                    graphics.context->OMSetRenderTargets(1, &target, nullptr);
                    graphics.context->ClearRenderTargetView(target, clear);
                    ImGui_ImplDX11_RenderDrawData(ImGui::GetDrawData());
                }
                graphics.swapChain->Present(1, 0);
            }
            ImGui_ImplDX11_Shutdown();
            ImGui_ImplWin32_Shutdown();
            ImGui::DestroyContext();
            activeGraphics = nullptr;
        } else {
            std::cerr << "[Native Login Error] DirectComposition initialization failed: " << std::hex << result << std::dec << '\n';
        }
    }
    if (IsWindow(window)) DestroyWindow(window);
    UnregisterClassW(windowClass.lpszClassName, instance);
    return succeeded;
}
}
