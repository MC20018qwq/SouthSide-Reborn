#include "HardwareId.h"
#include "Crypto.h"
#include <windows.h>
#include <string_view>
#include <vector>

namespace southside::auth {
namespace {
std::string environmentBytes(const char* name) {
    DWORD capacity = GetEnvironmentVariableA(name, nullptr, 0);
    if (!capacity) return "null";
    for (;;) {
        std::vector<char> buffer(capacity);
        const DWORD length = GetEnvironmentVariableA(name, buffer.data(), capacity);
        if (!length) return "null";
        if (length < capacity) return {buffer.data(), length};
        capacity = length;
    }
}
std::string unsignedDecimal(std::span<const std::uint8_t> value) {
    std::string result = "0";
    for (auto byte : value) {
        unsigned carry = byte;
        for (auto digit = result.rbegin(); digit != result.rend(); ++digit) {
            const unsigned next = unsigned(*digit - '0') * 256 + carry;
            *digit = static_cast<char>('0' + next % 10);
            carry = next / 10;
        }
        while (carry) { result.insert(result.begin(), static_cast<char>('0' + carry % 10)); carry /= 10; }
    }
    return result;
}
}

std::string currentHardwareId() {
    // Original API order is COMPUTERNAME then PROCESS_IDENTIFIER. The latter
    // spelling is intentional; PROCESSOR_IDENTIFIER would change the result.
    const auto computer = environmentBytes("COMPUTERNAME");
    const auto process = environmentBytes("PROCESS_IDENTIFIER");
    const auto digest = crypto::md5(process + computer);
    constexpr char hex[] = "0123456789abcdef";
    std::string display;
    for (auto byte : digest) { display += '3'; display += hex[byte >> 4]; display += hex[byte & 15]; }
    const auto tail = display.substr(display.size() - 20);
    std::string formatted;
    for (std::size_t i = 0; i < tail.size(); ++i) {
        if (i && i % 5 == 0) formatted += '-';
        const char ch = tail[i];
        formatted += ch >= 'a' && ch <= 'f' ? static_cast<char>(ch - 'a' + 'A') : ch;
    }
    // Read-only bytes at original RVA 0x311DE8, not a runtime credential.
    constexpr std::string_view fixedKey = "hsrhGdgfe6DnFjsfwa7Bd87jndwadsh";
    static_assert(fixedKey.size() == 31);
    return crypto::filteredHmacSha256(fixedKey, unsignedDecimal(crypto::md5(formatted)));
}
}
