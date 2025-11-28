package com.library;

import Library.*;
import org.omg.CORBA.ORB;
import org.omg.CORBA.ORBPackage.InvalidName;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.Paths;

public class LibraryClient {
    private static Library.LibraryService libraryService;
    private static ORB orb;
    
    public static void main(String[] args) {
        try {
            // Инициализация ORB
            Properties props = new Properties();
            props.put("org.omg.CORBA.ORBInitialPort", "1050");
            // Use SERVER_HOST environment variable or default to localhost
            String serverHost = System.getenv("SERVER_HOST");
            if (serverHost == null || serverHost.isEmpty()) {
                serverHost = "localhost";
            }
            props.put("org.omg.CORBA.ORBInitialHost", serverHost);
            
            orb = ORB.init(args, props);
            
            // Чтение IOR из файла
            String iorFilePath = "../java-server/LibraryService.ior";
            String iorFile;

            try {
                byte[] bytes = Files.readAllBytes(Paths.get(iorFilePath));
                iorFile = new String(bytes, StandardCharsets.UTF_8);
            } catch (IOException e) {
                System.err.println("Error reading ior file: " + e.getMessage());
                iorFile = null;
            }

            if (iorFile == null || iorFile.isEmpty()) {
                System.err.println("Error: ior file is empty or does not exist, iorFilePath=" + iorFilePath);
            }
            
            // Wait for IOR file to be created (server needs time to start)
            String ior = waitForIOR(iorFilePath, 10); // Wait up to 30 seconds
            if (ior == null) {
                System.err.println("Error: Could not read IOR from " + iorFile);
                System.err.println("Make sure the server is running and IOR file exists");
                return;
            }
            
            // Получение ссылки на объект
            org.omg.CORBA.Object obj = orb.string_to_object(ior);
            libraryService = Library.LibraryServiceHelper.narrow(obj);
            
            if (libraryService == null) {
                System.err.println("Error: Could not narrow object reference");
                return;
            }
            
            System.out.println("Connected to Library Server via CORBA");
            System.out.println("Library Client - Enter commands:");
            System.out.println("1. ADD_BOOK|title|year|isbn|genre|authorName|authorCountry");
            System.out.println("2. REGISTER_READER|fullName|email");
            System.out.println("3. BORROW|isbn|readerEmail|borrowDate|returnDueDate");
            System.out.println("4. RETURN|isbn|readerEmail|returnDate");
            System.out.println("5. LIST_OVERDUE");
            System.out.println("6. GET_BOOK|isbn");
            System.out.println("7. GET_READER|email");
            System.out.println("8. LIST_BOOKS");
            System.out.println("9. LIST_READERS");
            System.out.println("Type 'exit' to quit");
            
            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.print("> ");
                System.out.flush(); // Ensure prompt is displayed
                String input = scanner.nextLine();
                
                // Filter out lines that look like server responses to prevent feedback loop
                if (input.trim().startsWith("Server:")) {
                    continue;
                }
                
                if (input.equalsIgnoreCase("exit")) {
                    break;
                }
                
                if (input.trim().isEmpty()) {
                    continue;
                }
                
                try {
                    String response = processCommand(input);
                    // Use System.err to avoid feedback into stdin in Docker environments
                    System.err.println("Server: " + response);
                } catch (org.omg.CORBA.TRANSIENT e) {
                    System.err.println("Server: ERROR|CORBA Exception: TRANSIENT - Connection failed. Server may be unreachable or not running.");
                    System.err.println("Details: " + e.getMessage());
                } catch (org.omg.CORBA.COMM_FAILURE e) {
                    System.err.println("Server: ERROR|CORBA Exception: COMM_FAILURE - Communication failure with server.");
                    System.err.println("Details: " + e.getMessage());
                } catch (Exception e) {
                    String errorMsg = e.getMessage();
                    if (errorMsg != null && errorMsg.contains("TRANSIENT")) {
                        System.err.println("Server: ERROR|CORBA Exception: TRANSIENT - " + errorMsg);
                    } else {
                        System.err.println("Server: ERROR|" + e.getClass().getSimpleName() + ": " + errorMsg);
                    }
                    e.printStackTrace();
                }
            }
            
            scanner.close();
            orb.shutdown(false);
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static String readIOR(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            return reader.readLine();
        } catch (IOException e) {
            return null;
        }
    }
    
    private static String waitForIOR(String filename, int maxWaitSeconds) {
        java.io.File file = new java.io.File(filename);
        int waited = 0;
        while (!file.exists() && waited < maxWaitSeconds) {
            try {
                Thread.sleep(1000); // Wait 1 second
                waited++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        if (!file.exists()) {
            return null;
        }
        return readIOR(filename);
    }
    
    private static String processCommand(String command) throws Library.LibraryException {
        String[] parts = command.split("\\|");
        if (parts.length == 0) {
            return "ERROR|Invalid command format";
        }
        
        String cmd = parts[0];
        
        try {
            switch (cmd) {
                case "ADD_BOOK":
                    if (parts.length != 7) {
                        return "ERROR|Invalid ADD_BOOK format. Expected: ADD_BOOK|title|year|isbn|genre|authorName|authorCountry";
                    }
                    Library.Book book = new Library.Book();
                    book.title = parts[1];
                    book.year = Integer.parseInt(parts[2]);
                    book.isbn = parts[3];
                    book.bookGenre = parseGenre(parts[4].toUpperCase());
                    book.bookAuthor = new Library.Author();
                    book.bookAuthor.fullName = parts[5];
                    book.bookAuthor.country = parts[6];
                    libraryService.addBook(book);
                    return "OK|Book added: " + book.isbn;
                    
                case "REGISTER_READER":
                    if (parts.length != 3) {
                        return "ERROR|Invalid REGISTER_READER format";
                    }
                    Library.Reader reader = new Library.Reader();
                    reader.fullName = parts[1];
                    reader.email = parts[2];
                    libraryService.registerReader(reader);
                    return "OK|Reader registered: " + reader.email;
                    
                case "BORROW":
                    if (parts.length != 5) {
                        return "ERROR|Invalid BORROW format";
                    }
                    libraryService.borrowBook(parts[1], parts[2], parts[3], parts[4]);
                    return "OK|Book borrowed: " + parts[1];
                    
                case "RETURN":
                    if (parts.length != 4) {
                        return "ERROR|Invalid RETURN format";
                    }
                    libraryService.returnBook(parts[1], parts[2], parts[3]);
                    return "OK|Book returned: " + parts[1];
                    
                case "LIST_OVERDUE":
                    Library.BorrowRecord[] overdue = libraryService.getOverdueRecords();
                    if (overdue.length == 0) {
                        return "OK|No overdue records";
                    }
                    StringBuilder result = new StringBuilder("OK|");
                    for (Library.BorrowRecord record : overdue) {
                        result.append(record.isbn).append("|")
                              .append(record.readerName).append("|")
                              .append(record.borrowDate).append("|")
                              .append(record.returnDueDate).append(";");
                    }
                    return result.toString();
                    
                case "GET_BOOK":
                    if (parts.length != 2) {
                        return "ERROR|Invalid GET_BOOK format";
                    }
                    Library.Book b = libraryService.getBook(parts[1]);
                    return "OK|" + b.title + "|" + b.year + "|" + b.isbn + "|" + 
                           b.bookGenre.toString() + "|" + b.bookAuthor.fullName + "|" + b.bookAuthor.country;
                    
                case "GET_READER":
                    if (parts.length != 2) {
                        return "ERROR|Invalid GET_READER format";
                    }
                    Library.Reader r = libraryService.getReader(parts[1]);
                    return "OK|" + r.fullName + "|" + r.email;
                    
                case "LIST_BOOKS":
                    Library.Book[] books = libraryService.getAllBooks();
                    if (books.length == 0) {
                        return "OK|No books";
                    }
                    StringBuilder booksResult = new StringBuilder("OK|");
                    for (Library.Book bk : books) {
                        booksResult.append(bk.title).append("|")
                                   .append(bk.year).append("|")
                                   .append(bk.isbn).append("|")
                                   .append(bk.bookGenre.toString()).append("|")
                                   .append(bk.bookAuthor.fullName).append("|")
                                   .append(bk.bookAuthor.country).append(";");
                    }
                    return booksResult.toString();
                    
                case "LIST_READERS":
                    Library.Reader[] readers = libraryService.getAllReaders();
                    if (readers.length == 0) {
                        return "OK|No readers";
                    }
                    StringBuilder readersResult = new StringBuilder("OK|");
                    for (Library.Reader rd : readers) {
                        readersResult.append(rd.fullName).append("|")
                                     .append(rd.email).append(";");
                    }
                    return readersResult.toString();
                    
                default:
                    return "ERROR|Unknown command: " + cmd;
        }
        } catch (Library.LibraryException e) {
            return "ERROR|" + e.message;
}
    }
    
    private static Library.Genre parseGenre(String genreStr) {
        if ("FICTION".equals(genreStr)) {
            return Library.Genre.FICTION;
        } else if ("SCIENCE".equals(genreStr)) {
            return Library.Genre.SCIENCE;
        } else if ("HISTORY".equals(genreStr)) {
            return Library.Genre.HISTORY;
        } else if ("BIOGRAPHY".equals(genreStr)) {
            return Library.Genre.BIOGRAPHY;
        } else if ("FANTASY".equals(genreStr)) {
            return Library.Genre.FANTASY;
        } else if ("MYSTERY".equals(genreStr)) {
            return Library.Genre.MYSTERY;
        } else if ("ROMANCE".equals(genreStr)) {
            return Library.Genre.ROMANCE;
        } else {
            return Library.Genre.OTHER;
        }
    }
}
