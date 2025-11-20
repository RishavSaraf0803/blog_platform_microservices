#!/bin/bash

echo "🚀 Blog Platform MVP - Development Setup"
echo "=========================================="
echo ""

# Check prerequisites
echo "📋 Checking prerequisites..."

# Check Java
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 11 or higher."
    exit 1
fi
echo "✅ Java installed: $(java -version 2>&1 | head -n 1)"

# Check Maven
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.6+."
    exit 1
fi
echo "✅ Maven installed: $(mvn -version | head -n 1)"

# Check Node
if ! command -v node &> /dev/null; then
    echo "❌ Node.js is not installed. Please install Node.js 16+."
    exit 1
fi
echo "✅ Node.js installed: $(node --version)"

# Check Docker
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker."
    exit 1
fi
echo "✅ Docker installed: $(docker --version)"

echo ""
echo "📦 Installing frontend dependencies..."
cd frontend
npm install
cd ..

echo ""
echo "🏗️  Building backend services..."
mvn clean install -DskipTests

echo ""
echo "🐳 Starting Docker containers..."
docker-compose up -d mysql mongodb redis

echo ""
echo "⏳ Waiting for databases to be ready..."
sleep 15

echo ""
echo "🎉 Setup complete!"
echo ""
echo "To start the services:"
echo "  Backend: mvn spring-boot:run (in each service directory)"
echo "  Frontend: cd frontend && npm start"
echo "  Or use: docker-compose up"
echo ""
echo "Access the application at: http://localhost:3000"
echo "API Gateway: http://localhost:8080"
echo "Eureka Dashboard: http://localhost:8761"
echo ""
