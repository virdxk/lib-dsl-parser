#ifndef READER_H
#define READER_H

#include <string>

class Reader {
private:
    std::string fullName;
    std::string email;

public:
    Reader(const std::string& fullName, const std::string& email);
    
    std::string getFullName() const;
    void setFullName(const std::string& fullName);
    
    std::string getEmail() const;
    void setEmail(const std::string& email);
    
    std::string toString() const;
};

#endif // READER_H

