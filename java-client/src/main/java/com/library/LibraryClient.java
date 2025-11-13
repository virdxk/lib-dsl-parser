package com.library;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class LibraryClient {
    private static final String SERVER_HOST = System.getenv().getOrDefault("SERVER_HOST", "localhost");
    private static final int SERVER_PORT = 8888;
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    
    public void connect() throws IOException {
        socket = new Socket(SERVER_HOST, SERVER_PORT);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
        System.out.println("Connected to server");
    }
    
    public void disconnect() throws IOException {
        if (socket != null) {
            socket.close();
        }
    }
    
    public String sendRequest(String request) throws IOException {
        out.println(request);
        return in.readLine();
    }
    
    public static void main(String[] args) {
        LibraryClient client = new LibraryClient();
        Scanner scanner = new Scanner(System.in);
        
        try {
            client.connect();
            
            System.out.println("Library Client - Enter commands:");
            System.out.println("1. ADD_BOOK|title|year|isbn|genre|authorName|authorCountry");
            System.out.println("2. REGISTER_READER|fullName|email");
            System.out.println("3. BORROW|isbn|readerEmail|borrowDate|returnDueDate");
            System.out.println("4. RETURN|isbn|readerEmail|returnDate");
            System.out.println("5. LIST_OVERDUE");
            System.out.println("6. GET_BOOK|isbn");
            System.out.println("7. GET_READER|email");
            System.out.println("Type 'exit' to quit");
            
            while (true) {
                System.out.print("> ");
                String input = scanner.nextLine();
                
                if (input.equalsIgnoreCase("exit")) {
                    break;
                }
                
                if (input.trim().isEmpty()) {
                    continue;
                }
                
                String response = client.sendRequest(input);
                System.out.println("Server: " + response);
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                client.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
            }
            scanner.close();
        }
    }
}

