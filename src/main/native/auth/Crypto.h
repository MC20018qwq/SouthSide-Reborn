#pragma once

#include <cstdint>
#include <span>
#include <string>
#include <string_view>
#include <vector>

namespace southside::auth::crypto {
using Bytes = std::vector<std::uint8_t>;
std::span<const std::uint8_t> bytes(std::string_view value);
Bytes md5(std::string_view value);
Bytes sha256(std::span<const std::uint8_t> value);
Bytes sha256(std::string_view value);
std::string lowercaseHex(std::span<const std::uint8_t> value);
std::string base64Encode(std::span<const std::uint8_t> value);
Bytes base64Decode(std::string_view value);
std::string filteredHmacSha256(std::string_view key, std::string_view value);
// Raw ECB: padding belongs to the recovered packet encoder/decoder.
Bytes aes256Ecb(std::span<const std::uint8_t> input, std::span<const std::uint8_t> key, bool encrypt);
struct GcmCiphertext { Bytes ciphertext, tag; };
Bytes randomBytes(std::size_t count);
bool verifyP256(std::span<const std::uint8_t> publicXY, std::span<const std::uint8_t> value, std::span<const std::uint8_t> signature);
GcmCiphertext aes256GcmEncrypt(std::span<const std::uint8_t> input,
    std::span<const std::uint8_t> key, std::span<const std::uint8_t> nonce);
Bytes aes256GcmDecrypt(std::span<const std::uint8_t> input,
    std::span<const std::uint8_t> key, std::span<const std::uint8_t> nonce,
    std::span<const std::uint8_t> tag);
}
