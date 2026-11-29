FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY eureka-server/pom.xml eureka-server/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY KL1.1/pom.xml KL1.1/pom.xml
COPY KL2.1/pom.xml KL2.1/pom.xml
COPY KL3.1/pom.xml KL3.1/pom.xml
COPY kitchen-batch-service/pom.xml kitchen-batch-service/pom.xml
COPY KL3.1/src KL3.1/src
RUN mvn -pl KL3.1 -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/KL3.1/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.jar"]
