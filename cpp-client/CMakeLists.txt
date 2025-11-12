cmake_minimum_required(VERSION 3.10)
project(LibraryClient)

set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_executable(library_client src/LibraryClient.cpp)

if(WIN32)
    target_link_libraries(library_client ws2_32)
endif()

