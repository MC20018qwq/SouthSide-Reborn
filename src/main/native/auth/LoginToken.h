#pragma once

#include <cstdint>
#include <string>
#include <string_view>

namespace southside::auth {
// Type 19 token codec at original RVA 0x309FA52. Decoding alone is not
// authentication: the caller must validate fields and its pending promise.
std::string decodeLoginToken(std::string_view encoded);
bool matchesLoginToken(std::string_view decoded, std::string_view hardware,
    std::string_view username, std::string_view profileToken, std::int64_t nowMilliseconds);
}
