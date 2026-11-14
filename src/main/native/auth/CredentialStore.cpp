#include "CredentialStore.h"
#include "Crypto.h"
#include "HardwareId.h"
#include <filesystem>
#include <fstream>
#include <iterator>
#include <vector>

namespace southside::auth {
namespace {
std::filesystem::path credentialPath() {
    return std::filesystem::current_path() / "SouthCredentials.dat";
}
std::optional<SavedCredentials> parseCredentials(std::string_view plaintext) {
    std::vector<std::string_view> fields;
    for (std::size_t start = 0; start < plaintext.size();) {
        const auto end = plaintext.find('\n', start);
        fields.push_back(plaintext.substr(start, end == plaintext.npos ? end : end - start));
        if (end == plaintext.npos) break;
        start = end + 1;
    }
    if (fields.size() != 3) return std::nullopt;
    return SavedCredentials{std::string(fields[0]), std::string(fields[1]), true, fields[2] == "1"};
}
}

std::optional<SavedCredentials> readSavedCredentials() {
    std::ifstream file(credentialPath(), std::ios::binary);
    if (!file) return std::nullopt;
    std::string text(std::istreambuf_iterator<char>(file), {});
    const auto end = text.find_last_not_of(" \t\r\n");
    if (end == std::string::npos) return std::nullopt;
    text.resize(end + 1);
    const auto envelope = crypto::base64Decode(text);
    if (envelope.size() <= 28) return std::nullopt;
    const auto key = crypto::sha256(currentHardwareId());
    const auto bytes = std::span<const std::uint8_t>(envelope);
    auto plaintext = crypto::aes256GcmDecrypt(bytes.subspan(12, bytes.size() - 28),
        key, bytes.first(12), bytes.last(16));
    const auto result = parseCredentials(std::string_view(
        reinterpret_cast<const char*>(plaintext.data()), plaintext.size()));
    std::fill(plaintext.begin(), plaintext.end(), 0);
    return result;
}

void saveCredentials(const SavedCredentials& credentials) {
    if (!credentials.rememberPassword) {
        std::filesystem::remove(credentialPath());
        return;
    }
    const auto key = crypto::sha256(currentHardwareId());
    const auto nonce = crypto::randomBytes(12);
    std::string plaintext = credentials.username + "\n" + credentials.password + "\n"
        + (credentials.automaticLogin ? "1" : "0");
    const auto encrypted = crypto::aes256GcmEncrypt(crypto::bytes(plaintext), key, nonce);
    std::fill(plaintext.begin(), plaintext.end(), 0);
    auto envelope = nonce;
    envelope.insert(envelope.end(), encrypted.ciphertext.begin(), encrypted.ciphertext.end());
    envelope.insert(envelope.end(), encrypted.tag.begin(), encrypted.tag.end());
    std::ofstream file(credentialPath(), std::ios::binary | std::ios::trunc);
    file << crypto::base64Encode(envelope);
}
}
