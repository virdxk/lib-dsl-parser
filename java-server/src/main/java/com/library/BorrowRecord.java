package com.library;

import java.time.LocalDate;

public class BorrowRecord {
    private String isbn;
    private String readerName;
    private LocalDate borrowDate;
    private LocalDate returnDueDate;
    private LocalDate returnDate;
    
    public BorrowRecord(String isbn, String readerName, LocalDate borrowDate, LocalDate returnDueDate) {
        this.isbn = isbn;
        this.readerName = readerName;
        this.borrowDate = borrowDate;
        this.returnDueDate = returnDueDate;
        this.returnDate = null;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public String getReaderName() {
        return readerName;
    }
    
    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }
    
    public LocalDate getBorrowDate() {
        return borrowDate;
    }
    
    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }
    
    public LocalDate getReturnDueDate() {
        return returnDueDate;
    }
    
    public void setReturnDueDate(LocalDate returnDueDate) {
        this.returnDueDate = returnDueDate;
    }
    
    public LocalDate getReturnDate() {
        return returnDate;
    }
    
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
    
    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(returnDueDate);
    }
    
    @Override
    public String toString() {
        return "BorrowRecord{isbn='" + isbn + "', readerName='" + readerName + 
               "', borrowDate=" + borrowDate + ", returnDueDate=" + returnDueDate + 
               ", returnDate=" + returnDate + "}";
    }
}

