FROM maven:3.9 AS build
WORKDIR /authentication

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests


FROM eclipse-temurin:23-jdk
WORKDIR /authentication

COPY --from=build /authentication/target/*.jar authentication.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "authentication.jar"]
