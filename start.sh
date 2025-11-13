if [ $# -eq 0 ]; then
    echo "USAGE: ./start.sh [java-client|java-server|cpp-client|cpp-server]"
    exit 1
fi

COMPONENT=$1

case $COMPONENT in
    java-client)
        echo "starting java client..."
        cd java-client
        mvn exec:java -Dexec.mainClass="com.library.LibraryClient"
        ;;
    java-server)
        echo "starting java server..."
        cd java-server
        mvn exec:java -Dexec.mainClass="com.library.LibraryServer"
        ;;
    cpp-client)
        echo "starting c++ client..."
        cd cpp-client
        if [ ! -d "build" ]; then
            mkdir build
        fi
        cd build
        cmake ..
        cmake --build .
        ./library_client
        ;;
    cpp-server)
        echo "starting c++ server..."
        cd cpp-server
        if [ ! -d "build" ]; then
            mkdir build
        fi
        cd build
        cmake ..
        cmake --build .
        ./library_server
        ;;
    *)
        echo "UNKNOWN COMPONENT: $COMPONENT"
        echo "USAGE: ./start.sh [java-client|java-server|cpp-client|cpp-server]"
        exit 1
        ;;
esac

