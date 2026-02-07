FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

COPY target/SmartGram-Profile-Service-1.0-SNAPSHOT.jar app.jar
EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
