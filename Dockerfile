FROM maven:3.9.9-eclipse-temurin-17-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/target/inventory-tracker-1.0.0.jar /app/app.jar
ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Dserver.address=${SERVER_ADDRESS:-0.0.0.0} -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
