FROM maven:3.9.4-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline --batch-mode --no-transfer-progress
COPY src ./src
RUN mvn clean package -DskipTests -P prod --batch-mode --no-transfer-progress

FROM eclipse-temurin:17-jre-jammy
ARG JAR_FILE=target/bank_rest-1.0.0.jar
COPY --from=build /app/${JAR_FILE} app.jar
RUN useradd -m appuser
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
