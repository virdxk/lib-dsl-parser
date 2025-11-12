package com.library;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class LibraryService {
    private Map<String, Book> books = new ConcurrentHashMap<>();
    private Map<String, Reader> readers = new ConcurrentHashMap<>();
    private Map<String, List<BorrowRecord>> borrowRecords = new ConcurrentHashMap<>();
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public void addBook(String title, int year, String isbn, Genre genre, Author author) {
        Book book = new Book(title, year, isbn, genre, author);
        books.put(isbn, book);
    }
    
    public void registerReader(String fullName, String email) {
        Reader reader = new Reader(fullName, email);
        readers.put(email, reader);
    }
    
    public void borrowBook(String isbn, String readerEmail, String borrowDateStr, String returnDueDateStr) {
        if (!books.containsKey(isbn)) {
            throw new IllegalArgumentException("Book with ISBN " + isbn + " not found");
        }
        
        if (!readers.containsKey(readerEmail)) {
            throw new IllegalArgumentException("Reader with email " + readerEmail + " not found");
        }
        
        LocalDate borrowDate = LocalDate.parse(borrowDateStr, dateFormatter);
        LocalDate returnDueDate = LocalDate.parse(returnDueDateStr, dateFormatter);
        
        String readerName = readers.get(readerEmail).getFullName();
        BorrowRecord record = new BorrowRecord(isbn, readerName, borrowDate, returnDueDate);
        
        borrowRecords.computeIfAbsent(isbn, k -> new ArrayList<>()).add(record);
    }
    
    public void returnBook(String isbn, String readerEmail, String returnDateStr) {
        if (!borrowRecords.containsKey(isbn)) {
            throw new IllegalArgumentException("No borrow records found for ISBN " + isbn);
        }
        
        String readerName = readers.get(readerEmail).getFullName();
        LocalDate returnDate = LocalDate.parse(returnDateStr, dateFormatter);
        
        List<BorrowRecord> records = borrowRecords.get(isbn);
        for (BorrowRecord record : records) {
            if (record.getReaderName().equals(readerName) && record.getReturnDate() == null) {
                record.setReturnDate(returnDate);
                return;
            }
        }
        
        throw new IllegalArgumentException("No active borrow record found");
    }
    
    public List<BorrowRecord> getOverdueRecords() {
        LocalDate today = LocalDate.now();
        return borrowRecords.values().stream()
                .flatMap(List::stream)
                .filter(record -> record.getReturnDate() == null && today.isAfter(record.getReturnDueDate()))
                .collect(Collectors.toList());
    }
    
    public Book getBook(String isbn) {
        return books.get(isbn);
    }
    
    public Reader getReader(String email) {
        return readers.get(email);
    }
    
    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }
    
    public List<Reader> getAllReaders() {
        return new ArrayList<>(readers.values());
    }
}

