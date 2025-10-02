# Blog Platform - Production Deployment Guide

## 🏗️ Architecture Overview

This Medium-like blog platform is built with microservices architecture:

```
┌─────────────────────────────────────────────────────────────────┐
│                        API Gateway (8080)                       │
│                    (Spring Cloud Gateway)                       │
└─────────────────────┬───────────────────────────────────────────┘
                      │
    ┌─────────────────┼─────────────────┐
    │                 │                 │
┌───▼───┐         ┌───▼───┐         ┌───▼───┐
│ Eureka│         │ MySQL │         │MongoDB│
│Server │         │ (3306)│         │(27017)│
│(8761) │         └───────┘         └───────┘
└───────┘
    │
┌───▼─────────────────────────────────────────────────────────────┐
│                    Microservices                                │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐│
│  │User Service │ │Blog Service  │ │Subscription │ │Payment      ││
│  │   (8081)    │ │   (8090)    │ │Service(8085)│ │Service(8082)││
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘│
└─────────────────────────────────────────────────────────────────┘
```

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- Java 11
- Maven 3.6+

### 1. Clone and Build
```bash
git clone <your-repo>
cd WetherApp
mvn clean package -DskipTests
```

### 2. Deploy with Docker Compose
```bash
# Make deployment script executable
chmod +x deploy.sh

# Run deployment
./deploy.sh
```

### 3. Manual Deployment
```bash
# Build all images
docker-compose build

# Start databases
docker-compose up -d mysql mongodb

# Wait for databases (30 seconds)
sleep 30

# Start Eureka
docker-compose up -d eureka-server

# Wait for Eureka (20 seconds)
sleep 20

# Start microservices
docker-compose up -d user-service blog-service subscription-service payment-service

# Wait for services to register (30 seconds)
sleep 30

# Start API Gateway
docker-compose up -d api-gateway
```

## 📊 Service Endpoints

### Service Discovery
- **Eureka Dashboard**: http://localhost:8761
- **Health Check**: http://localhost:8761/actuator/health

### API Gateway (Entry Point)
- **Base URL**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health

### Individual Services
- **User Service**: http://localhost:8081
- **Blog Service**: http://localhost:8090
- **Subscription Service**: http://localhost:8085
- **Payment Service**: http://localhost:8082

## 🔧 API Endpoints

### Authentication (via Gateway)
```bash
# Register User
POST http://localhost:8080/api/v1/auth/signup
{
  "name": "John Doe",
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "role": ["user"]
}

# Login
POST http://localhost:8080/api/v1/auth/signin
{
  "username": "johndoe",
  "password": "password123"
}
```

### Blog Operations (via Gateway)
```bash
# Create Blog Post
POST http://localhost:8080/api/v1/blog/posts
{
  "authorId": "1",
  "title": "My First Blog Post",
  "content": "This is the content of my blog post...",
  "category": "Technology",
  "tags": ["java", "spring", "microservices"]
}

# Get All Posts
GET http://localhost:8080/api/v1/blog/posts?page=0&size=10

# Clap on Post
POST http://localhost:8080/api/v1/blog/posts/{postId}/clap?userId=1&clapsCount=5

# Bookmark Post
POST http://localhost:8080/api/v1/blog/posts/{postId}/bookmark?userId=1
```

## 🏥 Health Monitoring

### Health Checks
All services expose health endpoints:
```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8090/actuator/health
curl http://localhost:8085/actuator/health
curl http://localhost:8082/actuator/health
```

### Metrics (Prometheus)
```bash
curl http://localhost:8080/actuator/prometheus
curl http://localhost:8081/actuator/prometheus
curl http://localhost:8090/actuator/prometheus
curl http://localhost:8085/actuator/prometheus
curl http://localhost:8082/actuator/prometheus
```

## 🗄️ Database Management

### MySQL (User Service)
```bash
# Connect to MySQL
docker exec -it blog-mysql mysql -u root -p

# Create database
CREATE DATABASE userdb;
```

### MongoDB (Other Services)
```bash
# Connect to MongoDB
docker exec -it blog-mongodb mongosh

# List databases
show dbs

# Use database
use BlogPlatformDB
```

## 🔍 Troubleshooting

### Check Service Status
```bash
# View all containers
docker-compose ps

# View logs
docker-compose logs eureka-server
docker-compose logs api-gateway
docker-compose logs user-service
docker-compose logs blog-service

# Follow logs
docker-compose logs -f blog-service
```

### Common Issues

1. **Services not registering with Eureka**
   - Check Eureka server is running: http://localhost:8761
   - Verify service configurations
   - Check network connectivity

2. **Database connection issues**
   - Ensure MySQL/MongoDB are running
   - Check database credentials
   - Verify network connectivity

3. **API Gateway routing issues**
   - Check service registration in Eureka
   - Verify route configurations
   - Check service health status

### Reset Everything
```bash
# Stop all services
docker-compose down

# Remove volumes (WARNING: This deletes all data)
docker-compose down -v

# Rebuild and restart
docker-compose build
docker-compose up -d
```

## 📈 Scaling Services

### Scale Individual Services
```bash
# Scale blog service to 3 instances
docker-compose up -d --scale blog-service=3

# Scale user service to 2 instances
docker-compose up -d --scale user-service=2
```

### Load Balancing
The API Gateway automatically load balances requests across multiple instances of the same service.

## 🔒 Production Considerations

### Security
- Change default passwords
- Use environment variables for secrets
- Enable HTTPS
- Implement proper CORS policies
- Add rate limiting

### Monitoring
- Set up Prometheus + Grafana
- Implement centralized logging (ELK stack)
- Add distributed tracing (Zipkin/Jaeger)
- Set up alerting

### Performance
- Configure connection pooling
- Add caching (Redis)
- Optimize database queries
- Implement circuit breakers

### Backup
- Regular database backups
- Container image backups
- Configuration backups

## 🎯 Next Steps

1. **Add Monitoring Stack**
   - Prometheus + Grafana
   - ELK Stack for logging

2. **Implement CI/CD**
   - GitHub Actions
   - Automated testing
   - Blue-green deployments

3. **Add More Features**
   - Comments system
   - Search service
   - Notification service
   - File upload service

4. **Production Hardening**
   - Security scanning
   - Performance testing
   - Disaster recovery
   - Compliance checks

This deployment provides a solid foundation for a production-ready blog platform!
