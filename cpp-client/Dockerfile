FROM gcc:11 AS build

WORKDIR /app

COPY src ./src
COPY Makefile .

RUN make clean && make

FROM debian:bookworm-slim

WORKDIR /app

RUN apt-get update && apt-get install -y \
    libstdc++6 \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/build/library_client .

CMD ["./library_client"]

