FROM gcc:11 AS build

WORKDIR /app

# Install build dependencies
RUN apt-get update && apt-get install -y \
    cmake \
    pkg-config \
    libomniorb4-dev \
    omniidl \
    && rm -rf /var/lib/apt/lists/*

# Copy source files and build configuration
# Maintain directory structure so CMakeLists.txt can find ../idl
COPY cpp-server ./cpp-server
COPY idl ./idl

# Build using CMake
WORKDIR /app/cpp-server
RUN rm -rf build && \
    mkdir -p build && \
    cd build && \
    cmake .. && \
    make

FROM debian:bookworm-slim

WORKDIR /app

RUN apt-get update && apt-get install -y \
    libstdc++6 \
    libomniorb4-2 \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/cpp-server/build/library_server .

EXPOSE 8888

CMD ["./library_server"]

