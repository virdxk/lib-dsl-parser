#ifndef BORROWRECORD_H
#define BORROWRECORD_H

#include <string>
#include <ctime>

struct Date {
    int year;
    int month;
    int day;
    
    Date(int year = 0, int month = 0, int day = 0);
    Date(const std::string& dateStr);
    std::string toString() const;
    bool isAfter(const Date& other) const;
    bool operator<(const Date& other) const;
};

Date getCurrentDate();

class BorrowRecord {
private:
    std::string isbn;
    std::string readerName;
    Date borrowDate;
    Date returnDueDate;
    Date returnDate;
    bool returned;

public:
    BorrowRecord(const std::string& isbn, const std::string& readerName, 
                 const Date& borrowDate, const Date& returnDueDate);
    
    std::string getIsbn() const;
    void setIsbn(const std::string& isbn);
    
    std::string getReaderName() const;
    void setReaderName(const std::string& readerName);
    
    Date getBorrowDate() const;
    void setBorrowDate(const Date& borrowDate);
    
    Date getReturnDueDate() const;
    void setReturnDueDate(const Date& returnDueDate);
    
    Date getReturnDate() const;
    void setReturnDate(const Date& returnDate);
    
    bool isOverdue() const;
    bool isReturned() const;
    
    std::string toString() const;
};

#endif // BORROWRECORD_H

