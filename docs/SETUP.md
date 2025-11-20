# Development Setup Guide

## Prerequisites

- **Java 11+** - `java -version`
- **Maven 3.6+** - `mvn -version`
- **Node.js 16+** - `node -version`
- **Docker** - `docker --version`
- **Docker Compose** - `docker-compose --version`

## Quick Start

### 1. Clone Repository
```bash
git clone <repository-url>
cd JavaBackendServices-Projects
```

### 2. Install Frontend Dependencies
```bash
cd frontend
npm install
cd ..
```

### 3. Start Services

**Option A: Docker Compose (Recommended)**
```bash
docker-compose up
```

**Option B: Manual Start**
```bash
# Start databases
docker-compose up -d mysql mongodb redis

# Build all services
mvn clean install -DskipTests

# Start services in order
cd eureka-server && mvn spring-boot:run &
cd userservice && mvn spring-boot:run &
cd blogservice && mvn spring-boot:run &
cd paymentservice && mvn spring-boot:run &
cd subscriptionservice && mvn spring-boot:run &
cd api-gateway && mvn spring-boot:run &

# Start frontend
cd frontend && npm start
```

### 4. Access Application
- Frontend: http://localhost:3000
- API Gateway: http://localhost:8080
- Eureka Dashboard: http://localhost:8761

## Environment Variables

Create `.env` file in project root:
```bash
# JWT Secret
JWT_SECRET=your-secret-key-here

# MySQL
MYSQL_ROOT_PASSWORD=root

# MongoDB
MONGO_USERNAME=root
MONGO_PASSWORD=rootpass

# Redis
REDIS_PASSWORD=

# OAuth (optional)
GOOGLE_CLIENT_ID=your-client-id
GOOGLE_CLIENT_SECRET=your-secret
GITHUB_CLIENT_ID=your-client-id
GITHUB_CLIENT_SECRET=your-secret

# AWS (optional)
AWS_ACCESS_KEY_ID=your-key
AWS_SECRET_ACCESS_KEY=your-secret
S3_BUCKET_NAME=your-bucket
```

## Database Initialization

Databases are auto-created by Hibernate/Spring Data.

**MySQL databases:**
- `userdb` - User service
- `paymentdb` - Payment service

**MongoDB databases:**
- `BlogPlatformDB` - Blog service
- `subscription_db` - Subscription service

## Testing

### Backend Tests
```bash
# Run all tests
mvn test

# Run specific service tests
cd userservice && mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

## Common Issues

### Port Already in Use
```bash
# Find process using port
lsof -i :8080

# Kill process
kill -9 <PID>
```

### Database Connection Failed
```bash
# Restart containers
docker-compose down
docker-compose up -d mysql mongodb redis

# Wait 15 seconds for databases to initialize
```

### Frontend Build Errors
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

## Development Workflow

1. Make code changes
2. Service auto-reloads (Spring DevTools enabled)
3. Frontend auto-reloads (React hot reload)
4. Test changes
5. Commit to git

## IDE Setup

### IntelliJ IDEA
1. Open project as Maven project
2. Install Lombok plugin
3. Enable annotation processing
4. Set JDK to Java 11+

### VS Code
1. Install extensions:
   - Java Extension Pack
   - Spring Boot Extension Pack
   - ESLint
   - Prettier
2. Open workspace
3. Run services from terminal

## Next Steps

- Read [API.md](./API.md) for API documentation
- Read [ARCHITECTURE.md](./ARCHITECTURE.md) for system design
- Check [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md) for features
