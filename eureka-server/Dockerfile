FROM maven:3.9.4-jdk-11 AS build
WORKDIR /workspace
# copy full project into the image (build context will be project root)
COPY . .
# build only the eureka-server module and its dependencies
RUN mvn -DskipTests package -pl eureka-server -am

FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /workspace/eureka-server/target/eureka-server-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
