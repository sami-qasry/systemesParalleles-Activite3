FROM maven:3.9.4-jdk-11 AS build
WORKDIR /workspace
COPY . .
RUN mvn -DskipTests package -pl config-server -am

FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /workspace/config-server/target/config-server-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
