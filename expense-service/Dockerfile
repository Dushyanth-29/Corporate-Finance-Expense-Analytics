FROM maven:3.9.9-eclipse-temurin-24 AS build
WORKDIR /workspace
COPY . .
RUN mvn -pl expense-service -am clean package -DskipTests

FROM eclipse-temurin:24-jre
WORKDIR /app
COPY --from=build /workspace/expense-service/target/*.jar app.jar
ENTRYPOINT ["sh","-c","java -Xms64m -Xmx220m -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=40m -XX:+UseSerialGC -Xss256k -jar app.jar --server.port=${PORT:-8085}"]
