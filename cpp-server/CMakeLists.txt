cmake_minimum_required(VERSION 3.10)
project(LibraryServer)

set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

include_directories(include)

set(SOURCES
    src/Author.cpp
    src/Reader.cpp
    src/Book.cpp
    src/BorrowRecord.cpp
    src/LibraryService.cpp
    src/LibraryServer.cpp
)

add_executable(library_server ${SOURCES})

if(WIN32)
    target_link_libraries(library_server ws2_32)
endif()

