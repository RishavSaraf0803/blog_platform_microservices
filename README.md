# 📝 Blog Platform - Medium-like Microservices Application

A comprehensive blog platform built with microservices architecture, featuring user management, content creation, subscription services, and AWS Lambda integration for automated content processing.

## 🌟 Features

### ✨ Core Features
- **User Management**: Registration, authentication, and profile management
- **Blog Creation**: Rich text editor with markdown support
- **Content Discovery**: Trending posts, categories, and search functionality
- **Social Features**: Follow users, clap on posts, bookmark content
- **Premium Subscriptions**: Tiered subscription plans with payment processing
- **AWS Integration**: S3 content storage with Lambda processing
- **Real-time Updates**: Live content updates and notifications

### 🎨 Frontend Features
- **Modern UI**: Material-UI components with responsive design
- **Authentication**: JWT-based login with social OAuth (Google, GitHub)
- **Interactive Elements**: Claps, bookmarks, view tracking
- **User Profiles**: Enhanced profiles with social links and statistics
- **Content Management**: Draft system, publishing workflow

### 🔧 Backend Features
- **Microservices Architecture**: Scalable and maintainable service design
- **Service Discovery**: Eureka server for dynamic service registration
- **API Gateway**: Centralized routing and load balancing
- **Database Integration**: MySQL for users, MongoDB for content
- **Caching**: Redis for performance optimization
- **Health Monitoring**: Comprehensive health checks and monitoring

## 🏗️ Architecture

### System Architecture
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   React Frontend │    │   API Gateway    │    │  Eureka Server  │
│   (Port 3000)   │◄──►│   (Port 8080)   │◄──►│   (Port 8761)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                    ┌───────────┼───────────┐
                    │           │           │
            ┌───────▼───┐ ┌─────▼─────┐ ┌──▼────────┐
            │User Service│ │Blog Service│ │Payment Svc│
            │(Port 8081) │ │(Port 8090) │ │(Port 8082)│
            └────────────┘ └────────────┘ └───────────┘
                    │           │           │
            ┌───────▼───┐ ┌─────▼─────┐ ┌──▼────────┐
            │   MySQL    │ │ MongoDB   │ │ MongoDB   │
            │(Port 3306) │ │(Port 27017)│ │(Port 27017)│
            └────────────┘ └────────────┘ └───────────┘
```

### Microservices Overview

| Service | Port | Database | Purpose |
|---------|------|----------|---------|
| **Frontend** | 3000 | - | React TypeScript UI |
| **API Gateway** | 8080 | - | Request routing and load balancing |
| **Eureka Server** | 8761 | - | Service discovery and registration |
| **User Service** | 8081 | MySQL | User management and authentication |
| **Blog Service** | 8090 | MongoDB | Content management and interactions |
| **Payment Service** | 8082 | MongoDB | Payment processing and subscriptions |
| **Subscription Service** | 8085 | MongoDB | User following and premium features |
| **Lambda Service** | 9000 | - | AWS S3 content processing |

## 🚀 Quick Start

### Prerequisites
- **Java 11** or higher
- **Maven 3.6+**
- **Node.js 16+** and npm
- **Docker** and Docker Compose
- **MySQL 8.0**
- **MongoDB 4.4+**
- **Redis 7+**

### Environment Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd WetherApp
   ```

2. **Set environment variables**
   ```bash
   # Create .env file
   cp .env.example .env
   
   # Edit .env with your values
   export GOOGLE_CLIENT_ID=your_google_client_id
   export GOOGLE_CLIENT_SECRET=your_google_client_secret
   export GITHUB_CLIENT_ID=your_github_client_id
   export GITHUB_CLIENT_SECRET=your_github_client_secret
   export JWT_SECRET=your_jwt_secret_key
   export AWS_ACCESS_KEY_ID=your_aws_access_key
   export AWS_SECRET_ACCESS_KEY=your_aws_secret_key
   export AWS_DEFAULT_REGION=us-east-1
   ```

3. **Start with Docker Compose**
   ```bash
   # Build and start all services
   docker-compose up -d
   
   # Check service status
   docker-compose ps
   ```

4. **Access the application**
   - **Frontend**: http://localhost:3000
   - **API Gateway**: http://localhost:8080
   - **Eureka Dashboard**: http://localhost:8761
   - **Service Health**: http://localhost:8080/actuator/health

### Manual Setup (Development)

1. **Start databases**
   ```bash
   # Start MySQL
   docker run -d --name mysql -p 3306:3306 \
     -e MYSQL_ROOT_PASSWORD=root \
     -e MYSQL_DATABASE=userdb \
     mysql:8.0
   
   # Start MongoDB
   docker run -d --name mongodb -p 27017:27017 \
     -e MONGO_INITDB_ROOT_USERNAME=root \
     -e MONGO_INITDB_ROOT_PASSWORD=rootpass \
     mongo:4.4
   
   # Start Redis
   docker run -d --name redis -p 6379:6379 redis:7-alpine
   ```

2. **Build and run services**
   ```bash
   # Build all services
   mvn clean package -DskipTests
   
   # Run services in order
   # 1. Eureka Server
   cd eureka-server && mvn spring-boot:run &
   
   # 2. User Service
   cd userservice && mvn spring-boot:run &
   
   # 3. Blog Service
   cd favoriteservice && mvn spring-boot:run &
   
   # 4. Payment Service
   cd paymentservice && mvn spring-boot:run &
   
   # 5. Subscription Service
   cd subscriptionservice && mvn spring-boot:run &
   
   # 6. API Gateway
   cd api-gateway && mvn spring-boot:run &
   ```

3. **Start frontend**
   ```bash
   cd frontend
   npm install
   npm start
   ```

## 📚 API Documentation

### Authentication Endpoints
```http
POST /api/v1/auth/register
POST /api/v1/auth/login
POST /api/v1/auth/logout
GET  /api/v1/auth/profile
```

### Blog Management
```http
GET    /api/v1/blog/posts              # Get all posts
GET    /api/v1/blog/posts/{id}         # Get specific post
POST   /api/v1/blog/posts              # Create new post
PUT    /api/v1/blog/posts/{id}         # Update post
DELETE /api/v1/blog/posts/{id}         # Delete post
GET    /api/v1/blog/posts/trending     # Get trending posts
GET    /api/v1/blog/posts/category/{category}  # Get posts by category
```

### User Interactions
```http
POST   /api/v1/blog/posts/{id}/clap    # Clap on post
POST   /api/v1/blog/posts/{id}/bookmark # Bookmark post
DELETE /api/v1/blog/posts/{id}/bookmark # Remove bookmark
POST   /api/v1/blog/posts/{id}/view    # Record view
GET    /api/v1/blog/users/{id}/bookmarks # Get user bookmarks
GET    /api/v1/blog/users/{id}/history  # Get reading history
```

### Subscription Management
```http
POST   /api/v1/subscriptions/follow   # Follow user
DELETE /api/v1/subscriptions/follow   # Unfollow user
GET    /api/v1/subscriptions/followers # Get followers
GET    /api/v1/subscriptions/following  # Get following
POST   /api/v1/subscriptions/premium # Subscribe to premium
```

### Payment Processing
```http
POST   /api/v1/payments/process        # Process payment
GET    /api/v1/payments/history        # Payment history
POST   /api/v1/payments/subscription   # Subscription payment
```

## 🗄️ Database Schema

### MySQL (User Service)
```sql
-- Users table
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    bio TEXT,
    profile_image_url VARCHAR(500),
    cover_image_url VARCHAR(500),
    website_url VARCHAR(500),
    twitter_handle VARCHAR(100),
    linkedin_url VARCHAR(500),
    followers_count INT DEFAULT 0,
    following_count INT DEFAULT 0,
    posts_count INT DEFAULT 0,
    total_claps INT DEFAULT 0,
    is_verified BOOLEAN DEFAULT FALSE,
    is_premium BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_active TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### MongoDB Collections

#### Blog Posts
```javascript
{
  postId: String,
  authorId: String,
  title: String,
  content: String,
  excerpt: String,
  coverImageUrl: String,
  tags: [String],
  status: String, // DRAFT, PUBLISHED, ARCHIVED
  publishedAt: Date,
  createdAt: Date,
  updatedAt: Date,
  claps: Number,
  views: Number,
  commentsCount: Number,
  readingTime: Number,
  isPremium: Boolean,
  category: String,
  bookmarkedBy: [String]
}
```

#### User Interactions
```javascript
{
  interactionId: String,
  userId: String,
  postId: String,
  isClapped: Boolean,
  clapsCount: Number,
  isBookmarked: Boolean,
  isRead: Boolean,
  lastReadAt: Date,
  createdAt: Date,
  updatedAt: Date
}
```

## 🔧 Configuration

### Frontend Configuration
```typescript
// src/services/api.ts
const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';
```

### Backend Configuration
```yaml
# application.yml
spring:
  profiles:
    active: docker
  datasource:
    url: jdbc:mysql://mysql:3306/userdb
    username: root
    password: root
  data:
    mongodb:
      host: mongodb
      port: 27017
      database: BlogPlatformDB
```

### Docker Compose Configuration
```yaml
# docker-compose.yml
version: '3.8'
services:
  eureka-server:
    build: ./eureka-server
    ports:
      - "8761:8761"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
```

## 🧪 Testing

### Frontend Testing
```bash
cd frontend
npm test                    # Run tests
npm run test:coverage      # Coverage report
npm run test:watch         # Watch mode
```

### Backend Testing
```bash
# Run all tests
mvn test

# Run specific service tests
cd userservice && mvn test
cd favoriteservice && mvn test
cd paymentservice && mvn test
cd subscriptionservice && mvn test
```

### Integration Testing
```bash
# Start test environment
docker-compose -f docker-compose.test.yml up --abort-on-container-exit

# Run integration tests
mvn verify
```

## 🚀 Deployment

### Production Deployment

1. **AWS Deployment**
   ```bash
   # Deploy Lambda function
   cd lambda-service
   serverless deploy
   
   # Deploy infrastructure
   terraform apply
   ```

2. **Kubernetes Deployment**
   ```bash
   # Apply Kubernetes manifests
   kubectl apply -f k8s/
   
   # Check deployment status
   kubectl get pods
   kubectl get services
   ```

3. **Docker Swarm Deployment**
   ```bash
   # Initialize swarm
   docker swarm init
   
   # Deploy stack
   docker stack deploy -c docker-compose.prod.yml blog-platform
   ```

### Environment Variables for Production
```bash
# Production environment
export SPRING_PROFILES_ACTIVE=production
export MYSQL_HOST=your-mysql-host
export MONGODB_HOST=your-mongodb-host
export REDIS_HOST=your-redis-host
export JWT_SECRET=your-production-jwt-secret
export AWS_REGION=us-east-1
export S3_BUCKET_NAME=your-production-bucket
```

## 📊 Monitoring and Logging

### Health Checks
- **Eureka Server**: http://localhost:8761/actuator/health
- **API Gateway**: http://localhost:8080/actuator/health
- **User Service**: http://localhost:8081/actuator/health
- **Blog Service**: http://localhost:8090/actuator/health
- **Payment Service**: http://localhost:8082/actuator/health
- **Subscription Service**: http://localhost:8085/actuator/health

### Monitoring Setup
```bash
# Start monitoring stack
docker-compose -f docker-compose.monitoring.yml up -d

# Access monitoring tools
# Prometheus: http://localhost:9090
# Grafana: http://localhost:3001
# ELK Stack: http://localhost:5601
```

## 🔐 Security

### Authentication & Authorization
- **JWT Tokens**: Secure token-based authentication
- **OAuth Integration**: Google and GitHub login
- **Role-based Access**: User roles and permissions
- **Password Security**: BCrypt hashing

### Data Protection
- **HTTPS**: SSL/TLS encryption
- **CORS**: Cross-origin resource sharing configuration
- **Input Validation**: Comprehensive input sanitization
- **SQL Injection Prevention**: Parameterized queries

### Security Headers
```yaml
# Security configuration
security:
  headers:
    frame-options: DENY
    content-type-options: nosniff
    xss-protection: 1; mode=block
```

## 📈 Performance Optimization

### Caching Strategy
- **Redis Caching**: Session and data caching
- **Database Optimization**: Connection pooling and indexing
- **CDN Integration**: Static asset delivery
- **Image Optimization**: Compressed and resized images

### Scalability Features
- **Horizontal Scaling**: Stateless microservices
- **Load Balancing**: API Gateway load distribution
- **Service Discovery**: Dynamic service registration
- **Container Orchestration**: Docker and Kubernetes support

## 🤝 Contributing

1. **Fork the repository**
2. **Create a feature branch**
   ```bash
   git checkout -b feature/amazing-feature
   ```
3. **Commit your changes**
   ```bash
   git commit -m 'Add some amazing feature'
   ```
4. **Push to the branch**
   ```bash
   git push origin feature/amazing-feature
   ```
5. **Open a Pull Request**

### Development Guidelines
- Follow the existing code style
- Write comprehensive tests
- Update documentation
- Ensure all tests pass
- Follow semantic versioning

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

### Getting Help
- **Documentation**: Check the `/docs` folder for detailed guides
- **Issues**: Report bugs and request features via GitHub Issues
- **Discussions**: Join community discussions in GitHub Discussions

### Common Issues

**Service won't start**
```bash
# Check logs
docker-compose logs [service-name]

# Restart service
docker-compose restart [service-name]
```

**Database connection issues**
```bash
# Check database status
docker-compose ps mysql mongodb

# Reset databases
docker-compose down -v
docker-compose up -d
```

**Frontend build issues**
```bash
# Clear node modules
cd frontend
rm -rf node_modules package-lock.json
npm install
```

## 🗺️ Roadmap

### Upcoming Features
- [ ] **Comments System**: Threaded comments with moderation
- [ ] **Search Service**: Full-text search with Elasticsearch
- [ ] **Notification Service**: Real-time notifications
- [ ] **Analytics Dashboard**: User behavior analytics
- [ ] **Mobile App**: React Native mobile application
- [ ] **Content Moderation**: AI-powered content filtering
- [ ] **Multi-language Support**: Internationalization
- [ ] **API Rate Limiting**: Advanced rate limiting strategies

### Technical Improvements
- [ ] **GraphQL API**: Modern API query language
- [ ] **Event Sourcing**: Event-driven architecture
- [ ] **CQRS Pattern**: Command Query Responsibility Segregation
- [ ] **Microservice Mesh**: Service mesh implementation
- [ ] **Chaos Engineering**: Resilience testing
- [ ] **Performance Testing**: Load and stress testing

---

## 📞 Contact

- **Project Maintainer**: [Your Name]
- **Email**: [your.email@example.com]
- **GitHub**: [@yourusername]
- **LinkedIn**: [Your LinkedIn Profile]

---

**Built with ❤️ using Spring Boot, React, and modern microservices architecture.**