# Medium-like Blog Platform

## Overview
This project has been transformed from a weather subscription app into a Medium-like blog platform with microservices architecture.

## Services Architecture

### 1. UserService (Port: 8081)
- **Purpose**: User management and authentication
- **Database**: MySQL
- **Features**: 
  - User registration/login
  - JWT authentication
  - Enhanced user profiles with bio, social links
  - User statistics (followers, posts, claps)

### 2. BlogService (Port: 8090) - Previously FavoriteService
- **Purpose**: Blog post management and user interactions
- **Database**: MongoDB
- **Features**:
  - Create, publish, and manage blog posts
  - Clap system (like Medium's claps)
  - Bookmark posts
  - View tracking
  - Reading history
  - Trending posts
  - Category-based filtering

### 3. SubscriptionService (Port: 8085)
- **Purpose**: User follows and premium subscriptions
- **Database**: MongoDB
- **Features**:
  - Follow/unfollow users
  - Premium subscription management
  - Subscription tiers

### 4. PaymentService (Port: 8082)
- **Purpose**: Payment processing for premium features
- **Database**: MongoDB
- **Features**:
  - Payment validation
  - Premium content access
  - Subscription billing

## API Endpoints

### Blog Service (Port 8090)

#### Posts Management
- `POST /api/v1/blog/posts` - Create new blog post
- `PUT /api/v1/blog/posts/{postId}/publish` - Publish a draft post
- `GET /api/v1/blog/posts` - Get all published posts (paginated)
- `GET /api/v1/blog/posts/{postId}` - Get specific post
- `GET /api/v1/blog/posts/author/{authorId}` - Get posts by author
- `GET /api/v1/blog/posts/category/{category}` - Get posts by category
- `GET /api/v1/blog/posts/trending` - Get trending posts

#### User Interactions
- `POST /api/v1/blog/posts/{postId}/clap` - Clap on a post
- `POST /api/v1/blog/posts/{postId}/bookmark` - Bookmark a post
- `DELETE /api/v1/blog/posts/{postId}/bookmark` - Remove bookmark
- `POST /api/v1/blog/posts/{postId}/view` - Record post view

#### User Data
- `GET /api/v1/blog/users/{userId}/bookmarks` - Get user's bookmarked posts
- `GET /api/v1/blog/users/{userId}/history` - Get user's reading history

## Data Models

### BlogPost
```java
- postId: String (Primary Key)
- authorId: String
- title: String
- content: String
- excerpt: String
- coverImageUrl: String
- tags: List<String>
- status: String (DRAFT, PUBLISHED, ARCHIVED)
- publishedAt: LocalDateTime
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
- claps: Integer
- views: Integer
- commentsCount: Integer
- readingTime: Integer
- isPremium: Boolean
- category: String
- bookmarkedBy: List<String>
```

### UserInteraction
```java
- interactionId: String (Primary Key)
- userId: String
- postId: String
- isClapped: Boolean
- clapsCount: Integer
- isBookmarked: Boolean
- isRead: Boolean
- lastReadAt: LocalDateTime
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
```

### BlogUser (Enhanced User Model)
```java
- id: Long (Primary Key)
- name: String
- username: String
- email: String
- password: String
- bio: String
- profileImageUrl: String
- coverImageUrl: String
- websiteUrl: String
- twitterHandle: String
- linkedinUrl: String
- followersCount: Integer
- followingCount: Integer
- postsCount: Integer
- totalClaps: Integer
- isVerified: Boolean
- isPremium: Boolean
- createdAt: LocalDateTime
- lastActive: LocalDateTime
```

## Key Features Implemented

### ✅ Blog Post Management
- Create and publish blog posts
- Draft system
- Content categorization
- Tag system

### ✅ User Interactions
- Clap system (Medium-style)
- Bookmark posts
- View tracking
- Reading history

### ✅ Content Discovery
- Trending posts algorithm
- Category-based filtering
- Author-based filtering
- Pagination support

### ✅ User Profiles
- Enhanced user profiles
- Social media integration
- User statistics
- Verification system

### ✅ Premium Features
- Premium content support
- Subscription management
- Payment processing

## Running the Application

### Prerequisites
- Java 11
- Maven
- MySQL (for UserService)
- MongoDB (for BlogService, SubscriptionService, PaymentService)

### Start Services
1. Start MySQL and MongoDB
2. Run each service:
   ```bash
   # UserService
   cd userservice && mvn spring-boot:run
   
   # BlogService
   cd favoriteservice && mvn spring-boot:run
   
   # SubscriptionService
   cd subscriptionservice && mvn spring-boot:run
   
   # PaymentService
   cd paymentservice && mvn spring-boot:run
   ```

### Docker Support
Each service has its own Dockerfile for containerization.

## Database Setup

### MySQL (UserService)
```sql
CREATE DATABASE userdb;
```

### MongoDB (Other Services)
- Database: BlogPlatformDB
- Collections: blog_posts, user_interactions, follows, payments

## Future Enhancements

1. **Comments System** - Add commenting functionality
2. **Search Service** - Full-text search with Elasticsearch
3. **Notification Service** - Real-time notifications
4. **Analytics Service** - Detailed analytics and insights
5. **API Gateway** - Centralized routing and load balancing
6. **Service Discovery** - Eureka/Consul integration
7. **Caching** - Redis integration for performance
8. **File Upload** - Image and file upload service

## Production Considerations

1. **Security**: Implement proper CORS, rate limiting, input validation
2. **Monitoring**: Add Actuator endpoints, Prometheus metrics
3. **Logging**: Centralized logging with ELK stack
4. **Testing**: Comprehensive unit and integration tests
5. **CI/CD**: Automated testing and deployment pipeline
6. **Documentation**: API documentation with Swagger/OpenAPI

This transformation provides a solid foundation for a production-ready blog platform similar to Medium!
