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

CMD ["java", "-jar", "app.jar"]

