#pragma once
#include <string>

namespace southside::auth {
// Native provider 0x7D510. Reads the original Windows ANSI environment boundary.
std::string currentHardwareId();
}
