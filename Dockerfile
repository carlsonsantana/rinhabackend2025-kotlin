FROM eclipse-temurin:21-jre-alpine

COPY ./build/libs/rinhabackend2025-kotlin-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]
