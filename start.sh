if [ $# -eq 0 ]; then
    echo "USAGE: ./start.sh [java-client|java-server|cpp-client|cpp-server]"
    exit 1
fi

COMPONENT=$1

case $COMPONENT in
    java-client)
        echo "starting java client..."
        cd java-client
        
        # Проверка наличия JDK 8
        JDK8_PATH=$(/usr/libexec/java_home -v 1.8 2>/dev/null || echo "")
        if [ -z "$JDK8_PATH" ]; then
            echo "ERROR: JDK 8 not found. CORBA requires JDK 8-10."
            echo ""
            echo "Quick fix options:"
            echo "1. Install JDK 8: cd .. && ./install-jdk8.sh"
            echo "2. Switch to JDK 8: cd .. && source switch-to-jdk8.sh"
            echo "3. See detailed instructions: cat ../CORBA_SETUP.md"
            echo ""
            exit 1
        fi
        
        # Установка JAVA_HOME для JDK 8
        export JAVA_HOME=$JDK8_PATH
        export PATH=$JAVA_HOME/bin:$PATH
        
        echo "Checking for idlj..."
        if ! command -v idlj &> /dev/null; then
            echo "ERROR: idlj not found. CORBA requires JDK 8-10."
            echo "JAVA_HOME: $JAVA_HOME"
            echo "Please check JDK 8 installation."
            exit 1
        fi
        
        echo "Using JDK 8: $JAVA_HOME"
        echo "Java version:"
        java -version 2>&1 | head -1
        
        echo "Compiling client..."
        mvn clean compile 2>&1 | grep -v "WARNING" | grep -v "sun.misc.Unsafe" || {
            echo "ERROR: Compilation failed. Check error messages above."
            exit 1
        }
        if [ -f "../java-server/LibraryService.ior" ]; then
            cp ../java-server/LibraryService.ior . 2>/dev/null || true
        fi
        echo "Starting client..."
        mvn exec:java -Dexec.mainClass="com.library.LibraryClient"
        ;;
    java-server)
        echo "starting java server..."
        cd java-server
        
        # Проверка наличия JDK 8
        JDK8_PATH=$(/usr/libexec/java_home -v 1.8 2>/dev/null || echo "")
        if [ -z "$JDK8_PATH" ]; then
            echo "ERROR: JDK 8 not found. CORBA requires JDK 8-10."
            echo ""
            echo "Quick fix options:"
            echo "1. Install JDK 8: cd .. && ./install-jdk8.sh"
            echo "2. Switch to JDK 8: cd .. && source switch-to-jdk8.sh"
            echo "3. See detailed instructions: cat ../CORBA_SETUP.md"
            echo ""
            exit 1
        fi
        
        # Установка JAVA_HOME для JDK 8
        export JAVA_HOME=$JDK8_PATH
        export PATH=$JAVA_HOME/bin:$PATH
        
        echo "Checking for idlj..."
        if ! command -v idlj &> /dev/null; then
            echo "ERROR: idlj not found. CORBA requires JDK 8-10."
            echo "JAVA_HOME: $JAVA_HOME"
            echo "Please check JDK 8 installation."
            exit 1
        fi
        
        echo "Using JDK 8: $JAVA_HOME"
        echo "Java version:"
        java -version 2>&1 | head -1
        
        echo "Compiling server..."
        mvn clean compile 2>&1 | grep -v "WARNING" | grep -v "sun.misc.Unsafe" || {
            echo "ERROR: Compilation failed. Check error messages above."
            exit 1
        }
        echo "Starting server..."
        mvn exec:java -Dexec.mainClass="com.library.LibraryServer"
        ;;
    cpp-client)
        echo "starting c++ client..."
        cd cpp-client
        if [ ! -d "build" ]; then
            mkdir -p build
        fi
        cd build
        if [ ! -f "Makefile" ]; then
            echo "Configuring CMake..."
            cmake .. > /dev/null 2>&1 || {
                echo "ERROR: CMake configuration failed. Make sure omniORB4 is installed."
                exit 1
            }
        fi
        echo "Building client..."
        make > /dev/null 2>&1 || {
            echo "ERROR: Build failed."
            exit 1
        }
        cd ..
        if [ -f "../cpp-server/LibraryService.ior" ]; then
            cp ../cpp-server/LibraryService.ior . 2>/dev/null || true
        fi
        echo "Starting client..."
        ./build/library_client
        ;;
    cpp-server)
        echo "starting c++ server..."
        cd cpp-server
        if [ ! -d "build" ]; then
            mkdir -p build
        fi
        cd build
        if [ ! -f "Makefile" ]; then
            echo "Configuring CMake..."
            cmake .. > /dev/null 2>&1 || {
                echo "ERROR: CMake configuration failed. Make sure omniORB4 is installed."
                exit 1
            }
        fi
        echo "Building server..."
        make > /dev/null 2>&1 || {
            echo "ERROR: Build failed."
            exit 1
        }
        cd ..
        echo "Starting server..."
        ./build/library_server
        ;;
    *)
        echo "UNKNOWN COMPONENT: $COMPONENT"
        echo "USAGE: ./start.sh [java-client|java-server|cpp-client|cpp-server]"
        exit 1
        ;;
esac

