#include "Author.h"
#include <sstream>

Author::Author(const std::string& fullName, const std::string& country)
    : fullName(fullName), country(country) {
}

std::string Author::getFullName() const {
    return fullName;
}

void Author::setFullName(const std::string& fullName) {
    this->fullName = fullName;
}

std::string Author::getCountry() const {
    return country;
}

void Author::setCountry(const std::string& country) {
    this->country = country;
}

std::string Author::toString() const {
    std::ostringstream oss;
    oss << "Author{fullName='" << fullName << "', country='" << country << "'}";
    return oss.str();
}

