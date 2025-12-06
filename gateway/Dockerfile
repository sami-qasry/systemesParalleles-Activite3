FROM maven:3.9.4-jdk-11 AS build
WORKDIR /workspace
COPY . .
RUN mvn -DskipTests package -pl gateway -am

FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /workspace/gateway/target/gateway-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
