# API Documentation

## Base URL
- Development: `http://localhost:8080`
- Production: `https://api.yourdomain.com`

## Authentication
All authenticated endpoints require JWT token in header:
```
Authorization: Bearer <token>
```

---

## User Service Endpoints

### Register
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "string",
  "email": "string",
  "password": "string"
}

Response: 201 Created
{
  "success": true,
  "data": {
    "token": "jwt-token",
    "user": { ... }
  }
}
```

### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "string",
  "password": "string"
}

Response: 200 OK
{
  "success": true,
  "data": {
    "token": "jwt-token",
    "user": { ... }
  }
}
```

### Get Current User
```http
GET /api/v1/auth/me
Authorization: Bearer <token>

Response: 200 OK
{
  "success": true,
  "data": { user object }
}
```

---

## Blog Service Endpoints

### Create Blog Post
```http
POST /api/v1/blog/posts
Authorization: Bearer <token>
Content-Type: application/json

{
  "authorId": "string",
  "title": "string (5-200 chars)",
  "content": "string (min 50 chars)",
  "excerpt": "string (optional, max 300 chars)",
  "coverImageUrl": "string (optional)",
  "tags": ["string"] (optional),
  "category": "string (optional)",
  "isPremium": boolean (optional),
  "publishImmediately": boolean (optional)
}

Response: 201 Created
{
  "success": true,
  "message": "Blog post created successfully",
  "data": { blog post object }
}
```

### Update Blog Post
```http
PUT /api/v1/blog/posts/{postId}?authorId={authorId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "string (optional)",
  "content": "string (optional)",
  "excerpt": "string (optional)",
  "coverImageUrl": "string (optional)",
  "tags": ["string"] (optional),
  "category": "string (optional)",
  "isPremium": boolean (optional),
  "status": "DRAFT|PUBLISHED|ARCHIVED (optional)"
}

Response: 200 OK
{
  "success": true,
  "message": "Blog post updated successfully",
  "data": { updated blog post }
}
```

### Delete Blog Post
```http
DELETE /api/v1/blog/posts/{postId}?authorId={authorId}
Authorization: Bearer <token>

Response: 200 OK
{
  "success": true,
  "message": "Blog post deleted successfully",
  "data": "postId"
}
```

### Get All Posts (Paginated)
```http
GET /api/v1/blog/posts?page=0&size=10

Response: 200 OK
{
  "content": [ ...posts ],
  "totalElements": number,
  "totalPages": number,
  "number": number,
  "size": number
}
```

### Get Single Post
```http
GET /api/v1/blog/posts/{postId}

Response: 200 OK
{ blog post object }
```

### Get Posts by Author
```http
GET /api/v1/blog/posts/author/{authorId}?page=0&size=10

Response: 200 OK (paginated)
```

### Get Posts by Category
```http
GET /api/v1/blog/posts/category/{category}?page=0&size=10

Response: 200 OK (paginated)
```

### Get Trending Posts
```http
GET /api/v1/blog/posts/trending?limit=10

Response: 200 OK
[ ...trending posts ]
```

### Clap on Post
```http
POST /api/v1/blog/posts/{postId}/clap?userId={userId}&clapsCount=1
Authorization: Bearer <token>

Response: 200 OK
"Clapped successfully"
```

### Bookmark Post
```http
POST /api/v1/blog/posts/{postId}/bookmark?userId={userId}
Authorization: Bearer <token>

Response: 200 OK
"Bookmarked successfully"
```

### Remove Bookmark
```http
DELETE /api/v1/blog/posts/{postId}/bookmark?userId={userId}
Authorization: Bearer <token>

Response: 200 OK
"Bookmark removed successfully"
```

### Record View
```http
POST /api/v1/blog/posts/{postId}/view?userId={userId}
Authorization: Bearer <token>

Response: 200 OK
"View recorded"
```

### Get User Bookmarks
```http
GET /api/v1/blog/users/{userId}/bookmarks
Authorization: Bearer <token>

Response: 200 OK
[ ...bookmarked posts ]
```

### Get Reading History
```http
GET /api/v1/blog/users/{userId}/history
Authorization: Bearer <token>

Response: 200 OK
[ ...user interactions ]
```

---

## Payment Service Endpoints

### Get All Plans
```http
GET /api/v1/payment/plans

Response: 200 OK
{
  "success": true,
  "data": [
    {
      "id": 1,
      "planType": "FREE|BASIC|PREMIUM|PRO",
      "name": "string",
      "description": "string",
      "monthlyPrice": number,
      "yearlyPrice": number,
      "maxPosts": number,
      "premiumContentAccess": boolean,
      "analyticsAccess": boolean,
      "prioritySupport": boolean,
      "customDomain": boolean
    }
  ]
}
```

### Subscribe to Plan
```http
POST /api/v1/payment/subscribe
Authorization: Bearer <token>
Content-Type: application/json

{
  "userId": "string",
  "planType": "FREE|BASIC|PREMIUM|PRO",
  "billingCycle": "MONTHLY|YEARLY",
  "paymentMethodToken": "string (optional)"
}

Response: 201 Created
{
  "success": true,
  "message": "Subscription created successfully",
  "data": { subscription object }
}
```

### Get User Subscription
```http
GET /api/v1/payment/subscription?userId={userId}
Authorization: Bearer <token>

Response: 200 OK
{
  "success": true,
  "data": { subscription object or null }
}
```

### Cancel Subscription
```http
POST /api/v1/payment/subscription/cancel
Authorization: Bearer <token>
Content-Type: application/json

{
  "userId": "string",
  "reason": "string (optional)",
  "cancelImmediately": boolean (optional)
}

Response: 200 OK
{
  "success": true,
  "message": "Subscription cancelled successfully",
  "data": { cancelled subscription }
}
```

### Get Transaction History
```http
GET /api/v1/payment/transactions?userId={userId}&page=0&size=10
Authorization: Bearer <token>

Response: 200 OK (paginated)
{
  "success": true,
  "data": {
    "content": [ ...transactions ],
    "totalElements": number,
    "totalPages": number
  }
}
```

---

## Error Responses

All errors follow this format:
```json
{
  "success": false,
  "message": "Error description",
  "timestamp": "ISO-8601 timestamp"
}
```

### Common HTTP Status Codes
- `200 OK` - Successful GET/PUT/DELETE
- `201 Created` - Successful POST
- `400 Bad Request` - Validation error
- `401 Unauthorized` - Missing/invalid token
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `409 Conflict` - Duplicate resource
- `500 Internal Server Error` - Server error
