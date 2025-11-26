FROM maven:3.9 AS build

WORKDIR /user

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:23-jdk
WORKDIR /user
COPY --from=build /user/target/*.jar /user/user.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "user.jar"]
