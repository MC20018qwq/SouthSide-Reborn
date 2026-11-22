#include "Crypto.h"
#include <windows.h>
#include <bcrypt.h>
#include <algorithm>
#include <cwchar>
#include <limits>
#include <stdexcept>

namespace southside::auth::crypto {
namespace {
// CNG supplies ordinary digest primitives. Protocol formatting below follows
// the recovered native helpers; this does not reproduce their compiler ABI.
void check(NTSTATUS status, const char* operation) {
    if (status < 0) throw std::runtime_error(operation);
}
ULONG sizeOf(std::size_t size) {
    if (size > std::numeric_limits<ULONG>::max()) throw std::length_error("CNG input too large");
    return static_cast<ULONG>(size);
}
PUCHAR input(std::span<const std::uint8_t> value) {
    return const_cast<PUCHAR>(value.data());
}
struct Algorithm {
    BCRYPT_ALG_HANDLE handle = nullptr;
    ~Algorithm() { if (handle) BCryptCloseAlgorithmProvider(handle, 0); }
};
struct Hash {
    BCRYPT_HASH_HANDLE handle = nullptr;
    ~Hash() { if (handle) BCryptDestroyHash(handle); }
};
struct SymmetricKey {
    BCRYPT_KEY_HANDLE handle = nullptr;
    ~SymmetricKey() { if (handle) BCryptDestroyKey(handle); }
};
Bytes cipher(LPCWSTR mode, std::span<const std::uint8_t> data,
             std::span<const std::uint8_t> keyBytes, bool encrypt,
             BCRYPT_AUTHENTICATED_CIPHER_MODE_INFO* authentication = nullptr) {
    if (keyBytes.size() != 32) throw std::invalid_argument("AES-256 requires a 32-byte key");
    Algorithm provider;
    check(BCryptOpenAlgorithmProvider(&provider.handle, BCRYPT_AES_ALGORITHM, nullptr, 0),
        "AES provider unavailable");
    check(BCryptSetProperty(provider.handle, BCRYPT_CHAINING_MODE,
        reinterpret_cast<PUCHAR>(const_cast<wchar_t*>(mode)),
        sizeOf((std::wcslen(mode) + 1) * sizeof(wchar_t)), 0), "AES mode unavailable");
    DWORD objectSize = 0, returned = 0;
    check(BCryptGetProperty(provider.handle, BCRYPT_OBJECT_LENGTH,
        reinterpret_cast<PUCHAR>(&objectSize), sizeof(objectSize), &returned, 0), "AES object size unavailable");
    Bytes storage(objectSize);
    SymmetricKey key;
    check(BCryptGenerateSymmetricKey(provider.handle, &key.handle, storage.data(), objectSize,
        input(keyBytes), sizeOf(keyBytes.size()), 0), "AES key initialization failed");
    Bytes result(std::max<std::size_t>(1, data.size()));
    ULONG written = 0;
    const auto status = encrypt
        ? BCryptEncrypt(key.handle, input(data), sizeOf(data.size()), authentication, nullptr, 0,
            result.data(), sizeOf(result.size()), &written, 0)
        : BCryptDecrypt(key.handle, input(data), sizeOf(data.size()), authentication, nullptr, 0,
            result.data(), sizeOf(result.size()), &written, 0);
    check(status, encrypt ? "AES encryption failed" : "AES decryption failed");
    result.resize(written);
    return result;
}
Bytes digest(LPCWSTR algorithm, std::span<const std::uint8_t> value,
             std::span<const std::uint8_t> key, bool hmac) {
    Algorithm provider;
    check(BCryptOpenAlgorithmProvider(&provider.handle, algorithm, nullptr,
        hmac ? BCRYPT_ALG_HANDLE_HMAC_FLAG : 0), "BCryptOpenAlgorithmProvider failed");
    DWORD objectSize = 0, digestSize = 0, returned = 0;
    check(BCryptGetProperty(provider.handle, BCRYPT_OBJECT_LENGTH,
        reinterpret_cast<PUCHAR>(&objectSize), sizeof(objectSize), &returned, 0), "Hash object size unavailable");
    check(BCryptGetProperty(provider.handle, BCRYPT_HASH_LENGTH,
        reinterpret_cast<PUCHAR>(&digestSize), sizeof(digestSize), &returned, 0), "Hash length unavailable");
    Bytes storage(objectSize), result(digestSize);
    Hash hash;
    check(BCryptCreateHash(provider.handle, &hash.handle, storage.data(), objectSize,
        hmac ? input(key) : nullptr, hmac ? sizeOf(key.size()) : 0, 0), "BCryptCreateHash failed");
    if (!value.empty())
        check(BCryptHashData(hash.handle, input(value), sizeOf(value.size()), 0), "BCryptHashData failed");
    check(BCryptFinishHash(hash.handle, result.data(), digestSize, 0), "BCryptFinishHash failed");
    return result;
}
constexpr std::string_view alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
}

std::span<const std::uint8_t> bytes(std::string_view value) {
    return {reinterpret_cast<const std::uint8_t*>(value.data()), value.size()};
}
Bytes md5(std::string_view value) { return digest(BCRYPT_MD5_ALGORITHM, bytes(value), {}, false); }
Bytes sha256(std::span<const std::uint8_t> value) { return digest(BCRYPT_SHA256_ALGORITHM, value, {}, false); }
Bytes sha256(std::string_view value) { return sha256(bytes(value)); }
std::string lowercaseHex(std::span<const std::uint8_t> value) {
    constexpr char digits[] = "0123456789abcdef";
    std::string result;
    result.reserve(value.size() * 2);
    for (auto byte : value) { result += digits[byte >> 4]; result += digits[byte & 15]; }
    return result;
}
std::string base64Encode(std::span<const std::uint8_t> value) {
    std::string result;
    result.reserve((value.size() + 2) / 3 * 4);
    for (std::size_t at = 0; at < value.size(); at += 3) {
        const bool second = at + 1 < value.size(), third = at + 2 < value.size();
        const std::uint32_t word = (std::uint32_t(value[at]) << 16)
            | (second ? std::uint32_t(value[at + 1]) << 8 : 0)
            | (third ? std::uint32_t(value[at + 2]) : 0);
        result += alphabet[(word >> 18) & 63];
        result += alphabet[(word >> 12) & 63];
        result += second ? alphabet[(word >> 6) & 63] : '=';
        result += third ? alphabet[word & 63] : '=';
    }
    return result;
}
Bytes base64Decode(std::string_view value) {
    // Original 0x7A2A0 -> 0x1C6C9E0: stop at '=', skip HT/LF/CR/SP,
    // discard the entire result on an invalid byte. No extra padding gate.
    Bytes result;
    std::uint32_t accumulator = 0;
    int bits = -8;
    for (unsigned char ch : value) {
        if (ch == '=') break;
        if (ch <= 32 && ((0x100002600ULL >> ch) & 1)) continue;
        const auto digit = alphabet.find(static_cast<char>(ch));
        if (digit == std::string_view::npos) return {};
        accumulator = (accumulator << 6) | static_cast<std::uint32_t>(digit);
        bits += 6;
        if (bits >= 0) {
            result.push_back(static_cast<std::uint8_t>(accumulator >> bits));
            bits -= 8;
        }
    }
    return result;
}
std::string filteredHmacSha256(std::string_view key, std::string_view value) {
    auto result = base64Encode(digest(BCRYPT_SHA256_ALGORITHM, bytes(value), bytes(key), true));
    // Only the computed signature is filtered, using ASCII alphanumeric bytes.
    std::erase_if(result, [](unsigned char ch) {
        return !((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9'));
    });
    return result;
}
Bytes aes256Ecb(std::span<const std::uint8_t> value, std::span<const std::uint8_t> key, bool encrypt) {
    if (value.size() % 16) throw std::invalid_argument("ECB input is not block aligned");
    return cipher(BCRYPT_CHAIN_MODE_ECB, value, key, encrypt);
}
bool verifyP256(std::span<const std::uint8_t> publicXY, std::span<const std::uint8_t> value,
                std::span<const std::uint8_t> signature) {
    if (publicXY.size() != 64 || signature.size() != 64) return false;
    Algorithm provider;
    check(BCryptOpenAlgorithmProvider(&provider.handle, BCRYPT_ECDSA_P256_ALGORITHM, nullptr, 0), "ECDSA provider unavailable");
    BCRYPT_ECCKEY_BLOB header{BCRYPT_ECDSA_PUBLIC_P256_MAGIC, 32};
    Bytes blob(sizeof(header) + publicXY.size());
    std::copy_n(reinterpret_cast<const std::uint8_t*>(&header), sizeof(header), blob.begin());
    std::copy(publicXY.begin(), publicXY.end(), blob.begin() + sizeof(header));
    SymmetricKey key;
    check(BCryptImportKeyPair(provider.handle, nullptr, BCRYPT_ECCPUBLIC_BLOB, &key.handle,
        blob.data(), sizeOf(blob.size()), 0), "Access public key import failed");
    const auto digest = sha256(value);
    return BCryptVerifySignature(key.handle, nullptr, input(digest), sizeOf(digest.size()),
        input(signature), sizeOf(signature.size()), 0) >= 0;
}
Bytes randomBytes(std::size_t count) {
    Bytes result(count);
    if (count) check(BCryptGenRandom(nullptr, result.data(), sizeOf(count), BCRYPT_USE_SYSTEM_PREFERRED_RNG),
        "Random nonce generation failed");
    return result;
}
GcmCiphertext aes256GcmEncrypt(std::span<const std::uint8_t> value,
    std::span<const std::uint8_t> key, std::span<const std::uint8_t> nonce) {
    if (nonce.size() != 12) throw std::invalid_argument("Credential nonce must contain 12 bytes");
    GcmCiphertext result;
    result.tag.resize(16);
    BCRYPT_AUTHENTICATED_CIPHER_MODE_INFO info;
    BCRYPT_INIT_AUTH_MODE_INFO(info);
    info.pbNonce = input(nonce);
    info.cbNonce = sizeOf(nonce.size());
    info.pbTag = result.tag.data();
    info.cbTag = sizeOf(result.tag.size());
    result.ciphertext = cipher(BCRYPT_CHAIN_MODE_GCM, value, key, true, &info);
    return result;
}
Bytes aes256GcmDecrypt(std::span<const std::uint8_t> value,
    std::span<const std::uint8_t> key, std::span<const std::uint8_t> nonce,
    std::span<const std::uint8_t> tag) {
    if (nonce.size() != 12 || tag.size() != 16)
        throw std::invalid_argument("Invalid credential nonce or tag length");
    Bytes tagCopy(tag.begin(), tag.end());
    BCRYPT_AUTHENTICATED_CIPHER_MODE_INFO info;
    BCRYPT_INIT_AUTH_MODE_INFO(info);
    info.pbNonce = input(nonce);
    info.cbNonce = sizeOf(nonce.size());
    info.pbTag = tagCopy.data();
    info.cbTag = sizeOf(tagCopy.size());
    return cipher(BCRYPT_CHAIN_MODE_GCM, value, key, false, &info);
}
}
