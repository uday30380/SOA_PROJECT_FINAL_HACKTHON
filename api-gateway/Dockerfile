FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY eureka-server/pom.xml eureka-server/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY KL1.1/pom.xml KL1.1/pom.xml
COPY KL2.1/pom.xml KL2.1/pom.xml
COPY KL3.1/pom.xml KL3.1/pom.xml
COPY kitchen-batch-service/pom.xml kitchen-batch-service/pom.xml
COPY api-gateway/src api-gateway/src
RUN mvn -pl api-gateway -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/api-gateway/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.jar"]
