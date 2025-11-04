FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy the executable jar produced by Maven
COPY target/app.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
