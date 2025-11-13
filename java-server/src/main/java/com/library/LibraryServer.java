package com.library;

import Library.*;
import org.omg.CORBA.ORB;
import org.omg.CORBA.ORBPackage.InvalidName;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;
import org.omg.PortableServer.POAManagerPackage.AdapterInactive;
import org.omg.PortableServer.POAPackage.ObjectNotActive;
import org.omg.PortableServer.POAPackage.ServantNotActive;
import org.omg.PortableServer.POAPackage.WrongPolicy;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

public class LibraryServer {
    public static void main(String[] args) {
        try {
            // Инициализация ORB
            Properties props = new Properties();
            props.put("org.omg.CORBA.ORBInitialPort", "1050");
            props.put("org.omg.CORBA.ORBInitialHost", "localhost");
            
            ORB orb = ORB.init(args, props);
            
            // Получение root POA
            org.omg.CORBA.Object obj = orb.resolve_initial_references("RootPOA");
            POA rootpoa = POAHelper.narrow(obj);
            rootpoa.the_POAManager().activate();
            
            // Создание серванта
            LibraryServiceImpl libraryService = new LibraryServiceImpl();
            libraryService.setORB(orb);
            
            // Получение ссылки на объект
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(libraryService);
            Library.LibraryService href = Library.LibraryServiceHelper.narrow(ref);
            
            // Получение IOR строки
            String ior = orb.object_to_string(href);
            System.out.println("Library Server started");
            System.out.println("IOR: " + ior);
            
            // Сохранение IOR в файл
            try {
                FileWriter file = new FileWriter("LibraryService.ior");
                file.write(ior);
                file.close();
                System.out.println("IOR written to LibraryService.ior");
            } catch (IOException e) {
                System.err.println("Error writing IOR file: " + e.getMessage());
            }
            
            // Запуск ORB
            orb.run();
            
        } catch (InvalidName | AdapterInactive | ServantNotActive | WrongPolicy e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
