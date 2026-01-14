FROM maven:3.9 AS build

WORKDIR /monitoring

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:23-jdk
WORKDIR /monitoring
COPY --from=build /monitoring/target/*.jar /monitoring/monitoring.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "monitoring.jar"]
