@echo off
cd /d %~dp0
call mvnw.cmd -q clean package -DskipTests || exit /b 1
if not exist logs mkdir logs

start "eureka"       cmd /c java -jar eureka-server\target\eureka-server-0.0.1-SNAPSHOT.jar
timeout /t 20 /nobreak >nul
start "auth"         cmd /c java -jar auth-service\target\auth-service-0.0.1-SNAPSHOT.jar
timeout /t 15 /nobreak >nul
start "expense-8082" cmd /c java -jar expense-service\target\expense-service-0.0.1-SNAPSHOT.jar --server.port=8082
timeout /t 12 /nobreak >nul
start "expense-8083" cmd /c java -jar expense-service\target\expense-service-0.0.1-SNAPSHOT.jar --server.port=8083
timeout /t 12 /nobreak >nul
start "gateway"      cmd /c java -jar api-gateway\target\api-gateway-0.0.1-SNAPSHOT.jar

echo.
echo Eureka dashboard: http://localhost:8761
echo Gateway:          http://localhost:8080
echo Close the opened console windows to stop the services.
