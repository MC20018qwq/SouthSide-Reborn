#include "LoginToken.h"
#include "Crypto.h"
#include <algorithm>
#include <array>
#include <bit>
#include <cerrno>
#include <cstdlib>

namespace southside::auth {
namespace {
// Read-only strings at original RVAs 0x3130F0 and 0x313150.
constexpr std::string_view maskPassword =
    "w+JtJRzkXgNSRvUIFsNjAfM5kozXDzG0GrBV9loKy9Q="
    "lcl7EhWVyPcfAHEHMz3z57iFCwZsTKRwP/5FB+OaqZs=";
constexpr std::string_view streamPassword =
    "eMSnzajmPvwTtvcerEZyFjO2JwA0BWz3NN+kDCg5AYc="
    "5iICI8MRWZyHZ91iJ/QEzqF4VewXlhJ+CLT25Qlv5qc=";
static_assert(maskPassword.size() == 88 && streamPassword.size() == 88);
constexpr std::uint32_t tokenMask() {
    std::uint32_t result = 0x7F4A7C15;
    for (std::size_t i = 0; i < maskPassword.size(); ++i) {
        result ^= std::uint32_t(static_cast<unsigned char>(maskPassword[i])) << ((i & 3) * 8);
        result = std::rotl(result, 7) + 0x6A09E667u;
    }
    return result;
}
bool whitespace(unsigned char value) { return value == 32 || (value >= 9 && value <= 13); }
std::uint32_t hexGroup(std::string_view text) {
    // Four-byte native stream extraction accepts whitespace, a sign and 0x.
    // Failure leaves the initially zero integer; trailing bytes are ignored.
    std::size_t at = 0;
    while (at < text.size() && whitespace(static_cast<unsigned char>(text[at]))) ++at;
    const bool negative = at < text.size() && text[at] == '-';
    if (at < text.size() && (text[at] == '+' || text[at] == '-')) ++at;
    if (at + 1 < text.size() && text[at] == '0' && (text[at + 1] == 'x' || text[at + 1] == 'X')) at += 2;
    std::uint32_t value = 0;
    while (at < text.size()) {
        const unsigned char ch = static_cast<unsigned char>(text[at++]);
        const int digit = ch >= '0' && ch <= '9' ? ch - '0'
            : ch >= 'a' && ch <= 'f' ? ch - 'a' + 10
            : ch >= 'A' && ch <= 'F' ? ch - 'A' + 10 : -1;
        if (digit < 0) break;
        value = (value << 4) | static_cast<unsigned>(digit);
    }
    return negative ? 0u - value : value;
}
}

std::string decodeLoginToken(std::string_view encoded) {
    constexpr auto mask = tokenMask();
    std::string characters(encoded.size() / 4, char(0));
    for (std::size_t i = 0; i < characters.size(); ++i) {
        const auto word = hexGroup(encoded.substr(i * 4, 4));
        characters[i] = static_cast<char>((word >> 5) ^ (mask >> ((i & 3) * 8))
            ^ (static_cast<std::uint32_t>(i) * 37u));
    }
    const auto envelope = crypto::base64Decode(characters);
    if (envelope.size() < 28) return {};
    crypto::Bytes preimage(streamPassword.begin(), streamPassword.end());
    preimage.insert(preimage.end(), envelope.begin(), envelope.begin() + 12);
    const auto seed = crypto::sha256(preimage);
    std::array<std::uint8_t, 48> round{};
    std::copy(seed.begin(), seed.end(), round.begin());
    std::copy_n(envelope.begin(), 12, round.begin() + 32);
    std::string result(envelope.begin() + 28, envelope.end());
    std::uint32_t counter = 0;
    for (std::size_t offset = 0; offset < result.size(); offset += 32, ++counter) {
        round[44] = static_cast<std::uint8_t>(counter >> 24);
        round[45] = static_cast<std::uint8_t>(counter >> 16);
        round[46] = static_cast<std::uint8_t>(counter >> 8);
        round[47] = static_cast<std::uint8_t>(counter);
        const auto stream = crypto::sha256(round);
        for (std::size_t i = 0; i < std::min<std::size_t>(32, result.size() - offset); ++i)
            result[offset + i] = static_cast<char>(static_cast<unsigned char>(result[offset + i]) ^ stream[i]);
    }
    return result;
}

bool matchesLoginToken(std::string_view decoded, std::string_view hardware,
    std::string_view username, std::string_view profileToken, std::int64_t nowMilliseconds) {
    // Original type 19 compares four space-separated fields and ignores later
    // fields. It does not require the separate profile-complete flag.
    std::array<std::string_view, 4> fields{};
    std::size_t start = 0;
    for (unsigned i = 0; i < fields.size(); ++i) {
        const auto end = decoded.find(' ', start);
        if (i < 3 && end == std::string_view::npos) return false;
        if (i == 3 && start == decoded.size()) return false;
        fields[i] = decoded.substr(start, end == std::string_view::npos ? end : end - start);
        start = end == std::string_view::npos ? decoded.size() : end + 1;
    }
    if (fields[0] != hardware || fields[1] != username || fields[2] != profileToken) return false;
    // Preserve CRT decimal-prefix conversion, including signs, whitespace and
    // trailing non-digits. Overflow and an absent numeric prefix reject.
    const std::string timestampText(fields[3]);
    char* end = nullptr;
    errno = 0;
    const auto timestamp = std::strtoll(timestampText.c_str(), &end, 10);
    static_assert(sizeof(timestamp) == sizeof(std::int64_t));
    if (end == timestampText.c_str() || errno == ERANGE) return false;
    const auto delta = std::bit_cast<std::int64_t>(
        static_cast<std::uint64_t>(timestamp) - static_cast<std::uint64_t>(nowMilliseconds));
    return delta >= -300000 && delta <= 300000;
}
}
