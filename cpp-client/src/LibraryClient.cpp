#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>
#include <algorithm>
#include <cctype>
#include <cstdlib>
#include <omniORB4/CORBA.h>
#include <omniORB4/omniORB.h>
#include "Library.hh"

std::string readIOR(const std::string& filename) {
    std::ifstream file(filename);
    if (!file.is_open()) {
        return "";
    }
    std::string ior;
    std::getline(file, ior);
    file.close();
    return ior;
}

std::string processCommand(const std::string& command, Library::LibraryService_ptr service) {
    std::istringstream iss(command);
    std::string cmd;
    std::getline(iss, cmd, '|');
    
    std::vector<std::string> parts;
    std::string part;
    while (std::getline(iss, part, '|')) {
        parts.push_back(part);
    }
    
    try {
        if (cmd == "ADD_BOOK") {
            if (parts.size() != 6) {
                return "ERROR|Invalid ADD_BOOK format";
            }
            Library::Book book;
            book.title = CORBA::string_dup(parts[0].c_str());
            book.year = std::stoi(parts[1]);
            book.isbn = CORBA::string_dup(parts[2].c_str());
            // Преобразование строки в enum Genre
            std::string genreStr = parts[3];
            std::transform(genreStr.begin(), genreStr.end(), genreStr.begin(), ::toupper);
            if (genreStr == "FICTION") book.bookGenre = Library::FICTION;
            else if (genreStr == "SCIENCE") book.bookGenre = Library::SCIENCE;
            else if (genreStr == "HISTORY") book.bookGenre = Library::HISTORY;
            else if (genreStr == "BIOGRAPHY") book.bookGenre = Library::BIOGRAPHY;
            else if (genreStr == "FANTASY") book.bookGenre = Library::FANTASY;
            else if (genreStr == "MYSTERY") book.bookGenre = Library::MYSTERY;
            else if (genreStr == "ROMANCE") book.bookGenre = Library::ROMANCE;
            else book.bookGenre = Library::OTHER;
            book.bookAuthor.fullName = CORBA::string_dup(parts[4].c_str());
            book.bookAuthor.country = CORBA::string_dup(parts[5].c_str());
            service->addBook(book);
            return "OK|Book added: " + parts[2];
            
        } else if (cmd == "REGISTER_READER") {
            if (parts.size() != 2) {
                return "ERROR|Invalid REGISTER_READER format";
            }
            Library::Reader reader;
            reader.fullName = CORBA::string_dup(parts[0].c_str());
            reader.email = CORBA::string_dup(parts[1].c_str());
            service->registerReader(reader);
            return "OK|Reader registered: " + parts[1];
            
        } else if (cmd == "BORROW") {
            if (parts.size() != 4) {
                return "ERROR|Invalid BORROW format";
            }
            service->borrowBook(parts[0].c_str(), parts[1].c_str(), 
                              parts[2].c_str(), parts[3].c_str());
            return "OK|Book borrowed: " + parts[0];
            
        } else if (cmd == "RETURN") {
            if (parts.size() != 3) {
                return "ERROR|Invalid RETURN format";
            }
            service->returnBook(parts[0].c_str(), parts[1].c_str(), parts[2].c_str());
            return "OK|Book returned: " + parts[0];
            
        } else if (cmd == "LIST_OVERDUE") {
            Library::BorrowRecordList_var records = service->getOverdueRecords();
            if (records->length() == 0) {
                return "OK|No overdue records";
            }
            std::ostringstream result;
            result << "OK|";
            for (CORBA::ULong i = 0; i < records->length(); ++i) {
                result << records[i].isbn << "|" << records[i].readerName << "|"
                       << records[i].borrowDate << "|" << records[i].returnDueDate << ";";
            }
            return result.str();
            
        } else if (cmd == "GET_BOOK") {
            if (parts.size() != 1) {
                return "ERROR|Invalid GET_BOOK format";
        }
            Library::Book_var book = service->getBook(parts[0].c_str());
            std::ostringstream result;
            std::string genreStr;
            switch (book->bookGenre) {
                case Library::FICTION: genreStr = "FICTION"; break;
                case Library::SCIENCE: genreStr = "SCIENCE"; break;
                case Library::HISTORY: genreStr = "HISTORY"; break;
                case Library::BIOGRAPHY: genreStr = "BIOGRAPHY"; break;
                case Library::FANTASY: genreStr = "FANTASY"; break;
                case Library::MYSTERY: genreStr = "MYSTERY"; break;
                case Library::ROMANCE: genreStr = "ROMANCE"; break;
                default: genreStr = "OTHER"; break;
            }
            result << "OK|" << book->title << "|" << book->year << "|" << book->isbn << "|"
                   << genreStr << "|" << book->bookAuthor.fullName 
                   << "|" << book->bookAuthor.country;
            return result.str();
            
        } else if (cmd == "GET_READER") {
            if (parts.size() != 1) {
                return "ERROR|Invalid GET_READER format";
        }
            Library::Reader_var reader = service->getReader(parts[0].c_str());
            std::ostringstream result;
            result << "OK|" << reader->fullName << "|" << reader->email;
            return result.str();
            
        } else if (cmd == "LIST_BOOKS") {
            Library::BookList_var books = service->getAllBooks();
            if (books->length() == 0) {
                return "OK|No books";
            }
            std::ostringstream result;
            result << "OK|";
            for (CORBA::ULong i = 0; i < books->length(); ++i) {
                std::string genreStr;
                switch (books[i].bookGenre) {
                    case Library::FICTION: genreStr = "FICTION"; break;
                    case Library::SCIENCE: genreStr = "SCIENCE"; break;
                    case Library::HISTORY: genreStr = "HISTORY"; break;
                    case Library::BIOGRAPHY: genreStr = "BIOGRAPHY"; break;
                    case Library::FANTASY: genreStr = "FANTASY"; break;
                    case Library::MYSTERY: genreStr = "MYSTERY"; break;
                    case Library::ROMANCE: genreStr = "ROMANCE"; break;
                    default: genreStr = "OTHER"; break;
        }
                result << books[i].title << "|" << books[i].year << "|" << books[i].isbn << "|"
                       << genreStr << "|" << books[i].bookAuthor.fullName
                       << "|" << books[i].bookAuthor.country << ";";
            }
            return result.str();
            
        } else if (cmd == "LIST_READERS") {
            Library::ReaderList_var readers = service->getAllReaders();
            if (readers->length() == 0) {
                return "OK|No readers";
        }
            std::ostringstream result;
            result << "OK|";
            for (CORBA::ULong i = 0; i < readers->length(); ++i) {
                result << readers[i].fullName << "|" << readers[i].email << ";";
            }
            return result.str();
            
        } else {
            return "ERROR|Unknown command: " + cmd;
        }
    } catch (const Library::LibraryException& e) {
        return "ERROR|" + std::string(e.message);
    } catch (const CORBA::Exception& e) {
        return "ERROR|CORBA Exception: " + std::string(e._name());
    }
}

int main(int argc, char** argv) {
    try {
        // Инициализация ORB
        CORBA::ORB_var orb = CORBA::ORB_init(argc, argv);
        
        // Определение пути к IOR файлу из переменной окружения или по умолчанию
        const char* iorFileEnv = std::getenv("IOR_FILE");
        std::string iorFilePath;
        if (iorFileEnv != nullptr && strlen(iorFileEnv) > 0) {
            iorFilePath = iorFileEnv;
        } else {
            // По умолчанию используем C++ сервер, но также проверяем Java сервер
            iorFilePath = "/app/ior/LibraryService.ior";
        }
        
        // Чтение IOR из файла
        std::string ior = readIOR(iorFilePath);
        if (ior.empty()) {
            // Если не найден в основном месте, пробуем Java сервер
            if (iorFilePath == "/app/ior/LibraryService.ior") {
                ior = readIOR("/app/ior-java/LibraryService.ior");
                if (!ior.empty()) {
                    std::cout << "Connected to Java server" << std::endl;
                }
            }
        }
        
        if (ior.empty()) {
            std::cerr << "Error: Could not read IOR from " << iorFilePath << std::endl;
            std::cerr << "Make sure the server is running and IOR file exists" << std::endl;
            return 1;
    }
        
        // Получение ссылки на объект
        CORBA::Object_var obj = orb->string_to_object(ior.c_str());
        Library::LibraryService_var service = Library::LibraryService::_narrow(obj);
    
        if (CORBA::is_nil(service)) {
            std::cerr << "Error: Could not narrow object reference" << std::endl;
        return 1;
    }
    
        std::cout << "Connected to Library Server via CORBA" << std::endl;
    std::cout << "Library Client - Enter commands:" << std::endl;
    std::cout << "1. ADD_BOOK|title|year|isbn|genre|authorName|authorCountry" << std::endl;
    std::cout << "2. REGISTER_READER|fullName|email" << std::endl;
    std::cout << "3. BORROW|isbn|readerEmail|borrowDate|returnDueDate" << std::endl;
    std::cout << "4. RETURN|isbn|readerEmail|returnDate" << std::endl;
    std::cout << "5. LIST_OVERDUE" << std::endl;
    std::cout << "6. GET_BOOK|isbn" << std::endl;
    std::cout << "7. GET_READER|email" << std::endl;
        std::cout << "8. LIST_BOOKS" << std::endl;
        std::cout << "9. LIST_READERS" << std::endl;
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
        
            std::string response = processCommand(input, service);
        std::cout << "Server: " << response << std::endl;
    }
    
        orb->destroy();
        
    } catch (const CORBA::Exception& e) {
        std::cerr << "CORBA Exception: " << e._name() << std::endl;
        return 1;
    } catch (const std::exception& e) {
        std::cerr << "Exception: " << e.what() << std::endl;
        return 1;
    }
    
    return 0;
}
