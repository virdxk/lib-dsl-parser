#include <iostream>
#include <string>
#include <sstream>
#include <vector>
#include <thread>
#include <cstring>
#include <algorithm>
#include <cctype>
#include "LibraryService.h"
#include "Genre.h"

#ifdef _WIN32
    #include <winsock2.h>
    #include <ws2tcpip.h>
    #pragma comment(lib, "ws2_32.lib")
    #define SOCKET_ERROR_CODE WSAGetLastError()
    #define CLOSE_SOCKET closesocket
#else
    #include <sys/socket.h>
    #include <netinet/in.h>
    #include <arpa/inet.h>
    #include <unistd.h>
    #define SOCKET int
    #define INVALID_SOCKET -1
    #define SOCKET_ERROR -1
    #define SOCKET_ERROR_CODE errno
    #define CLOSE_SOCKET close
#endif

const int PORT = 8888;
const int BUFFER_SIZE = 4096;

LibraryService libraryService;

Genre parseGenre(const std::string& genreStr) {
    std::string upper = genreStr;
    std::transform(upper.begin(), upper.end(), upper.begin(), ::toupper);
    
    if (upper == "FICTION") return Genre::FICTION;
    if (upper == "SCIENCE") return Genre::SCIENCE;
    if (upper == "HISTORY") return Genre::HISTORY;
    if (upper == "BIOGRAPHY") return Genre::BIOGRAPHY;
    if (upper == "FANTASY") return Genre::FANTASY;
    if (upper == "MYSTERY") return Genre::MYSTERY;
    if (upper == "ROMANCE") return Genre::ROMANCE;
    return Genre::OTHER;
}

std::vector<std::string> split(const std::string& str, char delimiter) {
    std::vector<std::string> tokens;
    std::stringstream ss(str);
    std::string token;
    while (std::getline(ss, token, delimiter)) {
        tokens.push_back(token);
    }
    return tokens;
}

std::string processRequest(const std::string& request) {
    try {
        std::vector<std::string> parts = split(request, '|');
        if (parts.empty()) {
            return "ERROR|Invalid request format";
        }
        
        std::string command = parts[0];
        
        if (command == "ADD_BOOK") {
            if (parts.size() != 7) {
                return "ERROR|Invalid ADD_BOOK format. Expected: ADD_BOOK|title|year|isbn|genre|authorName|authorCountry";
            }
            std::string title = parts[1];
            int year = std::stoi(parts[2]);
            std::string isbn = parts[3];
            Genre genre = parseGenre(parts[4]);
            std::string authorName = parts[5];
            std::string authorCountry = parts[6];
            
            Author author(authorName, authorCountry);
            libraryService.addBook(title, year, isbn, genre, author);
            return "OK|Book added: " + isbn;
        }
        else if (command == "REGISTER_READER") {
            if (parts.size() != 3) {
                return "ERROR|Invalid REGISTER_READER format";
            }
            std::string fullName = parts[1];
            std::string email = parts[2];
            libraryService.registerReader(fullName, email);
            return "OK|Reader registered: " + email;
        }
        else if (command == "BORROW") {
            if (parts.size() != 5) {
                return "ERROR|Invalid BORROW format";
            }
            std::string isbn = parts[1];
            std::string readerEmail = parts[2];
            std::string borrowDate = parts[3];
            std::string returnDueDate = parts[4];
            libraryService.borrowBook(isbn, readerEmail, borrowDate, returnDueDate);
            return "OK|Book borrowed: " + isbn;
        }
        else if (command == "RETURN") {
            if (parts.size() != 4) {
                return "ERROR|Invalid RETURN format";
            }
            std::string isbn = parts[1];
            std::string readerEmail = parts[2];
            std::string returnDate = parts[3];
            libraryService.returnBook(isbn, readerEmail, returnDate);
            return "OK|Book returned: " + isbn;
        }
        else if (command == "LIST_OVERDUE") {
            std::vector<BorrowRecord> overdue = libraryService.getOverdueRecords();
            std::string result = "OK|";
            if (overdue.empty()) {
                result += "No overdue records";
            } else {
                for (const auto& record : overdue) {
                    result += record.toString() + ";";
                }
            }
            return result;
        }
        else if (command == "GET_BOOK") {
            if (parts.size() != 2) {
                return "ERROR|Invalid GET_BOOK format";
            }
            std::string isbn = parts[1];
            Book* book = libraryService.getBook(isbn);
            if (book == nullptr) {
                return "ERROR|Book not found: " + isbn;
            }
            return "OK|" + book->toString();
        }
        else if (command == "GET_READER") {
            if (parts.size() != 2) {
                return "ERROR|Invalid GET_READER format";
            }
            std::string email = parts[1];
            Reader* reader = libraryService.getReader(email);
            if (reader == nullptr) {
                return "ERROR|Reader not found: " + email;
            }
            return "OK|" + reader->toString();
        }
        else {
            return "ERROR|Unknown command: " + command;
        }
    } catch (const std::exception& e) {
        return "ERROR|" + std::string(e.what());
    }
}

void handleClient(SOCKET clientSocket) {
    char buffer[BUFFER_SIZE];
    int bytesReceived;
    
    while ((bytesReceived = recv(clientSocket, buffer, BUFFER_SIZE - 1, 0)) > 0) {
        buffer[bytesReceived] = '\0';
        std::string request(buffer);
        
        // Remove newline characters
        request.erase(std::remove(request.begin(), request.end(), '\n'), request.end());
        request.erase(std::remove(request.begin(), request.end(), '\r'), request.end());
        
        if (request.empty()) continue;
        
        std::cout << "Received: " << request << std::endl;
        std::string response = processRequest(request);
        response += "\n";
        
        send(clientSocket, response.c_str(), response.length(), 0);
    }
    
    CLOSE_SOCKET(clientSocket);
}

int main() {
#ifdef _WIN32
    WSADATA wsaData;
    if (WSAStartup(MAKEWORD(2, 2), &wsaData) != 0) {
        std::cerr << "WSAStartup failed" << std::endl;
        return 1;
    }
#endif
    
    SOCKET serverSocket = socket(AF_INET, SOCK_STREAM, 0);
    if (serverSocket == INVALID_SOCKET) {
        std::cerr << "Socket creation failed: " << SOCKET_ERROR_CODE << std::endl;
        return 1;
    }
    
    int opt = 1;
#ifdef _WIN32
    setsockopt(serverSocket, SOL_SOCKET, SO_REUSEADDR, (char*)&opt, sizeof(opt));
#else
    setsockopt(serverSocket, SOL_SOCKET, SO_REUSEADDR, &opt, sizeof(opt));
#endif
    
    sockaddr_in serverAddr;
    serverAddr.sin_family = AF_INET;
    serverAddr.sin_addr.s_addr = INADDR_ANY;
    serverAddr.sin_port = htons(PORT);
    
    if (bind(serverSocket, (sockaddr*)&serverAddr, sizeof(serverAddr)) == SOCKET_ERROR) {
        std::cerr << "Bind failed: " << SOCKET_ERROR_CODE << std::endl;
        CLOSE_SOCKET(serverSocket);
        return 1;
    }
    
    if (listen(serverSocket, 5) == SOCKET_ERROR) {
        std::cerr << "Listen failed: " << SOCKET_ERROR_CODE << std::endl;
        CLOSE_SOCKET(serverSocket);
        return 1;
    }
    
    std::cout << "Library Server started on port " << PORT << std::endl;
    
    while (true) {
        sockaddr_in clientAddr;
#ifdef _WIN32
        int clientAddrLen = sizeof(clientAddr);
#else
        socklen_t clientAddrLen = sizeof(clientAddr);
#endif
        SOCKET clientSocket = accept(serverSocket, (sockaddr*)&clientAddr, &clientAddrLen);
        
        if (clientSocket == INVALID_SOCKET) {
            std::cerr << "Accept failed: " << SOCKET_ERROR_CODE << std::endl;
            continue;
        }
        
        std::cout << "Client connected" << std::endl;
        std::thread clientThread(handleClient, clientSocket);
        clientThread.detach();
    }
    
    CLOSE_SOCKET(serverSocket);
#ifdef _WIN32
    WSACleanup();
#endif
    
    return 0;
}

