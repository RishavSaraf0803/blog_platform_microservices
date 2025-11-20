# Blog Platform - Microservices MVP

A production-ready blog platform built with Spring Boot microservices, React, and modern cloud-native technologies.

## Features

✅ **User Management** - Registration, JWT authentication, OAuth ready
✅ **Blog CRUD** - Create, read, update, delete with rich text editor
✅ **Social Features** - Claps, bookmarks, views, reading history
✅ **Subscription System** - 4-tier plans (FREE, BASIC, PREMIUM, PRO)
✅ **Payment Processing** - Secure transactions, PCI-DSS compliant
✅ **Service Discovery** - Eureka for dynamic service registration
✅ **API Gateway** - Centralized routing and load balancing

## Quick Start

### Prerequisites
- Java 11+, Maven 3.6+, Node.js 16+, Docker

### Setup
```bash
# Install frontend dependencies
cd frontend && npm install && cd ..

# Start all services
docker-compose up
```

### Access
- **Frontend:** http://localhost:3000
- **API Gateway:** http://localhost:8080
- **Eureka Dashboard:** http://localhost:8761

## Architecture

```
React Frontend (3000)
    ↓
API Gateway (8080) ← Eureka (8761)
    ↓
├── User Service (8081) - MySQL
├── Blog Service (8090) - MongoDB
├── Payment Service (8082) - MySQL
└── Subscription Service (8085) - MongoDB
```

## Tech Stack

**Backend:** Spring Boot 2.4.4, Spring Cloud, Spring Security, JWT
**Frontend:** React 19, TypeScript, Material-UI, React Quill
**Databases:** MySQL 8.0, MongoDB 4.4, Redis 7
**Infrastructure:** Docker, Eureka, Spring Cloud Gateway

## Documentation

📚 **[Complete Documentation](./docs/)**

- **[Setup Guide](./docs/SETUP.md)** - Development environment setup
- **[API Documentation](./docs/API.md)** - REST API endpoints
- **[Architecture](./docs/ARCHITECTURE.md)** - System design & data flow
- **[Best Practices](./docs/BEST_PRACTICES.md)** - Code quality guidelines
- **[Enhancements](./docs/ENHANCEMENTS.md)** - Roadmap & future features
- **[Implementation Status](./docs/IMPLEMENTATION_STATUS.md)** - Current state

## Project Structure

```
├── eureka-server/          # Service discovery
├── api-gateway/            # API Gateway (Spring Cloud Gateway)
├── userservice/            # User auth & profiles (MySQL)
├── blogservice/            # Blog CRUD & content (MongoDB)
├── paymentservice/         # Subscriptions & payments (MySQL)
├── subscriptionservice/    # Feature subscriptions (MongoDB)
├── lambda-service/         # AWS S3 content processing
├── frontend/               # React TypeScript app
├── docs/                   # Documentation
├── mysql-init/             # Database initialization
└── docker-compose.yml      # Container orchestration
```

## Development

### Run Locally
```bash
# Start databases only
docker-compose up -d mysql mongodb redis

# Run each service manually
cd eureka-server && mvn spring-boot:run &
cd api-gateway && mvn spring-boot:run &
cd userservice && mvn spring-boot:run &
cd blogservice && mvn spring-boot:run &
cd paymentservice && mvn spring-boot:run &

# Start frontend
cd frontend && npm start
```

### Build
```bash
# Build all services
mvn clean install

# Build specific service
cd userservice && mvn clean package
```

### Test
```bash
# Run all tests
mvn test

# Frontend tests
cd frontend && npm test
```

## API Endpoints

### Authentication
```http
POST /api/v1/auth/register  # Register new user
POST /api/v1/auth/login     # Login
GET  /api/v1/auth/me        # Get current user
```

### Blog Posts
```http
POST   /api/v1/blog/posts              # Create post
PUT    /api/v1/blog/posts/{id}         # Update post
DELETE /api/v1/blog/posts/{id}         # Delete post
GET    /api/v1/blog/posts              # List all (paginated)
GET    /api/v1/blog/posts/{id}         # Get single post
GET    /api/v1/blog/posts/trending     # Trending posts
```

### Subscriptions
```http
GET  /api/v1/payment/plans              # Get all plans
POST /api/v1/payment/subscribe          # Subscribe to plan
GET  /api/v1/payment/subscription       # Get user subscription
POST /api/v1/payment/subscription/cancel # Cancel subscription
GET  /api/v1/payment/transactions       # Transaction history
```

Full API documentation: [docs/API.md](./docs/API.md)

## Security

⚠️ **Before Production:**

1. **Generate secure JWT secret:**
   ```bash
   openssl rand -base64 32
   export JWT_SECRET="generated-secret"
   ```

2. **Update CORS origins:**
   ```yaml
   # Only allow your domain
   allowedOrigins: ["https://yourdomain.com"]
   ```

3. **Change default passwords:**
   ```yaml
   MYSQL_ROOT_PASSWORD: your-strong-password
   MONGO_PASSWORD: your-strong-password
   ```

4. **Enable HTTPS** with reverse proxy (Nginx/Traefik)

## Current Limitations

- OAuth UI not implemented (backend ready)
- Search limited (consider Elasticsearch)
- No comments system yet
- Frontend analytics pending

See [docs/ENHANCEMENTS.md](./docs/ENHANCEMENTS.md) for roadmap.

## Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing`)
3. Commit changes (`git commit -m 'Add feature'`)
4. Push to branch (`git push origin feature/amazing`)
5. Open Pull Request

## License

MIT License - see LICENSE file

## Support

- **Documentation:** [docs/](./docs/)
- **Issues:** GitHub Issues
- **Status:** [docs/IMPLEMENTATION_STATUS.md](./docs/IMPLEMENTATION_STATUS.md)

---

**Built with Spring Boot microservices architecture** 🚀
