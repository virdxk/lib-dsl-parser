#include "LibraryService.h"
#include <stdexcept>
#include <algorithm>

void LibraryService::addBook(const std::string& title, int year, const std::string& isbn, 
                             Genre genre, const Author& author) {
    Book book(title, year, isbn, genre, author);
    books.insert(std::make_pair(isbn, book));
}

void LibraryService::registerReader(const std::string& fullName, const std::string& email) {
    Reader reader(fullName, email);
    readers.insert(std::make_pair(email, reader));
}

void LibraryService::borrowBook(const std::string& isbn, const std::string& readerEmail, 
                                const std::string& borrowDateStr, const std::string& returnDueDateStr) {
    if (books.find(isbn) == books.end()) {
        throw std::runtime_error("Book with ISBN " + isbn + " not found");
    }
    
    auto readerIt = readers.find(readerEmail);
    if (readerIt == readers.end()) {
        throw std::runtime_error("Reader with email " + readerEmail + " not found");
    }
    
    Date borrowDate(borrowDateStr);
    Date returnDueDate(returnDueDateStr);
    
    std::string readerName = readerIt->second.getFullName();
    BorrowRecord record(isbn, readerName, borrowDate, returnDueDate);
    
    borrowRecords[isbn].push_back(record);
}

void LibraryService::returnBook(const std::string& isbn, const std::string& readerEmail, 
                                const std::string& returnDateStr) {
    if (borrowRecords.find(isbn) == borrowRecords.end()) {
        throw std::runtime_error("No borrow records found for ISBN " + isbn);
    }
    
    auto readerIt = readers.find(readerEmail);
    if (readerIt == readers.end()) {
        throw std::runtime_error("Reader with email " + readerEmail + " not found");
    }
    
    std::string readerName = readerIt->second.getFullName();
    Date returnDate(returnDateStr);
    
    std::vector<BorrowRecord>& records = borrowRecords[isbn];
    for (auto& record : records) {
        if (record.getReaderName() == readerName && !record.isReturned()) {
            record.setReturnDate(returnDate);
            return;
        }
    }
    
    throw std::runtime_error("No active borrow record found");
}

std::vector<BorrowRecord> LibraryService::getOverdueRecords() const {
    std::vector<BorrowRecord> overdue;
    Date today = getCurrentDate();
    
    for (const auto& pair : borrowRecords) {
        for (const auto& record : pair.second) {
            if (!record.isReturned() && record.isOverdue()) {
                overdue.push_back(record);
            }
        }
    }
    
    return overdue;
}

Book* LibraryService::getBook(const std::string& isbn) {
    auto it = books.find(isbn);
    if (it != books.end()) {
        return &it->second;
    }
    return nullptr;
}

Reader* LibraryService::getReader(const std::string& email) {
    auto it = readers.find(email);
    if (it != readers.end()) {
        return &it->second;
    }
    return nullptr;
}

std::vector<Book> LibraryService::getAllBooks() const {
    std::vector<Book> result;
    for (const auto& pair : books) {
        result.push_back(pair.second);
    }
    return result;
}

std::vector<Reader> LibraryService::getAllReaders() const {
    std::vector<Reader> result;
    for (const auto& pair : readers) {
        result.push_back(pair.second);
    }
    return result;
}

