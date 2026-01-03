FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:resolve

COPY src ./src

RUN mvn -B clean verify

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /app/target/*.jar coupon-api.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","coupon-api.jar"]
