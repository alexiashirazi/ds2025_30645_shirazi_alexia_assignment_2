FROM maven:3.9 AS build

WORKDIR /device

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:23-jdk
WORKDIR /device
COPY --from=build /device/target/*.jar /device/device.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "device.jar"]
