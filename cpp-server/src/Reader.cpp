#include "Reader.h"
#include <sstream>

Reader::Reader(const std::string& fullName, const std::string& email)
    : fullName(fullName), email(email) {
}

std::string Reader::getFullName() const {
    return fullName;
}

void Reader::setFullName(const std::string& fullName) {
    this->fullName = fullName;
}

std::string Reader::getEmail() const {
    return email;
}

void Reader::setEmail(const std::string& email) {
    this->email = email;
}

std::string Reader::toString() const {
    std::ostringstream oss;
    oss << "Reader{fullName='" << fullName << "', email='" << email << "'}";
    return oss.str();
}

