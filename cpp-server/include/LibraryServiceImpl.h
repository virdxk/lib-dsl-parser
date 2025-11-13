#ifndef LIBRARY_SERVICE_IMPL_H
#define LIBRARY_SERVICE_IMPL_H

#include <omniORB4/CORBA.h>
#include <omniORB4/poa.h>
#include "Library.hh"
#include <map>
#include <vector>
#include <string>
#include <mutex>

class LibraryServiceImpl : public POA_Library::LibraryService {
private:
    std::map<std::string, Library::Book> books;
    std::map<std::string, Library::Reader> readers;
    std::map<std::string, std::vector<Library::BorrowRecord>> borrowRecords;
    
    std::mutex booksMutex;
    std::mutex readersMutex;
    std::mutex borrowRecordsMutex;

public:
    LibraryServiceImpl();
    virtual ~LibraryServiceImpl();

    virtual void addBook(const Library::Book& book);
    virtual void registerReader(const Library::Reader& reader);
    virtual void borrowBook(const char* isbn, const char* readerEmail,
                           const char* borrowDate, const char* returnDueDate);
    virtual void returnBook(const char* isbn, const char* readerEmail,
                          const char* returnDate);
    virtual Library::BorrowRecordSeq* getOverdueRecords();
    virtual Library::Book* getBook(const char* isbn);
    virtual Library::Reader* getReader(const char* email);
    virtual Library::BookSeq* getAllBooks();
    virtual Library::ReaderSeq* getAllReaders();
};

#endif // LIBRARY_SERVICE_IMPL_H

