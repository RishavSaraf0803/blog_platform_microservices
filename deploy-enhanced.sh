#!/bin/bash

# Enhanced Blog Platform Deployment Script
# This script builds and deploys the complete blog platform with React frontend and Lambda service

set -e

echo "🚀 Starting Enhanced Blog Platform Deployment..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check prerequisites
check_prerequisites() {
    print_status "Checking prerequisites..."
    
    # Check if Docker is running
    if ! docker info > /dev/null 2>&1; then
        print_error "Docker is not running. Please start Docker and try again."
        exit 1
    fi
    
    # Check if Node.js is installed
    if ! command -v node &> /dev/null; then
        print_error "Node.js is not installed. Please install Node.js and try again."
        exit 1
    fi
    
    # Check if npm is installed
    if ! command -v npm &> /dev/null; then
        print_error "npm is not installed. Please install npm and try again."
        exit 1
    fi
    
    print_success "Prerequisites check passed"
}

# Build Java microservices
build_java_services() {
    print_status "Building Java microservices..."
    
    # Make mvnw executable
    chmod +x mvnw
    
    # Build all services
    ./mvnw clean package -DskipTests
    
    if [ $? -eq 0 ]; then
        print_success "Java services built successfully"
    else
        print_error "Failed to build Java services"
        exit 1
    fi
}

# Build React frontend
build_frontend() {
    print_status "Building React frontend..."
    
    cd frontend
    
    # Install dependencies
    npm install
    
    # Build the application
    npm run build
    
    if [ $? -eq 0 ]; then
        print_success "Frontend built successfully"
    else
        print_error "Failed to build frontend"
        exit 1
    fi
    
    cd ..
}

# Build Lambda service
build_lambda_service() {
    print_status "Building Lambda service..."
    
    cd lambda-service
    
    # Create virtual environment
    python3 -m venv venv
    source venv/bin/activate
    
    # Install dependencies
    pip install -r requirements.txt
    
    # Deactivate virtual environment
    deactivate
    
    print_success "Lambda service prepared"
    cd ..
}

# Build Docker images
build_docker_images() {
    print_status "Building Docker images..."
    
    # Build all services
    docker-compose build
    
    if [ $? -eq 0 ]; then
        print_success "Docker images built successfully"
    else
        print_error "Failed to build Docker images"
        exit 1
    fi
}

# Start services
start_services() {
    print_status "Starting services..."
    
    # Stop any existing services
    docker-compose down 2>/dev/null || true
    
    # Start all services
    docker-compose up -d
    
    if [ $? -eq 0 ]; then
        print_success "Services started successfully"
    else
        print_error "Failed to start services"
        exit 1
    fi
}

# Wait for services to be ready
wait_for_services() {
    print_status "Waiting for services to be ready..."
    
    # Wait for databases
    print_status "Waiting for databases..."
    sleep 30
    
    # Wait for Eureka Server
    print_status "Waiting for Eureka Server..."
    for i in {1..30}; do
        if curl -s http://localhost:8761/actuator/health > /dev/null 2>&1; then
            print_success "Eureka Server is ready"
            break
        fi
        if [ $i -eq 30 ]; then
            print_error "Eureka Server failed to start"
            exit 1
        fi
        sleep 2
    done
    
    # Wait for API Gateway
    print_status "Waiting for API Gateway..."
    for i in {1..30}; do
        if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
            print_success "API Gateway is ready"
            break
        fi
        if [ $i -eq 30 ]; then
            print_error "API Gateway failed to start"
            exit 1
        fi
        sleep 2
    done
    
    # Wait for Frontend
    print_status "Waiting for Frontend..."
    for i in {1..30}; do
        if curl -s http://localhost:3000 > /dev/null 2>&1; then
            print_success "Frontend is ready"
            break
        fi
        if [ $i -eq 30 ]; then
            print_error "Frontend failed to start"
            exit 1
        fi
        sleep 2
    done
}

# Display service status
show_status() {
    print_status "Service Status:"
    echo ""
    echo "🌐 Frontend Application:"
    echo "   URL: http://localhost:3000"
    echo "   Status: $(curl -s -o /dev/null -w "%{http_code}" http://localhost:3000)"
    echo ""
    echo "🔗 API Gateway:"
    echo "   URL: http://localhost:8080"
    echo "   Status: $(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/actuator/health)"
    echo ""
    echo "🔍 Service Discovery:"
    echo "   URL: http://localhost:8761"
    echo "   Status: $(curl -s -o /dev/null -w "%{http_code}" http://localhost:8761/actuator/health)"
    echo ""
    echo "📊 Microservices:"
    echo "   User Service: http://localhost:8081"
    echo "   Blog Service: http://localhost:8090"
    echo "   Payment Service: http://localhost:8082"
    echo "   Subscription Service: http://localhost:8085"
    echo ""
    echo "🔧 Lambda Service:"
    echo "   URL: http://localhost:9000"
    echo ""
    echo "💾 Databases:"
    echo "   MySQL: localhost:3306"
    echo "   MongoDB: localhost:27017"
    echo ""
}

# Test S3 processing
test_s3_processing() {
    print_status "Testing S3 processing..."
    
    # Create a test blog post
    cat > /tmp/test-blog.md << EOF
---
title: "Test Blog Post from S3"
author: "Test Author"
category: "Testing"
tags: "test, s3, lambda"
---

# Test Blog Post

This is a test blog post created to verify the S3 processing pipeline.

## Features Tested

- Markdown to HTML conversion
- Metadata extraction
- Tag processing
- Content processing

## Conclusion

The S3 processing pipeline is working correctly!
EOF

    print_success "Test blog post created at /tmp/test-blog.md"
    print_warning "To test S3 processing, upload this file to your S3 bucket and trigger the Lambda function"
}

# Main deployment function
main() {
    echo "🎯 Enhanced Blog Platform Deployment"
    echo "=================================="
    echo ""
    
    check_prerequisites
    build_java_services
    build_frontend
    build_lambda_service
    build_docker_images
    start_services
    wait_for_services
    show_status
    test_s3_processing
    
    echo ""
    print_success "🎉 Enhanced Blog Platform deployed successfully!"
    echo ""
    echo "📋 Next Steps:"
    echo "1. Open http://localhost:3000 in your browser"
    echo "2. Register a new account"
    echo "3. Test the blog functionality"
    echo "4. Upload markdown files to S3 for processing"
    echo ""
    echo "📚 Documentation:"
    echo "- Architecture: ENHANCED_ARCHITECTURE.md"
    echo "- Deployment: PRODUCTION_DEPLOYMENT.md"
    echo "- Sample blogs: sample-blogs/"
    echo ""
}

# Handle script arguments
case "${1:-deploy}" in
    "deploy")
        main
        ;;
    "stop")
        print_status "Stopping all services..."
        docker-compose down
        print_success "All services stopped"
        ;;
    "restart")
        print_status "Restarting all services..."
        docker-compose restart
        print_success "All services restarted"
        ;;
    "status")
        show_status
        ;;
    "logs")
        docker-compose logs -f
        ;;
    "clean")
        print_status "Cleaning up..."
        docker-compose down -v
        docker system prune -f
        print_success "Cleanup completed"
        ;;
    *)
        echo "Usage: $0 {deploy|stop|restart|status|logs|clean}"
        echo ""
        echo "Commands:"
        echo "  deploy   - Deploy the complete platform (default)"
        echo "  stop     - Stop all services"
        echo "  restart  - Restart all services"
        echo "  status   - Show service status"
        echo "  logs     - Show service logs"
        echo "  clean    - Clean up containers and volumes"
        exit 1
        ;;
esac
