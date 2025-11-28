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
            
            // Use container hostname for ORB endpoints (Docker resolves this to the container IP)
            String orbHost = System.getenv("ORB_HOST");
            if (orbHost == null || orbHost.isEmpty()) {
                orbHost = System.getenv("HOSTNAME");
                if (orbHost == null || orbHost.isEmpty()) {
                    orbHost = "localhost";
                }
            }
            props.put("org.omg.CORBA.ORBInitialHost", orbHost);
            
            // Configure ORB for Docker networking
            // Important: Set system properties BEFORE ORB initialization to configure endpoints
            // Java CORBA ORB will use these properties to determine listening interfaces
            System.setProperty("com.sun.CORBA.ORBServerPort", "1050");
            // Use the container hostname which Docker DNS resolves correctly
            System.setProperty("com.sun.CORBA.ORBServerHost", orbHost);
            
            ORB orb = ORB.init(args, props);
            
            // Получение root POA
            org.omg.CORBA.Object obj = orb.resolve_initial_references("RootPOA");
            POA rootpoa = POAHelper.narrow(obj);
            
            // Activate POA manager BEFORE creating object references
            // This ensures the ORB is ready to accept connections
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
            String iorFile = System.getenv("IOR_FILE");
            if (iorFile == null || iorFile.isEmpty()) {
                iorFile = "../ior/LibraryService.ior";
            }
            try {
                // Создать директорию, если она не существует
                java.io.File file = new java.io.File(iorFile);
                java.io.File parentDir = file.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    parentDir.mkdirs();
                }
                
                FileWriter writer = new FileWriter(iorFile);
                writer.write(ior);
                writer.close();
                System.out.println("IOR written to " + iorFile);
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
