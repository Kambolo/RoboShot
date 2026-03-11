FROM openjdk:21-jdk
LABEL authors="bonzo"

RUN groupadd -r spring && useradd -r -g spring spring

USER spring:spring

WORKDIR /app

COPY target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]