package com.library;

import Library.*;
import org.omg.CORBA.ORB;
import org.omg.CORBA.ORBPackage.InvalidName;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;
import java.util.Scanner;

public class LibraryClient {
    private static LibraryService libraryService;
    private static ORB orb;

    public static void main(String[] args) {
        try {
            // Инициализация ORB
            Properties props = new Properties();
            props.put("org.omg.CORBA.ORBInitialPort", "1050");
            props.put("org.omg.CORBA.ORBInitialHost", "localhost");
            
            orb = ORB.init(args, props);
            
            // Чтение IOR из файла
            String ior = readIOR("LibraryService.ior");
            if (ior == null) {
                System.err.println("Error: Could not read IOR from LibraryService.ior");
                System.err.println("Make sure the server is running and IOR file exists");
                return;
            }
            
            // Получение ссылки на объект
            org.omg.CORBA.Object obj = orb.string_to_object(ior);
            libraryService = LibraryServiceHelper.narrow(obj);
            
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
                String input = scanner.nextLine();
                
                if (input.equalsIgnoreCase("exit")) {
                    break;
                }
                
                if (input.trim().isEmpty()) {
                    continue;
                }
                
                try {
                    String response = processCommand(input);
                    System.out.println("Server: " + response);
                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());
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
    
    private static String processCommand(String command) throws LibraryException {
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
                    Book book = new Book();
                    book.title = parts[1];
                    book.year = Integer.parseInt(parts[2]);
                    book.isbn = parts[3];
                    book.genre = Genre.from_string(parts[4].toUpperCase());
                    book.author = new Author();
                    book.author.fullName = parts[5];
                    book.author.country = parts[6];
                    libraryService.addBook(book);
                    return "OK|Book added: " + book.isbn;
                    
                case "REGISTER_READER":
                    if (parts.length != 3) {
                        return "ERROR|Invalid REGISTER_READER format";
                    }
                    Reader reader = new Reader();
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
                    BorrowRecord[] overdue = libraryService.getOverdueRecords();
                    if (overdue.length == 0) {
                        return "OK|No overdue records";
                    }
                    StringBuilder result = new StringBuilder("OK|");
                    for (BorrowRecord record : overdue) {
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
                    Book b = libraryService.getBook(parts[1]);
                    return "OK|" + b.title + "|" + b.year + "|" + b.isbn + "|" + 
                           b.genre.toString() + "|" + b.author.fullName + "|" + b.author.country;
                    
                case "GET_READER":
                    if (parts.length != 2) {
                        return "ERROR|Invalid GET_READER format";
                    }
                    Reader r = libraryService.getReader(parts[1]);
                    return "OK|" + r.fullName + "|" + r.email;
                    
                case "LIST_BOOKS":
                    Book[] books = libraryService.getAllBooks();
                    if (books.length == 0) {
                        return "OK|No books";
                    }
                    StringBuilder booksResult = new StringBuilder("OK|");
                    for (Book bk : books) {
                        booksResult.append(bk.title).append("|")
                                   .append(bk.year).append("|")
                                   .append(bk.isbn).append("|")
                                   .append(bk.genre.toString()).append("|")
                                   .append(bk.author.fullName).append("|")
                                   .append(bk.author.country).append(";");
                    }
                    return booksResult.toString();
                    
                case "LIST_READERS":
                    Reader[] readers = libraryService.getAllReaders();
                    if (readers.length == 0) {
                        return "OK|No readers";
                    }
                    StringBuilder readersResult = new StringBuilder("OK|");
                    for (Reader rd : readers) {
                        readersResult.append(rd.fullName).append("|")
                                     .append(rd.email).append(";");
                    }
                    return readersResult.toString();
                    
                default:
                    return "ERROR|Unknown command: " + cmd;
            }
        } catch (LibraryException e) {
            return "ERROR|" + e.message;
        }
    }
}
