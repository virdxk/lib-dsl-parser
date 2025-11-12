#include <iostream>
#include <string>
#include <sstream>
#include <cstring>
#include <algorithm>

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

const char* SERVER_HOST = "localhost";
const int SERVER_PORT = 8888;
const int BUFFER_SIZE = 4096;

class LibraryClient {
private:
    SOCKET socket;
    
public:
    LibraryClient() : socket(INVALID_SOCKET) {}
    
    bool connect() {
#ifdef _WIN32
        WSADATA wsaData;
        if (WSAStartup(MAKEWORD(2, 2), &wsaData) != 0) {
            std::cerr << "WSAStartup failed" << std::endl;
            return false;
        }
#endif
        
        socket = ::socket(AF_INET, SOCK_STREAM, 0);
        if (socket == INVALID_SOCKET) {
            std::cerr << "Socket creation failed: " << SOCKET_ERROR_CODE << std::endl;
            return false;
        }
        
        sockaddr_in serverAddr;
        serverAddr.sin_family = AF_INET;
        serverAddr.sin_port = htons(SERVER_PORT);
        
        if (inet_pton(AF_INET, "127.0.0.1", &serverAddr.sin_addr) <= 0) {
            std::cerr << "Invalid address" << std::endl;
            CLOSE_SOCKET(socket);
            return false;
        }
        
        if (::connect(socket, (sockaddr*)&serverAddr, sizeof(serverAddr)) == SOCKET_ERROR) {
            std::cerr << "Connection failed: " << SOCKET_ERROR_CODE << std::endl;
            CLOSE_SOCKET(socket);
            return false;
        }
        
        std::cout << "Connected to server" << std::endl;
        return true;
    }
    
    void disconnect() {
        if (socket != INVALID_SOCKET) {
            CLOSE_SOCKET(socket);
            socket = INVALID_SOCKET;
        }
#ifdef _WIN32
        WSACleanup();
#endif
    }
    
    std::string sendRequest(const std::string& request) {
        std::string requestWithNewline = request + "\n";
        if (send(socket, requestWithNewline.c_str(), requestWithNewline.length(), 0) == SOCKET_ERROR) {
            return "ERROR|Send failed: " + std::to_string(SOCKET_ERROR_CODE);
        }
        
        char buffer[BUFFER_SIZE];
        int bytesReceived = recv(socket, buffer, BUFFER_SIZE - 1, 0);
        if (bytesReceived == SOCKET_ERROR || bytesReceived == 0) {
            return "ERROR|Receive failed";
        }
        
        buffer[bytesReceived] = '\0';
        std::string response(buffer);
        
        // Remove newline characters
        response.erase(std::remove(response.begin(), response.end(), '\n'), response.end());
        response.erase(std::remove(response.begin(), response.end(), '\r'), response.end());
        
        return response;
    }
};

int main() {
    LibraryClient client;
    
    if (!client.connect()) {
        std::cerr << "Failed to connect to server" << std::endl;
        return 1;
    }
    
    std::cout << "Library Client - Enter commands:" << std::endl;
    std::cout << "1. ADD_BOOK|title|year|isbn|genre|authorName|authorCountry" << std::endl;
    std::cout << "2. REGISTER_READER|fullName|email" << std::endl;
    std::cout << "3. BORROW|isbn|readerEmail|borrowDate|returnDueDate" << std::endl;
    std::cout << "4. RETURN|isbn|readerEmail|returnDate" << std::endl;
    std::cout << "5. LIST_OVERDUE" << std::endl;
    std::cout << "6. GET_BOOK|isbn" << std::endl;
    std::cout << "7. GET_READER|email" << std::endl;
    std::cout << "Type 'exit' to quit" << std::endl;
    
    std::string input;
    while (true) {
        std::cout << "> ";
        std::getline(std::cin, input);
        
        if (input == "exit" || input == "quit") {
            break;
        }
        
        if (input.empty()) {
            continue;
        }
        
        std::string response = client.sendRequest(input);
        std::cout << "Server: " << response << std::endl;
    }
    
    client.disconnect();
    return 0;
}

