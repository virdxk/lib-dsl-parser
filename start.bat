@echo off
setlocal

if "%1"=="" (
    echo USAGE: start.bat [java-client^|java-server^|cpp-client^|cpp-server]
    exit /b 1
)

set COMPONENT=%1

if /i "%COMPONENT%"=="java-client" (
    echo starting java client...
    cd java-client
    mvn exec:java -Dexec.mainClass="com.library.LibraryClient"
    goto :end
)

if /i "%COMPONENT%"=="java-server" (
    echo starting java server...
    cd java-server
    mvn exec:java -Dexec.mainClass="com.library.LibraryServer"
    goto :end
)

if /i "%COMPONENT%"=="cpp-client" (
    echo starting c++ client...
    cd cpp-client
    make
    if exist "build\library_client.exe" (
        build\library_client.exe
    ) else (
        echo Error: library_client.exe not found
        exit /b 1
    )
    goto :end
)

if /i "%COMPONENT%"=="cpp-server" (
    echo starting c++ server...
    cd cpp-server
    make
    if exist "build\library_server.exe" (
        build\library_server.exe
    ) else (
        echo Error: library_server.exe not found
        exit /b 1
    )
    goto :end
)

echo UNKNOWN COMPONENT: %COMPONENT%
echo USAGE: start.bat [java-client^|java-server^|cpp-client^|cpp-server]
exit /b 1

:end
endlocal

