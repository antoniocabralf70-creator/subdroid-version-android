
cmake_minimum_required(VERSION 3.22.1)

project(SubDroidNative)

add_library(
    subdroid_native
    SHARED
    native-lib.cpp
)

find_library(
    android-lib
    android
)

target_link_libraries(
    subdroid_native
    ${android-lib}
)
