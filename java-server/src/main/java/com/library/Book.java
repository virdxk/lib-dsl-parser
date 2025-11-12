package com.library;

public class Book {
    private String title;
    private int year;
    private String isbn;
    private Genre genre;
    private Author author;
    
    public Book(String title, int year, String isbn, Genre genre, Author author) {
        this.title = title;
        this.year = year;
        this.isbn = isbn;
        this.genre = genre;
        this.author = author;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public Genre getGenre() {
        return genre;
    }
    
    public void setGenre(Genre genre) {
        this.genre = genre;
    }
    
    public Author getAuthor() {
        return author;
    }
    
    public void setAuthor(Author author) {
        this.author = author;
    }
    
    @Override
    public String toString() {
        return "Book{title='" + title + "', year=" + year + ", isbn='" + isbn + 
               "', genre=" + genre + ", author=" + author + "}";
    }
}

