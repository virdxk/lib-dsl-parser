#include "Book.h"
#include <sstream>
#include <map>

Book::Book(const std::string& title, int year, const std::string& isbn, 
           Genre genre, const Author& author)
    : title(title), year(year), isbn(isbn), genre(genre), author(author) {
}

std::string Book::getTitle() const {
    return title;
}

void Book::setTitle(const std::string& title) {
    this->title = title;
}

int Book::getYear() const {
    return year;
}

void Book::setYear(int year) {
    this->year = year;
}

std::string Book::getIsbn() const {
    return isbn;
}

void Book::setIsbn(const std::string& isbn) {
    this->isbn = isbn;
}

Genre Book::getGenre() const {
    return genre;
}

void Book::setGenre(Genre genre) {
    this->genre = genre;
}

Author Book::getAuthor() const {
    return author;
}

void Book::setAuthor(const Author& author) {
    this->author = author;
}

std::string Book::toString() const {
    std::map<Genre, std::string> genreMap = {
        {Genre::FICTION, "FICTION"},
        {Genre::SCIENCE, "SCIENCE"},
        {Genre::HISTORY, "HISTORY"},
        {Genre::BIOGRAPHY, "BIOGRAPHY"},
        {Genre::FANTASY, "FANTASY"},
        {Genre::MYSTERY, "MYSTERY"},
        {Genre::ROMANCE, "ROMANCE"},
        {Genre::OTHER, "OTHER"}
    };
    
    std::ostringstream oss;
    oss << "Book{title='" << title << "', year=" << year 
        << ", isbn='" << isbn << "', genre=" << genreMap[genre] 
        << ", author=" << author.toString() << "}";
    return oss.str();
}

