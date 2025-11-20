# System Architecture

## Overview

This is a microservices-based blog platform built with Spring Boot, React, and modern cloud-native technologies.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Layer                             │
│  ┌────────────────────────────────────────────────────┐    │
│  │  React Frontend (TypeScript + Material-UI)         │    │
│  │  Port: 3000                                         │    │
│  └────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                            │
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                    Gateway Layer                             │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Spring Cloud Gateway                               │    │
│  │  Port: 8080                                         │    │
│  │  - Routing                                          │    │
│  │  - Load Balancing                                   │    │
│  │  - CORS                                             │    │
│  └────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                            │
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                 Service Discovery Layer                      │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Eureka Server                                      │    │
│  │  Port: 8761                                         │    │
│  │  - Service Registration                             │    │
│  │  - Health Monitoring                                │    │
│  └────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        ↓                   ↓                   ↓
┌─────────────┐   ┌─────────────────┐   ┌──────────────┐
│User Service │   │  Blog Service   │   │Payment Service│
│  Port: 8081 │   │   Port: 8090    │   │  Port: 8082  │
│             │   │                 │   │              │
│  MySQL      │   │   MongoDB       │   │  MySQL       │
└─────────────┘   └─────────────────┘   └──────────────┘
```

## Service Details

### 1. User Service
**Technology:** Spring Boot + MySQL + Redis
**Port:** 8081
**Database:** MySQL (userdb)

**Responsibilities:**
- User registration & authentication
- JWT token generation & validation
- OAuth 2.0 integration (Google, GitHub)
- User profile management
- Rate limiting with Redis

**Key Components:**
- `JwtProvider` - Token generation/validation
- `WebSecurityConfig` - Security configuration
- `RateLimitingService` - API rate limiting
- `OAuth2UserService` - OAuth handling

### 2. Blog Service
**Technology:** Spring Boot + MongoDB
**Port:** 8090
**Database:** MongoDB (BlogPlatformDB)

**Responsibilities:**
- Blog post CRUD operations
- Content management (drafts, published, archived)
- Social features (claps, bookmarks, views)
- Reading time calculation
- Auto-excerpt generation
- Tag & category management

**Key Components:**
- `BlogService` - Business logic
- `BlogController` - REST endpoints
- `MongoConfig` - Index configuration
- `GlobalExceptionHandler` - Error handling

**MongoDB Collections:**
- `blog_posts` - Blog content
- `user_interactions` - User engagement data

### 3. Payment Service
**Technology:** Spring Boot + MySQL
**Port:** 8082
**Database:** MySQL (paymentdb)

**Responsibilities:**
- Subscription plan management
- User subscription lifecycle
- Transaction processing
- Payment history
- Auto-renewal handling

**Key Components:**
- `PaymentService` - Business logic
- `SubscriptionPlan` - Plan definitions (FREE, BASIC, PREMIUM, PRO)
- `UserSubscription` - User subscriptions
- `Transaction` - Payment records

**Tables:**
- `subscription_plans` - Available plans
- `user_subscriptions` - Active/cancelled subscriptions
- `transactions` - Payment audit trail

### 4. Subscription Service
**Technology:** Spring Boot + MongoDB
**Port:** 8085
**Database:** MongoDB (subscription_db)

**Responsibilities:**
- Feature subscription management
- User feature access control

**Note:** Currently basic implementation. Can be enhanced for user following.

### 5. API Gateway
**Technology:** Spring Cloud Gateway (Reactive)
**Port:** 8080

**Responsibilities:**
- Route requests to microservices
- Load balancing
- CORS configuration
- Request/response filtering

**Routes:**
```yaml
/api/v1/auth/**     → user-service
/api/v1/blog/**     → blog-service
/api/v1/payment/**  → payment-service
/api/v1/sub/**      → subscription-service
```

### 6. Eureka Server
**Technology:** Spring Cloud Netflix Eureka
**Port:** 8761

**Responsibilities:**
- Service registration
- Service discovery
- Health monitoring
- Load balancing support

## Data Flow Examples

### User Registration Flow
```
1. User → Frontend (POST /register)
2. Frontend → API Gateway
3. API Gateway → User Service
4. User Service → MySQL (save user)
5. User Service → Generate JWT
6. User Service → Frontend (return token + user)
7. Frontend → Store token in localStorage
```

### Create Blog Post Flow
```
1. User → Frontend (POST /blog/create)
2. Frontend → API Gateway (with JWT)
3. API Gateway → Blog Service
4. Blog Service → Validate JWT
5. Blog Service → Calculate reading time
6. Blog Service → Generate excerpt
7. Blog Service → MongoDB (save post)
8. Blog Service → Frontend (return created post)
```

### Subscribe to Plan Flow
```
1. User → Frontend (POST /subscribe)
2. Frontend → API Gateway
3. API Gateway → Payment Service
4. Payment Service → Validate plan
5. Payment Service → Create transaction
6. Payment Service → Create subscription
7. Payment Service → MySQL (save both)
8. Payment Service → Frontend (return subscription)
```

## Security Architecture

### Authentication Flow
```
1. User login → User Service
2. Validate credentials
3. Generate JWT (access + refresh tokens)
4. Return tokens to client
5. Client stores in localStorage
6. Include token in all requests (Authorization header)
7. Services validate JWT before processing
```

### Authorization
- **JWT Claims:** username, authorities, userId
- **Token Expiry:** 1 hour (access), 7 days (refresh)
- **Validation:** Each service validates JWT independently

## Database Architecture

### MySQL (ACID Compliance)
Used for:
- User data (authentication, profiles)
- Payment transactions (financial data)
- Subscription records

**Why MySQL:**
- ACID transactions required
- Strong consistency needed
- Complex queries on relational data

### MongoDB (Document Store)
Used for:
- Blog posts (dynamic schema)
- User interactions (high write volume)
- Feature subscriptions

**Why MongoDB:**
- Flexible schema for content
- High write throughput
- Easy horizontal scaling

### Redis (Cache)
Used for:
- Rate limiting counters
- Session caching (future)
- API response caching (future)

## Scalability Considerations

### Horizontal Scaling
- All services are stateless
- Can run multiple instances
- Eureka handles service discovery
- API Gateway does load balancing

### Database Scaling
- MySQL: Read replicas for user service
- MongoDB: Sharding for blog service
- Redis: Cluster mode for caching

### Performance Optimizations
- MongoDB indexes on frequently queried fields
- Connection pooling (HikariCP)
- Caching with Redis
- Pagination for large datasets
- Lazy loading of relationships

## Monitoring & Observability

### Health Checks
- Spring Boot Actuator on all services
- `/actuator/health` endpoints
- Eureka monitors service health
- Docker health checks

### Metrics (Planned)
- Prometheus for metrics collection
- Grafana for visualization
- Custom business metrics

### Logging (Planned)
- Centralized logging with ELK stack
- Distributed tracing with Jaeger
- Log correlation with trace IDs

## Deployment Architecture

### Development
- Docker Compose
- Local database instances
- Hot reload enabled

### Production (Planned)
- Kubernetes cluster
- Managed databases (RDS, Atlas)
- Managed Redis (ElastiCache)
- Load balancer (ALB/NLB)
- Auto-scaling groups
- CI/CD pipeline

## Technology Stack Summary

**Backend:**
- Spring Boot 2.4.4
- Spring Cloud 2020.0.3
- Spring Data JPA
- Spring Data MongoDB
- Spring Security
- JWT (jjwt)

**Frontend:**
- React 19.1.1
- TypeScript 4.9.5
- Material-UI 7.3.2
- React Router 7.9.3
- Axios 1.12.2
- React Quill 2.0.0

**Databases:**
- MySQL 8.0
- MongoDB 4.4
- Redis 7

**Infrastructure:**
- Docker
- Docker Compose
- Eureka (service discovery)
- Spring Cloud Gateway

## Future Enhancements

1. **API Gateway:** Rate limiting, circuit breaker
2. **Caching:** Redis for frequently accessed data
3. **Search:** Elasticsearch for full-text search
4. **Messaging:** Kafka/RabbitMQ for event-driven
5. **Monitoring:** Complete observability stack
6. **Security:** API key management, OAuth refresh
7. **Testing:** Integration tests, E2E tests
