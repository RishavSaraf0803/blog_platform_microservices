#!/bin/bash

echo "🚀 Starting Blog Platform Deployment..."

# Build all services
echo "📦 Building all services..."
mvn clean package -DskipTests

# Build Docker images
echo "🐳 Building Docker images..."
docker-compose build

# Start services in order
echo "🔄 Starting services..."

# Start databases first
echo "🗄️ Starting databases..."
docker-compose up -d mysql mongodb

# Wait for databases to be ready
echo "⏳ Waiting for databases to be ready..."
sleep 30

# Start Eureka server
echo "🔍 Starting Eureka Server..."
docker-compose up -d eureka-server

# Wait for Eureka to be ready
echo "⏳ Waiting for Eureka to be ready..."
sleep 20

# Start microservices
echo "🔧 Starting microservices..."
docker-compose up -d user-service blog-service subscription-service payment-service

# Wait for services to register
echo "⏳ Waiting for services to register..."
sleep 30

# Start API Gateway
echo "🌐 Starting API Gateway..."
docker-compose up -d api-gateway

echo "✅ Deployment completed!"
echo ""
echo "📊 Service Status:"
echo "Eureka Server: http://localhost:8761"
echo "API Gateway: http://localhost:8080"
echo "User Service: http://localhost:8081"
echo "Blog Service: http://localhost:8090"
echo "Subscription Service: http://localhost:8085"
echo "Payment Service: http://localhost:8082"
echo ""
echo "🔍 Health Checks:"
echo "Eureka: http://localhost:8761/actuator/health"
echo "Gateway: http://localhost:8080/actuator/health"
echo "User: http://localhost:8081/actuator/health"
echo "Blog: http://localhost:8090/actuator/health"
echo "Subscription: http://localhost:8085/actuator/health"
echo "Payment: http://localhost:8082/actuator/health"
