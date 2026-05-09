#!/bin/bash
set -e
echo "🚀 Starting Codex Platform..."

echo "📦 Building sandbox images..."
cd docker && ./build-sandboxes.sh && cd ..

echo "☕ Building all services..."
mvn clean package -DskipTests -q

echo "🐳 Starting all containers..."
docker-compose up -d

echo ""
echo "✅ Codex Platform is starting up!"
echo ""
echo "Wait ~60 seconds for all services to register with Eureka."
echo ""
echo "🔗 Service URLs:"
echo "   API Gateway:    http://localhost:8080"
echo "   Eureka:         http://localhost:8761  (eureka/eureka-secret)"
echo "   Prometheus:     http://localhost:9090"
echo "   Grafana:        http://localhost:3000  (admin/grafana-admin)"
echo "   Zipkin:         http://localhost:9411"
echo ""
echo "📝 Import postman/codex-api-collection.json into Postman to test!"
