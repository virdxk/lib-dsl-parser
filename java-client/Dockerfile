FROM maven:3.9-eclipse-temurin-8 AS build

WORKDIR /app

# Copy source files and IDL directory
COPY java-client/pom.xml .
COPY java-client/src ./src
COPY idl ./idl

# Override idl.dir property to point to /app/idl instead of ../idl
RUN mvn clean package -DskipTests -Didl.dir=/app/idl

FROM eclipse-temurin:8-jre

WORKDIR /app

COPY --from=build /app/target/library-client-1.0.jar app.jar

# Copy start script
COPY start.sh /app/start.sh
RUN chmod +x /app/start.sh

CMD ["/app/start.sh"]

