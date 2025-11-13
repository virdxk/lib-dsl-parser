#include "LibraryServiceImpl.h"
#include <algorithm>
#include <sstream>
#include <iomanip>

LibraryServiceImpl::LibraryServiceImpl() {
}

LibraryServiceImpl::~LibraryServiceImpl() {
}

void LibraryServiceImpl::addBook(const Library::Book& bookData) {
    std::lock_guard<std::mutex> lock(booksMutex);
    if (books.find(std::string(bookData.isbn)) != books.end()) {
        throw Library::LibraryException();
    }
    books[std::string(bookData.isbn)] = bookData;
}

void LibraryServiceImpl::registerReader(const Library::Reader& readerData) {
    std::lock_guard<std::mutex> lock(readersMutex);
    if (readers.find(std::string(readerData.email)) != readers.end()) {
        throw Library::LibraryException();
    }
    readers[std::string(readerData.email)] = readerData;
}

void LibraryServiceImpl::borrowBook(const char* isbn, const char* readerEmail,
                                    const char* borrowDate, const char* returnDueDate) {
    std::lock_guard<std::mutex> lock(borrowRecordsMutex);
    
    std::string isbnStr(isbn);
    std::string emailStr(readerEmail);
    
    if (books.find(isbnStr) == books.end()) {
        throw Library::LibraryException();
    }
    
    if (readers.find(emailStr) == readers.end()) {
        throw Library::LibraryException();
    }
    
    Library::BorrowRecord record;
    record.isbn = CORBA::string_dup(isbn);
    record.readerName = CORBA::string_dup(readers[emailStr].fullName);
    record.borrowDate = CORBA::string_dup(borrowDate);
    record.returnDueDate = CORBA::string_dup(returnDueDate);
    record.returnDate = CORBA::string_dup("");
    
    borrowRecords[isbnStr].push_back(record);
}

void LibraryServiceImpl::returnBook(const char* isbn, const char* readerEmail,
                                    const char* returnDate) {
    std::lock_guard<std::mutex> lock(borrowRecordsMutex);
    
    std::string isbnStr(isbn);
    std::string emailStr(readerEmail);
    
    if (borrowRecords.find(isbnStr) == borrowRecords.end()) {
        throw Library::LibraryException();
    }
    
    std::string readerName(readers[emailStr].fullName);
    
    for (auto& record : borrowRecords[isbnStr]) {
        if (std::string(record.readerName) == readerName && 
            (record.returnDate == nullptr || strlen(record.returnDate) == 0)) {
            record.returnDate = CORBA::string_dup(returnDate);
            return;
        }
    }
    
    throw Library::LibraryException();
}

Library::BorrowRecordList* LibraryServiceImpl::getOverdueRecords() {
    std::lock_guard<std::mutex> lock(borrowRecordsMutex);
    
    Library::BorrowRecordList_var result = new Library::BorrowRecordList();
    
    // Простая проверка на просроченность (можно улучшить с парсингом дат)
    for (auto& pair : borrowRecords) {
        for (auto& record : pair.second) {
            if (record.returnDate == nullptr || strlen(record.returnDate) == 0) {
                // Проверка на просроченность (упрощенная)
                result->length(result->length() + 1);
                result[result->length() - 1] = record;
            }
        }
    }
    
    return result._retn();
}

Library::Book* LibraryServiceImpl::getBook(const char* isbn) {
    std::lock_guard<std::mutex> lock(booksMutex);
    
    std::string isbnStr(isbn);
    auto it = books.find(isbnStr);
    if (it == books.end()) {
        throw Library::LibraryException();
    }
    
    Library::Book* result = new Library::Book(it->second);
    return result;
}

Library::Reader* LibraryServiceImpl::getReader(const char* email) {
    std::lock_guard<std::mutex> lock(readersMutex);
    
    std::string emailStr(email);
    auto it = readers.find(emailStr);
    if (it == readers.end()) {
        throw Library::LibraryException();
    }
    
    Library::Reader* result = new Library::Reader(it->second);
    return result;
}

Library::BookList* LibraryServiceImpl::getAllBooks() {
    std::lock_guard<std::mutex> lock(booksMutex);
    
    Library::BookList_var result = new Library::BookList();
    result->length(books.size());
    
    int i = 0;
    for (const auto& pair : books) {
        result[i++] = pair.second;
    }
    
    return result._retn();
}

Library::ReaderList* LibraryServiceImpl::getAllReaders() {
    std::lock_guard<std::mutex> lock(readersMutex);
    
    Library::ReaderList_var result = new Library::ReaderList();
    result->length(readers.size());
    
    int i = 0;
    for (const auto& pair : readers) {
        result[i++] = pair.second;
    }
    
    return result._retn();
}

