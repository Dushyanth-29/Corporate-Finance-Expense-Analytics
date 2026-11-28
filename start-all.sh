#!/usr/bin/env bash
# Builds everything and starts: Eureka, auth-service, 2 x expense-service, API gateway.
set -e
cd "$(dirname "$0")"
./mvnw -q clean package -DskipTests
mkdir -p logs

run() { # name jar [extra args]
  name=$1; jar=$2; shift 2
  nohup java -jar "$jar" "$@" > "logs/$name.log" 2>&1 &
  echo $! >> logs/pids.txt
  echo "started $name (pid $!)"
}
: > logs/pids.txt

run eureka          eureka-server/target/eureka-server-0.0.1-SNAPSHOT.jar
sleep 20
run auth            auth-service/target/auth-service-0.0.1-SNAPSHOT.jar
sleep 15
run expense-8082    expense-service/target/expense-service-0.0.1-SNAPSHOT.jar --server.port=8082
sleep 12
run expense-8083    expense-service/target/expense-service-0.0.1-SNAPSHOT.jar --server.port=8083
sleep 12
run gateway         api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar

echo
echo "Everything is starting. Eureka dashboard: http://localhost:8761"
echo "Gateway (use this for all API calls):  http://localhost:8080"
echo "Run ./test-flow.sh to try it, ./stop-all.sh to stop."
