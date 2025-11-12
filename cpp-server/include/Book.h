#ifndef BOOK_H
#define BOOK_H

#include <string>
#include "Genre.h"
#include "Author.h"

class Book {
private:
    std::string title;
    int year;
    std::string isbn;
    Genre genre;
    Author author;

public:
    Book(const std::string& title, int year, const std::string& isbn, 
         Genre genre, const Author& author);
    
    std::string getTitle() const;
    void setTitle(const std::string& title);
    
    int getYear() const;
    void setYear(int year);
    
    std::string getIsbn() const;
    void setIsbn(const std::string& isbn);
    
    Genre getGenre() const;
    void setGenre(Genre genre);
    
    Author getAuthor() const;
    void setAuthor(const Author& author);
    
    std::string toString() const;
};

#endif // BOOK_H

