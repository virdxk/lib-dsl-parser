#ifndef LIBRARYSERVICE_H
#define LIBRARYSERVICE_H

#include <string>
#include <map>
#include <vector>
#include <memory>
#include "Book.h"
#include "Reader.h"
#include "BorrowRecord.h"
#include "Genre.h"

class LibraryService {
private:
    std::map<std::string, Book> books;
    std::map<std::string, Reader> readers;
    std::map<std::string, std::vector<BorrowRecord>> borrowRecords;
    
public:
    void addBook(const std::string& title, int year, const std::string& isbn, 
                 Genre genre, const Author& author);
    void registerReader(const std::string& fullName, const std::string& email);
    void borrowBook(const std::string& isbn, const std::string& readerEmail, 
                    const std::string& borrowDateStr, const std::string& returnDueDateStr);
    void returnBook(const std::string& isbn, const std::string& readerEmail, 
                    const std::string& returnDateStr);
    std::vector<BorrowRecord> getOverdueRecords() const;
    Book* getBook(const std::string& isbn);
    Reader* getReader(const std::string& email);
    std::vector<Book> getAllBooks() const;
    std::vector<Reader> getAllReaders() const;
};

#endif // LIBRARYSERVICE_H

