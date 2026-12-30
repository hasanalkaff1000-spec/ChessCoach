cmake_minimum_required(VERSION 3.22.1)
project(stockfish_jni CXX)
add_library(stockfish_jni SHARED jni_bridge.cpp)
target_link_libraries(stockfish_jni log)
