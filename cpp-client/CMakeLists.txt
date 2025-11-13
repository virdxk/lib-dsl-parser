cmake_minimum_required(VERSION 3.10)
project(LibraryClient)

set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Поиск omniORB
find_package(PkgConfig REQUIRED)
pkg_check_modules(OMNIORB REQUIRED omniORB4)

# Директории
set(IDL_DIR ${CMAKE_SOURCE_DIR}/../idl)
set(GENERATED_DIR ${CMAKE_BINARY_DIR}/generated)

# Создание директории для сгенерированных файлов
file(MAKE_DIRECTORY ${GENERATED_DIR})

# Компиляция IDL файла
set(IDL_FILE ${IDL_DIR}/Library.idl)
set(IDL_OUTPUT ${GENERATED_DIR}/Library)

add_custom_command(
    OUTPUT
        ${GENERATED_DIR}/Library.hh
        ${GENERATED_DIR}/LibrarySK.cc
        ${GENERATED_DIR}/LibraryDynSK.cc
    COMMAND ${OMNIORB_IDL_COMPILER} -bcxx -Wba -Wbd=DynSK -Wbh=SK.hh -Wbs=SK.cc -Wbd=DynSK.hh -Wbd=DynSK.cc -Wba -Wbtp -I${OMNIORB_INCLUDE_DIRS} -C${GENERATED_DIR} ${IDL_FILE}
    DEPENDS ${IDL_FILE}
    COMMENT "Compiling IDL file ${IDL_FILE}"
)

# Исходные файлы
set(SOURCES
    src/LibraryClient.cpp
    ${GENERATED_DIR}/LibrarySK.cc
    ${GENERATED_DIR}/LibraryDynSK.cc
)

# Исполняемый файл
add_executable(library_client ${SOURCES})

# Включение директорий
target_include_directories(library_client PRIVATE
    ${GENERATED_DIR}
    ${OMNIORB_INCLUDE_DIRS}
)

# Связывание библиотек
target_link_libraries(library_client
    ${OMNIORB_LIBRARIES}
)

# Флаги компиляции
target_compile_options(library_client PRIVATE ${OMNIORB_CFLAGS_OTHER})

