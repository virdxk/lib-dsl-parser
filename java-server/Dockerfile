FROM maven:3.9-eclipse-temurin-8 AS build

WORKDIR /app

# Copy source files and IDL directory
COPY java-server/pom.xml .
COPY java-server/src ./src
COPY idl ./idl

# Override idl.dir property to point to /app/idl instead of ../idl
RUN mvn clean package -DskipTests -Didl.dir=/app/idl

FROM eclipse-temurin:8-jre

WORKDIR /app

COPY --from=build /app/target/library-server-1.0.jar app.jar

# Copy start script
COPY start.sh /app/start.sh
RUN chmod +x /app/start.sh

EXPOSE 8888

CMD ["/app/start.sh"]

