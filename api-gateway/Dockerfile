FROM maven:3.9.9-eclipse-temurin-24 AS build
WORKDIR /workspace
COPY . .
RUN mvn -pl api-gateway -am clean package -DskipTests

FROM eclipse-temurin:24-jre
WORKDIR /app
COPY --from=build /workspace/api-gateway/target/*.jar app.jar
ENTRYPOINT ["sh","-c","java -XX:MaxRAMPercentage=50.0 -XX:InitialRAMPercentage=20.0 -Xss512k -jar app.jar --server.port=${PORT:-8080}"]
