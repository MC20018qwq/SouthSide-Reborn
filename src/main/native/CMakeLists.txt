cmake_minimum_required(VERSION 3.24)
project(southside_auth LANGUAGES CXX)
if(NOT WIN32 OR NOT CMAKE_SIZEOF_VOID_P EQUAL 8)
    message(FATAL_ERROR "The recovered login requires Windows x64")
endif()

find_package(JNI REQUIRED COMPONENTS JVM)
add_library(southside_auth SHARED auth/NativeLoginBridge.cpp)
target_compile_features(southside_auth PRIVATE cxx_std_20)
target_include_directories(southside_auth PRIVATE ${JNI_INCLUDE_DIRS})
target_link_libraries(southside_auth PRIVATE southside_auth_core southside_login_ui)
set_target_properties(southside_auth PROPERTIES PREFIX "" OUTPUT_NAME "southside_auth")
if(MINGW)
    target_link_options(southside_auth PRIVATE -static -static-libgcc -static-libstdc++)
endif()
add_library(southside_login_ui STATIC
    auth/LoginView.cpp auth/LoginWindow.cpp
    third_party/imgui/imgui.cpp third_party/imgui/imgui_draw.cpp
    third_party/imgui/imgui_tables.cpp third_party/imgui/imgui_widgets.cpp
    third_party/imgui/backends/imgui_impl_win32.cpp
    third_party/imgui/backends/imgui_impl_dx11.cpp)
target_compile_features(southside_login_ui PUBLIC cxx_std_20)
target_compile_definitions(southside_login_ui PUBLIC NOMINMAX WIN32_LEAN_AND_MEAN)
target_include_directories(southside_login_ui PUBLIC auth third_party/imgui)
if(MSVC)
    target_compile_options(southside_login_ui PRIVATE /utf-8)
else()
    target_compile_options(southside_login_ui PRIVATE -finput-charset=UTF-8 -fexec-charset=UTF-8)
endif()
target_link_libraries(southside_login_ui PUBLIC d3d11 dxgi dcomp d3dcompiler dwmapi gdi32 imm32)

add_library(southside_auth_core STATIC
    auth/Crypto.cpp auth/HardwareId.cpp auth/LoginToken.cpp auth/CredentialStore.cpp auth/NativeAuth.cpp)
target_compile_features(southside_auth_core PUBLIC cxx_std_20)
target_compile_definitions(southside_auth_core PUBLIC NOMINMAX WIN32_LEAN_AND_MEAN)
target_include_directories(southside_auth_core PUBLIC auth third_party/json/include)
target_link_libraries(southside_auth_core PUBLIC bcrypt)
if(MSVC)
    target_compile_options(southside_auth_core PRIVATE /utf-8)
else()
    target_compile_options(southside_auth_core PRIVATE -finput-charset=UTF-8 -fexec-charset=UTF-8)
endif()
