package com.library;

import Library.*;
import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAPackage.ServantNotActive;
import org.omg.PortableServer.POAPackage.WrongPolicy;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class LibraryServiceImpl extends LibraryServicePOA {
    private Map<String, Book> books = new ConcurrentHashMap<>();
    private Map<String, Reader> readers = new ConcurrentHashMap<>();
    private Map<String, List<BorrowRecord>> borrowRecords = new ConcurrentHashMap<>();
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private ORB orb;

    public void setORB(ORB orb) {
        this.orb = orb;
    }

    @Override
    public void addBook(Book book) throws LibraryException {
        try {
            if (books.containsKey(book.isbn)) {
                throw new LibraryException("Book with ISBN " + book.isbn + " already exists");
            }
            books.put(book.isbn, book);
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public void registerReader(Reader reader) throws LibraryException {
        try {
            if (readers.containsKey(reader.email)) {
                throw new LibraryException("Reader with email " + reader.email + " already exists");
            }
            readers.put(reader.email, reader);
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public void borrowBook(String isbn, String readerEmail, String borrowDateStr, String returnDueDateStr) 
            throws LibraryException {
        try {
            if (!books.containsKey(isbn)) {
                throw new LibraryException("Book with ISBN " + isbn + " not found");
            }
            
            if (!readers.containsKey(readerEmail)) {
                throw new LibraryException("Reader with email " + readerEmail + " not found");
            }
            
            LocalDate borrowDate = LocalDate.parse(borrowDateStr, dateFormatter);
            LocalDate returnDueDate = LocalDate.parse(returnDueDateStr, dateFormatter);
            
            String readerName = readers.get(readerEmail).fullName;
            BorrowRecord record = new BorrowRecord();
            record.isbn = isbn;
            record.readerName = readerName;
            record.borrowDate = borrowDateStr;
            record.returnDueDate = returnDueDateStr;
            record.returnDate = "";
            
            borrowRecords.computeIfAbsent(isbn, k -> new ArrayList<>()).add(record);
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public void returnBook(String isbn, String readerEmail, String returnDateStr) throws LibraryException {
        try {
            if (!borrowRecords.containsKey(isbn)) {
                throw new LibraryException("No borrow records found for ISBN " + isbn);
            }
            
            String readerName = readers.get(readerEmail).fullName;
            
            List<BorrowRecord> records = borrowRecords.get(isbn);
            for (BorrowRecord record : records) {
                if (record.readerName.equals(readerName) && 
                    (record.returnDate == null || record.returnDate.isEmpty())) {
                    record.returnDate = returnDateStr;
                    return;
                }
            }
            
            throw new LibraryException("No active borrow record found");
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public BorrowRecord[] getOverdueRecords() throws LibraryException {
        try {
            LocalDate today = LocalDate.now();
            List<BorrowRecord> overdue = borrowRecords.values().stream()
                    .flatMap(List::stream)
                    .filter(record -> {
                        if (record.returnDate == null || record.returnDate.isEmpty()) {
                            try {
                                LocalDate dueDate = LocalDate.parse(record.returnDueDate, dateFormatter);
                                return today.isAfter(dueDate);
                            } catch (Exception e) {
                                return false;
                            }
                        }
                        return false;
                    })
                    .collect(Collectors.toList());
            
            return overdue.toArray(new BorrowRecord[0]);
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Book getBook(String isbn) throws LibraryException {
        try {
            Book book = books.get(isbn);
            if (book == null) {
                throw new LibraryException("Book not found: " + isbn);
            }
            return book;
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Reader getReader(String email) throws LibraryException {
        try {
            Reader reader = readers.get(email);
            if (reader == null) {
                throw new LibraryException("Reader not found: " + email);
            }
            return reader;
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Book[] getAllBooks() throws LibraryException {
        try {
            return books.values().toArray(new Book[0]);
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Reader[] getAllReaders() throws LibraryException {
        try {
            return readers.values().toArray(new Reader[0]);
        } catch (Exception e) {
            LibraryException ex = new LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }
}

