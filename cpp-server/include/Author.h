#ifndef AUTHOR_H
#define AUTHOR_H

#include <string>

class Author {
private:
    std::string fullName;
    std::string country;

public:
    Author(const std::string& fullName, const std::string& country);
    
    std::string getFullName() const;
    void setFullName(const std::string& fullName);
    
    std::string getCountry() const;
    void setCountry(const std::string& country);
    
    std::string toString() const;
};

#endif // AUTHOR_H

