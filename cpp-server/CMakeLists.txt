cmake_minimum_required(VERSION 3.10)
project(LibraryServer)

set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Поиск omniORB
find_package(PkgConfig REQUIRED)
pkg_check_modules(OMNIORB REQUIRED omniORB4)

# Поиск omniidl компилятора
find_program(OMNIIDL omniidl REQUIRED)

# Директории
set(IDL_DIR ${CMAKE_SOURCE_DIR}/../idl)
set(GENERATED_DIR ${CMAKE_BINARY_DIR}/generated)

# Создание директории для сгенерированных файлов
file(MAKE_DIRECTORY ${GENERATED_DIR})

# Компиляция IDL файла
set(IDL_FILE ${IDL_DIR}/Library.idl)

# Определяем выходные файлы
set(LIBRARY_HH ${GENERATED_DIR}/Library.hh)
set(LIBRARY_SK_CC ${GENERATED_DIR}/LibrarySK.cc)

add_custom_command(
    OUTPUT
        ${LIBRARY_HH}
        ${LIBRARY_SK_CC}
    COMMAND ${OMNIIDL} -bcxx -nc -C ${GENERATED_DIR} ${IDL_FILE}
    DEPENDS ${IDL_FILE}
    COMMENT "Compiling IDL file ${IDL_FILE}"
    WORKING_DIRECTORY ${CMAKE_CURRENT_SOURCE_DIR}
)

# Исходные файлы
set(SOURCES
    src/LibraryServer.cpp
    src/LibraryServiceImpl.cpp
    ${LIBRARY_SK_CC}
)

# Заголовочные файлы
set(HEADERS
    include/LibraryServiceImpl.h
)

# Исполняемый файл
add_executable(library_server ${SOURCES} ${HEADERS})

# Включение директорий
target_include_directories(library_server PRIVATE
    ${CMAKE_SOURCE_DIR}/include
    ${GENERATED_DIR}
    ${OMNIORB_INCLUDE_DIRS}
)

# Связывание библиотек
target_link_directories(library_server PRIVATE ${OMNIORB_LIBRARY_DIRS})
target_link_libraries(library_server
    ${OMNIORB_LIBRARIES}
)

# Флаги компиляции
target_compile_options(library_server PRIVATE ${OMNIORB_CFLAGS_OTHER})

