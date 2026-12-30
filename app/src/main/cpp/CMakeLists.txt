cmake_minimum_required(VERSION 3.22.1)
project(tinyasr_jni C)

set(TINYASR_LIB "${CMAKE_CURRENT_SOURCE_DIR}/prebuilt/${ANDROID_ABI}/libtinyasr.a")
if(EXISTS "${TINYASR_LIB}")
    add_library(tinyasr STATIC IMPORTED)
    set_target_properties(tinyasr PROPERTIES IMPORTED_LOCATION "${TINYASR_LIB}")

    add_library(tinyasr_jni SHARED tinyasr_jni.c)
    target_include_directories(tinyasr_jni PRIVATE "${CMAKE_CURRENT_SOURCE_DIR}/include")
    target_link_libraries(tinyasr_jni tinyasr log m dl)
    target_link_options(tinyasr_jni PRIVATE "-Wl,-z,max-page-size=16384")
endif()
