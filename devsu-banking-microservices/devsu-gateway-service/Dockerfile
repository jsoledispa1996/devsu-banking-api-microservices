FROM maven:3.8.7-eclipse-temurin-11 AS builder
WORKDIR /build
COPY . /build
RUN mvn clean package -DskipTests -pl devsu-gateway-service -am

FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=builder /build/devsu-gateway-service/target/devsu-gateway-service-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
