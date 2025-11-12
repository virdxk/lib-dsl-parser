package com.library;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LibraryServer {
    private static final int PORT = 8888;
    private LibraryService libraryService;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public LibraryServer() {
        this.libraryService = new LibraryService();
    }
    
    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Library Server started on port " + PORT);
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getRemoteSocketAddress());
                
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleClient(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
            
            String request;
            while ((request = in.readLine()) != null) {
                System.out.println("Received: " + request);
                String response = processRequest(request);
                out.println(response);
            }
        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    private String processRequest(String request) {
        try {
            String[] parts = request.split("\\|");
            if (parts.length == 0) {
                return "ERROR|Invalid request format";
            }
            
            String command = parts[0];
            
            switch (command) {
                case "ADD_BOOK":
                    return handleAddBook(parts);
                case "REGISTER_READER":
                    return handleRegisterReader(parts);
                case "BORROW":
                    return handleBorrow(parts);
                case "RETURN":
                    return handleReturn(parts);
                case "LIST_OVERDUE":
                    return handleListOverdue();
                case "GET_BOOK":
                    return handleGetBook(parts);
                case "GET_READER":
                    return handleGetReader(parts);
                case "LIST_BOOKS":
                    return handleListBooks();
                case "LIST_READERS":
                    return handleListReaders();
                default:
                    return "ERROR|Unknown command: " + command;
            }
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
    }
    
    private String handleAddBook(String[] parts) {
        if (parts.length != 7) {
            return "ERROR|Invalid ADD_BOOK format. Expected: ADD_BOOK|title|year|isbn|genre|authorName|authorCountry";
        }
        String title = parts[1];
        int year = Integer.parseInt(parts[2]);
        String isbn = parts[3];
        Genre genre = Genre.valueOf(parts[4].toUpperCase());
        String authorName = parts[5];
        String authorCountry = parts[6];
        
        Author author = new Author(authorName, authorCountry);
        libraryService.addBook(title, year, isbn, genre, author);
        return "OK|Book added: " + isbn;
    }
    
    private String handleRegisterReader(String[] parts) {
        if (parts.length != 3) {
            return "ERROR|Invalid REGISTER_READER format";
        }
        String fullName = parts[1];
        String email = parts[2];
        libraryService.registerReader(fullName, email);
        return "OK|Reader registered: " + email;
    }
    
    private String handleBorrow(String[] parts) {
        if (parts.length != 5) {
            return "ERROR|Invalid BORROW format";
        }
        String isbn = parts[1];
        String readerEmail = parts[2];
        String borrowDate = parts[3];
        String returnDueDate = parts[4];
        libraryService.borrowBook(isbn, readerEmail, borrowDate, returnDueDate);
        return "OK|Book borrowed: " + isbn;
    }
    
    private String handleReturn(String[] parts) {
        if (parts.length != 4) {
            return "ERROR|Invalid RETURN format";
        }
        String isbn = parts[1];
        String readerEmail = parts[2];
        String returnDate = parts[3];
        libraryService.returnBook(isbn, readerEmail, returnDate);
        return "OK|Book returned: " + isbn;
    }
    
    private String handleListOverdue() {
        List<BorrowRecord> overdue = libraryService.getOverdueRecords();
        StringBuilder result = new StringBuilder("OK|");
        if (overdue.isEmpty()) {
            result.append("No overdue records");
        } else {
            for (BorrowRecord record : overdue) {
                result.append(record.toString()).append(";");
            }
        }
        return result.toString();
    }
    
    private String handleGetBook(String[] parts) {
        if (parts.length != 2) {
            return "ERROR|Invalid GET_BOOK format";
        }
        String isbn = parts[1];
        Book book = libraryService.getBook(isbn);
        if (book == null) {
            return "ERROR|Book not found: " + isbn;
        }
        return "OK|" + book.toString();
    }
    
    private String handleGetReader(String[] parts) {
        if (parts.length != 2) {
            return "ERROR|Invalid GET_READER format";
        }
        String email = parts[1];
        Reader reader = libraryService.getReader(email);
        if (reader == null) {
            return "ERROR|Reader not found: " + email;
        }
        return "OK|" + reader.toString();
    }
    
    private String handleListBooks() {
        List<Book> books = libraryService.getAllBooks();
        StringBuilder result = new StringBuilder("OK|");
        if (books.isEmpty()) {
            result.append("No books");
        } else {
            for (Book book : books) {
                result.append(book.toString()).append(";");
            }
        }
        return result.toString();
    }
    
    private String handleListReaders() {
        List<Reader> readers = libraryService.getAllReaders();
        StringBuilder result = new StringBuilder("OK|");
        if (readers.isEmpty()) {
            result.append("No readers");
        } else {
            for (Reader reader : readers) {
                result.append(reader.toString()).append(";");
            }
        }
        return result.toString();
    }
    
    public static void main(String[] args) {
        LibraryServer server = new LibraryServer();
        server.start();
    }
}

