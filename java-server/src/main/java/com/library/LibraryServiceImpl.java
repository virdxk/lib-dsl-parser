package com.library;

import Library.*;
import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAPackage.ServantNotActive;
import org.omg.PortableServer.POAPackage.WrongPolicy;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class LibraryServiceImpl extends Library.LibraryServicePOA {
    private Map<String, Library.Book> books = new ConcurrentHashMap<String, Library.Book>();
    private Map<String, Library.Reader> readers = new ConcurrentHashMap<String, Library.Reader>();
    private Map<String, List<Library.BorrowRecord>> borrowRecords = new ConcurrentHashMap<String, List<Library.BorrowRecord>>();
    private ORB orb;

    public void setORB(ORB orb) {
        this.orb = orb;
    }

    @Override
    public void addBook(Library.Book book) throws Library.LibraryException {
        try {
            if (books.containsKey(book.isbn)) {
                Library.LibraryException ex = new Library.LibraryException();
                ex.message = "Book with ISBN " + book.isbn + " already exists";
                throw ex;
            }
            books.put(book.isbn, book);
        } catch (Library.LibraryException e) {
            throw e;
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public void registerReader(Library.Reader reader) throws Library.LibraryException {
        try {
            if (readers.containsKey(reader.email)) {
                Library.LibraryException ex = new Library.LibraryException();
                ex.message = "Reader with email " + reader.email + " already exists";
                throw ex;
            }
            readers.put(reader.email, reader);
        } catch (Library.LibraryException e) {
            throw e;
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public void borrowBook(String isbn, String readerEmail, String borrowDateStr, String returnDueDateStr) 
            throws Library.LibraryException {
        try {
            if (!books.containsKey(isbn)) {
                Library.LibraryException ex = new Library.LibraryException();
                ex.message = "Book with ISBN " + isbn + " not found";
                throw ex;
            }
            
            if (!readers.containsKey(readerEmail)) {
                Library.LibraryException ex = new Library.LibraryException();
                ex.message = "Reader with email " + readerEmail + " not found";
                throw ex;
            }
            
            String readerName = readers.get(readerEmail).fullName;
            Library.BorrowRecord record = new Library.BorrowRecord();
            record.isbn = isbn;
            record.readerName = readerName;
            record.borrowDate = borrowDateStr;
            record.returnDueDate = returnDueDateStr;
            record.returnDate = "";
            
            if (!borrowRecords.containsKey(isbn)) {
                borrowRecords.put(isbn, new ArrayList<Library.BorrowRecord>());
            }
            borrowRecords.get(isbn).add(record);
        } catch (Library.LibraryException e) {
            throw e;
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public void returnBook(String isbn, String readerEmail, String returnDateStr) throws Library.LibraryException {
        try {
            if (!borrowRecords.containsKey(isbn)) {
                Library.LibraryException ex = new Library.LibraryException();
                ex.message = "No borrow records found for ISBN " + isbn;
                throw ex;
            }
            
            if (!readers.containsKey(readerEmail)) {
                Library.LibraryException ex = new Library.LibraryException();
                ex.message = "Reader with email " + readerEmail + " not found";
                throw ex;
            }
            
            String readerName = readers.get(readerEmail).fullName;
            
            List<Library.BorrowRecord> records = borrowRecords.get(isbn);
            for (Library.BorrowRecord record : records) {
                if (record.readerName != null && record.readerName.equals(readerName) && 
                    (record.returnDate == null || record.returnDate.isEmpty())) {
                    record.returnDate = returnDateStr;
                    return;
                }
            }
            
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = "No active borrow record found";
            throw ex;
        } catch (Library.LibraryException e) {
            throw e;
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Library.BorrowRecord[] getOverdueRecords() throws Library.LibraryException {
        try {
            // Получаем сегодняшнюю дату в формате yyyy-MM-dd
            java.util.Calendar cal = java.util.Calendar.getInstance();
            int year = cal.get(java.util.Calendar.YEAR);
            int month = cal.get(java.util.Calendar.MONTH) + 1; // Calendar.MONTH начинается с 0
            int day = cal.get(java.util.Calendar.DAY_OF_MONTH);
            String today = String.format("%04d-%02d-%02d", year, month, day);
            
            List<Library.BorrowRecord> overdue = new ArrayList<Library.BorrowRecord>();
            for (List<Library.BorrowRecord> recordList : borrowRecords.values()) {
                for (Library.BorrowRecord record : recordList) {
                    if ((record.returnDate == null || record.returnDate.isEmpty()) &&
                        record.returnDueDate != null && !record.returnDueDate.isEmpty()) {
                        // Строковое сравнение дат в формате yyyy-MM-dd работает корректно
                        if (record.returnDueDate.compareTo(today) < 0) {
                            overdue.add(record);
                        }
                    }
                }
            }
            
            return overdue.toArray(new Library.BorrowRecord[0]);
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Library.Book getBook(String isbn) throws Library.LibraryException {
        try {
            Library.Book book = books.get(isbn);
            if (book == null) {
                Library.LibraryException ex = new Library.LibraryException();
                ex.message = "Book not found: " + isbn;
                throw ex;
            }
            return book;
        } catch (Library.LibraryException e) {
            throw e;
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Library.Reader getReader(String email) throws Library.LibraryException {
        try {
            Library.Reader reader = readers.get(email);
            if (reader == null) {
                Library.LibraryException ex = new Library.LibraryException();
                ex.message = "Reader not found: " + email;
                throw ex;
            }
            return reader;
        } catch (Library.LibraryException e) {
            throw e;
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Library.Book[] getAllBooks() throws Library.LibraryException {
        try {
            return books.values().toArray(new Library.Book[0]);
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }

    @Override
    public Library.Reader[] getAllReaders() throws Library.LibraryException {
        try {
            return readers.values().toArray(new Library.Reader[0]);
        } catch (Exception e) {
            Library.LibraryException ex = new Library.LibraryException();
            ex.message = e.getMessage();
            throw ex;
        }
    }
}
