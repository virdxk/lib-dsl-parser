#include "BorrowRecord.h"
#include <sstream>
#include <iostream>
#include <cstdlib>
#include <ctime>
#include <iomanip>

Date::Date(int year, int month, int day) 
    : year(year), month(month), day(day) {
}

Date::Date(const std::string& dateStr) {
    // Format: YYYY-MM-DD
    std::stringstream ss(dateStr);
    std::string token;
    
    if (std::getline(ss, token, '-')) {
        year = std::stoi(token);
    }
    if (std::getline(ss, token, '-')) {
        month = std::stoi(token);
    }
    if (std::getline(ss, token, '-')) {
        day = std::stoi(token);
    }
}

std::string Date::toString() const {
    std::ostringstream oss;
    oss << year << "-" << (month < 10 ? "0" : "") << month 
        << "-" << (day < 10 ? "0" : "") << day;
    return oss.str();
}

bool Date::isAfter(const Date& other) const {
    if (year != other.year) return year > other.year;
    if (month != other.month) return month > other.month;
    return day > other.day;
}

bool Date::operator<(const Date& other) const {
    if (year != other.year) return year < other.year;
    if (month != other.month) return month < other.month;
    return day < other.day;
}

Date getCurrentDate() {
    std::time_t t = std::time(nullptr);
    std::tm* now = std::localtime(&t);
    return Date(now->tm_year + 1900, now->tm_mon + 1, now->tm_mday);
}

BorrowRecord::BorrowRecord(const std::string& isbn, const std::string& readerName, 
                           const Date& borrowDate, const Date& returnDueDate)
    : isbn(isbn), readerName(readerName), borrowDate(borrowDate), 
      returnDueDate(returnDueDate), returned(false) {
    returnDate = Date(0, 0, 0);
}

std::string BorrowRecord::getIsbn() const {
    return isbn;
}

void BorrowRecord::setIsbn(const std::string& isbn) {
    this->isbn = isbn;
}

std::string BorrowRecord::getReaderName() const {
    return readerName;
}

void BorrowRecord::setReaderName(const std::string& readerName) {
    this->readerName = readerName;
}

Date BorrowRecord::getBorrowDate() const {
    return borrowDate;
}

void BorrowRecord::setBorrowDate(const Date& borrowDate) {
    this->borrowDate = borrowDate;
}

Date BorrowRecord::getReturnDueDate() const {
    return returnDueDate;
}

void BorrowRecord::setReturnDueDate(const Date& returnDueDate) {
    this->returnDueDate = returnDueDate;
}

Date BorrowRecord::getReturnDate() const {
    return returnDate;
}

void BorrowRecord::setReturnDate(const Date& returnDate) {
    this->returnDate = returnDate;
    returned = true;
}

bool BorrowRecord::isOverdue() const {
    if (returned) return false;
    Date current = getCurrentDate();
    return current.isAfter(returnDueDate);
}

bool BorrowRecord::isReturned() const {
    return returned;
}

std::string BorrowRecord::toString() const {
    std::ostringstream oss;
    oss << "BorrowRecord{isbn='" << isbn << "', readerName='" << readerName 
        << "', borrowDate=" << borrowDate.toString() 
        << ", returnDueDate=" << returnDueDate.toString() 
        << ", returnDate=" << (returned ? returnDate.toString() : "null") << "}";
    return oss.str();
}

