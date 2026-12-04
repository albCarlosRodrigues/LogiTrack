FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /project
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B -pl delivery-service -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /project/delivery-service/target/app.jar .
USER 10001
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
