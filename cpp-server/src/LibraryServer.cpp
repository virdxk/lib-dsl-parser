#include <iostream>
#include <fstream>
#include <omniORB4/CORBA.h>
#include <omniORB4/omniORB.h>
#include <omniORB4/poa.h>
#include "Library.hh"
#include "LibraryServiceImpl.h"

int main(int argc, char** argv) {
    try {
        // Инициализация ORB
        CORBA::ORB_var orb = CORBA::ORB_init(argc, argv);
        
        // Получение root POA
        CORBA::Object_var obj = orb->resolve_initial_references("RootPOA");
        PortableServer::POA_var poa = PortableServer::POA::_narrow(obj);
        
        // Активация POA Manager
        PortableServer::POAManager_var pman = poa->the_POAManager();
        pman->activate();
        
        // Создание серванта
        LibraryServiceImpl* libraryService = new LibraryServiceImpl();
        
        // Активация объекта
        PortableServer::ObjectId_var oid = poa->activate_object(libraryService);
        
        // Получение ссылки на объект
        Library::LibraryService_var service = libraryService->_this();
        
        // Получение IOR строки
        CORBA::String_var ior = orb->object_to_string(service);
        
        std::cout << "Library Server started" << std::endl;
        std::cout << "IOR: " << ior << std::endl;
        
        // Сохранение IOR в файл
        std::ofstream iorFile("../../ior/LibraryService.ior");
        if (iorFile.is_open()) {
            iorFile << ior << std::endl;
            iorFile.close();
            std::cout << "IOR written to /app/ior/LibraryService.ior" << std::endl;
        } else {
            std::cerr << "Error: Could not write IOR file" << std::endl;
        }
        
        // Запуск ORB
        orb->run();
        
        // Очистка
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
