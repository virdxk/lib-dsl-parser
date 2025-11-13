#include <iostream>
#include <string>
#include <sstream>
#include <cstring>
#include <cstdlib>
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
    #include <netdb.h>
    #include <unistd.h>
    #define SOCKET int
    #define INVALID_SOCKET -1
    #define SOCKET_ERROR -1
    #define SOCKET_ERROR_CODE errno
    #define CLOSE_SOCKET close
#endif

const int SERVER_PORT = 8888;
const int BUFFER_SIZE = 4096;

std::string getServerHost() {
    const char* envHost = std::getenv("SERVER_HOST");
    return envHost ? std::string(envHost) : "localhost";
}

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
        
        std::string host = getServerHost();
        
        addrinfo hints = {};
        hints.ai_family = AF_INET;
        hints.ai_socktype = SOCK_STREAM;
        
        addrinfo* result = nullptr;
        std::string portStr = std::to_string(SERVER_PORT);
        
        if (getaddrinfo(host.c_str(), portStr.c_str(), &hints, &result) != 0) {
            std::cerr << "Failed to resolve host: " << host << std::endl;
            return false;
        }
        
        socket = ::socket(result->ai_family, result->ai_socktype, result->ai_protocol);
        if (socket == INVALID_SOCKET) {
            std::cerr << "Socket creation failed: " << SOCKET_ERROR_CODE << std::endl;
            freeaddrinfo(result);
            return false;
        }
        
        if (::connect(socket, result->ai_addr, result->ai_addrlen) == SOCKET_ERROR) {
            std::cerr << "Connection failed: " << SOCKET_ERROR_CODE << std::endl;
            CLOSE_SOCKET(socket);
            freeaddrinfo(result);
            return false;
        }
        
        freeaddrinfo(result);
        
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

