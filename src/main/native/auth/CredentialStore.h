#pragma once
#include "LoginWindow.h"

namespace southside::auth {
// Original CBAA0/CA7D0/C9D70/C9760. Location is the process working directory.
std::optional<SavedCredentials> readSavedCredentials();
void saveCredentials(const SavedCredentials& credentials);
}
