# 🔐 **Topic 1: Advanced Security & Authentication**

## 📚 **Complete Implementation Guide**

### **What We've Implemented**

This topic covers comprehensive security implementation with OAuth 2.0, JWT, and Role-Based Access Control (RBAC).

---

## 🏗️ **Architecture Overview**

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   API Gateway   │    │  User Service   │
│   (React)       │◄──►│   (Gateway)     │◄──►│   (Spring)      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   OAuth 2.0     │    │   JWT Tokens    │    │   Redis Cache   │
│   Providers     │    │   (Access/      │    │   (Rate Limit)  │
│   (Google/      │    │    Refresh)     │    │                 │
│    GitHub)      │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

---

## 🔧 **Core Components**

### **1. Enhanced User Model (`BlogUser.java`)**

**What it does:**
- Implements Spring Security's `UserDetails` interface
- Supports OAuth 2.0 provider integration
- Includes role-based access control
- Tracks user activity and profile information

**Key Features:**
```java
// OAuth 2.0 fields
private String oauthProvider; // GOOGLE, GITHUB, LOCAL
private String oauthProviderId;
private Boolean emailVerified;

// Role-based access control
@ManyToMany(fetch = FetchType.EAGER)
private Set<Role> roles = new HashSet<>();

// Business logic methods
public boolean hasRole(RoleName roleName) {
    return roles.stream()
            .anyMatch(role -> role.getName() == roleName);
}
```

**Why this approach:**
- **Single Responsibility**: Each user has one account regardless of login method
- **Flexibility**: Supports both local and OAuth authentication
- **Security**: Implements Spring Security standards
- **Scalability**: Role-based permissions scale with business needs

---

### **2. Role-Based Access Control (`Role.java`, `Permission.java`)**

**What it does:**
- Hierarchical role system (ADMIN > MODERATOR > AUTHOR > USER)
- Granular permissions for fine-grained access control
- Many-to-many relationships between users, roles, and permissions

**Role Hierarchy:**
```java
public enum RoleName {
    ADMIN("Administrator"),      // Full system access
    MODERATOR("Moderator"),      // Content moderation
    AUTHOR("Author"),            // Content creation
    USER("User");               // Basic operations
}
```

**Permission System:**
```java
public enum PermissionName {
    BLOG_READ("Read blog posts"),
    BLOG_WRITE("Create and edit blog posts"),
    BLOG_DELETE("Delete blog posts"),
    USER_ADMIN("Administer user accounts"),
    // ... more permissions
}
```

**Why RBAC:**
- **Security**: Principle of least privilege
- **Maintainability**: Easy to manage user permissions
- **Flexibility**: Can assign multiple roles to users
- **Auditability**: Clear permission tracking

---

### **3. JWT Token Management (`JwtProvider.java`)**

**What it does:**
- Generates secure JWT access and refresh tokens
- Validates token authenticity and expiration
- Extracts user information from tokens
- Supports token refresh mechanism

**Key Features:**
```java
// Generate access token with custom claims
public String generateJwtToken(UserDetails userDetails, Map<String, Object> additionalClaims) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("authorities", userDetails.getAuthorities());
    claims.put("username", userDetails.getUsername());
    claims.putAll(additionalClaims);
    
    return createToken(claims, userDetails.getUsername(), jwtExpiration);
}

// Validate token
public Boolean validateJwtToken(String token, UserDetails userDetails) {
    try {
        final String username = getUsernameFromJwtToken(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    } catch (JwtException | IllegalArgumentException e) {
        return false;
    }
}
```

**Security Features:**
- **HMAC SHA-256** signing algorithm
- **Configurable expiration** times
- **Refresh token** support
- **Claims-based** user information
- **Token blacklisting** ready

---

### **4. OAuth 2.0 Integration (`OAuth2UserService.java`)**

**What it does:**
- Handles OAuth 2.0 authentication with Google and GitHub
- Creates or updates local user accounts
- Synchronizes profile information
- Assigns appropriate roles

**Supported Providers:**
```java
// Google OAuth 2.0
case "google":
    user.setProfileImageUrl((String) attributes.get("picture"));
    break;

// GitHub OAuth 2.0
case "github":
    user.setProfileImageUrl((String) attributes.get("avatar_url"));
    break;
```

**OAuth Flow:**
1. User clicks "Login with Google/GitHub"
2. Redirected to provider's authorization page
3. User grants permissions
4. Provider redirects back with authorization code
5. Backend exchanges code for access token
6. Backend fetches user information
7. Local account created/updated
8. JWT tokens generated and sent to frontend

**Why OAuth 2.0:**
- **User Experience**: Single sign-on (SSO)
- **Security**: No password storage required
- **Trust**: Users trust established providers
- **Reduced Friction**: Faster registration/login

---

### **5. Rate Limiting (`RateLimitingService.java`)**

**What it does:**
- Implements sliding window rate limiting using Redis
- Protects against brute force attacks
- Per-user and per-IP rate limiting
- Configurable limits for different endpoints

**Rate Limiting Strategies:**
```java
// Sliding window implementation
private boolean isAllowed(String key, int limit, int windowSeconds) {
    long currentTime = Instant.now().getEpochSecond();
    long windowStart = currentTime - windowSeconds;
    
    // Remove expired entries
    redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);
    
    // Count current requests in window
    Long currentCount = redisTemplate.opsForZSet().count(key, windowStart, currentTime);
    
    return currentCount == null || currentCount < limit;
}
```

**Rate Limits:**
- **Login**: 5 attempts per 15 minutes
- **Registration**: 3 attempts per hour
- **API Calls**: 100 requests per hour
- **Password Reset**: 3 attempts per hour

**Why Rate Limiting:**
- **Security**: Prevents brute force attacks
- **Fair Usage**: Ensures equitable resource access
- **Performance**: Protects system from overload
- **Cost Control**: Prevents abuse

---

### **6. Security Configuration (`WebSecurityConfig.java`)**

**What it does:**
- Configures Spring Security with OAuth 2.0 and JWT
- Sets up CORS policies
- Defines authorization rules
- Configures security headers

**Authorization Rules:**
```java
.authorizeRequests()
    // Public endpoints
    .antMatchers("/api/v1/auth/**").permitAll()
    .antMatchers("/oauth2/**").permitAll()
    
    // Role-based endpoints
    .antMatchers("/api/v1/admin/**").hasRole("ADMIN")
    .antMatchers("/api/v1/moderator/**").hasAnyRole("ADMIN", "MODERATOR")
    .antMatchers("/api/v1/author/**").hasAnyRole("ADMIN", "MODERATOR", "AUTHOR")
    
    // All other requests require authentication
    .anyRequest().authenticated()
```

**Security Headers:**
- **HSTS**: HTTP Strict Transport Security
- **Content Type Options**: Prevents MIME sniffing
- **Frame Options**: Prevents clickjacking
- **CORS**: Cross-Origin Resource Sharing

---

## 🚀 **How to Use**

### **1. Environment Setup**

Create `.env` file:
```bash
# OAuth 2.0 Credentials
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-client-secret

# JWT Configuration
JWT_SECRET=your-super-secret-jwt-key

# Redis Configuration
REDIS_PASSWORD=your-redis-password
```

### **2. OAuth 2.0 Provider Setup**

**Google OAuth 2.0:**
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create new project or select existing
3. Enable Google+ API
4. Create OAuth 2.0 credentials
5. Add authorized redirect URIs:
   - `http://localhost:8081/login/oauth2/code/google`

**GitHub OAuth 2.0:**
1. Go to [GitHub Developer Settings](https://github.com/settings/developers)
2. Create new OAuth App
3. Set Authorization callback URL:
   - `http://localhost:8081/login/oauth2/code/github`

### **3. Frontend Integration**

**Login with OAuth 2.0:**
```javascript
// Redirect to OAuth provider
const loginWithGoogle = () => {
    window.location.href = 'http://localhost:8081/oauth2/authorization/google';
};

const loginWithGitHub = () => {
    window.location.href = 'http://localhost:8081/oauth2/authorization/github';
};
```

**Handle OAuth Callback:**
```javascript
// Extract tokens from URL parameters
const urlParams = new URLSearchParams(window.location.search);
const accessToken = urlParams.get('access_token');
const refreshToken = urlParams.get('refresh_token');

if (accessToken) {
    // Store tokens
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('refreshToken', refreshToken);
    
    // Redirect to dashboard
    window.location.href = '/dashboard';
}
```

**API Calls with JWT:**
```javascript
const apiCall = async (endpoint, options = {}) => {
    const token = localStorage.getItem('accessToken');
    
    const response = await fetch(`http://localhost:8081${endpoint}`, {
        ...options,
        headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json',
            ...options.headers
        }
    });
    
    if (response.status === 401) {
        // Token expired, try refresh
        await refreshToken();
        return apiCall(endpoint, options);
    }
    
    return response;
};
```

---

## 🧪 **Testing**

### **1. Unit Tests**

```java
@Test
public void testJwtTokenGeneration() {
    BlogUser user = new BlogUser("testuser", "test@example.com", "password");
    user.addRole(new Role(RoleName.USER, "User role"));
    
    String token = jwtProvider.generateJwtToken(user, new HashMap<>());
    assertNotNull(token);
    
    String username = jwtProvider.getUsernameFromJwtToken(token);
    assertEquals("testuser", username);
}

@Test
public void testRateLimiting() {
    String ip = "192.168.1.1";
    
    // First 5 requests should be allowed
    for (int i = 0; i < 5; i++) {
        assertTrue(rateLimitingService.isLoginAllowed(ip, false));
    }
    
    // 6th request should be blocked
    assertFalse(rateLimitingService.isLoginAllowed(ip, false));
}
```

### **2. Integration Tests**

```java
@Test
public void testOAuth2Login() throws Exception {
    mockMvc.perform(get("/oauth2/authorization/google"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("https://accounts.google.com/o/oauth2/auth**"));
}

@Test
public void testJwtAuthentication() throws Exception {
    String token = jwtProvider.generateJwtToken(userDetails, new HashMap<>());
    
    mockMvc.perform(get("/api/v1/auth/me")
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("testuser"));
}
```

---

## 📊 **Monitoring & Metrics**

### **1. Security Metrics**

```java
@Component
public class SecurityMetrics {
    private final Counter loginAttempts;
    private final Counter successfulLogins;
    private final Counter failedLogins;
    private final Counter rateLimitHits;
    
    public SecurityMetrics(MeterRegistry meterRegistry) {
        this.loginAttempts = Counter.builder("security.login.attempts")
            .register(meterRegistry);
        this.successfulLogins = Counter.builder("security.login.successful")
            .register(meterRegistry);
        this.failedLogins = Counter.builder("security.login.failed")
            .register(meterRegistry);
        this.rateLimitHits = Counter.builder("security.rate_limit.hits")
            .register(meterRegistry);
    }
}
```

### **2. Health Checks**

```java
@Component
public class SecurityHealthIndicator implements HealthIndicator {
    @Override
    public Health health() {
        // Check JWT secret configuration
        // Check OAuth provider connectivity
        // Check Redis connectivity
        return Health.up()
            .withDetail("jwt", "configured")
            .withDetail("oauth", "active")
            .withDetail("redis", "connected")
            .build();
    }
}
```

---

## 🔒 **Security Best Practices**

### **1. JWT Security**
- Use strong secret keys (256-bit minimum)
- Implement token expiration
- Use refresh tokens for long-term sessions
- Validate tokens on every request
- Consider token blacklisting for logout

### **2. OAuth 2.0 Security**
- Validate state parameter to prevent CSRF
- Use HTTPS for all OAuth flows
- Implement proper scope validation
- Monitor for suspicious OAuth activities
- Use PKCE for public clients

### **3. Rate Limiting**
- Implement per-user and per-IP limits
- Use sliding window for accuracy
- Monitor rate limit violations
- Implement progressive delays
- Log and alert on abuse patterns

### **4. General Security**
- Use HTTPS everywhere
- Implement proper CORS policies
- Set security headers
- Validate all inputs
- Log security events
- Regular security audits

---

## 🎯 **Next Steps**

This implementation provides a solid foundation for secure authentication. The next topics will build upon this:

1. **Topic 2**: Caching Strategies (Redis integration)
2. **Topic 3**: Event-Driven Architecture (User events)
3. **Topic 4**: Monitoring & Observability (Security metrics)
4. **Topic 5**: Advanced Database Patterns (User data optimization)

Each topic will enhance the security implementation with additional features and best practices.

---

## 📚 **Learning Outcomes**

After implementing this topic, you'll understand:

- **OAuth 2.0**: How to integrate with external providers
- **JWT**: Token-based authentication and authorization
- **RBAC**: Role-based access control systems
- **Rate Limiting**: Protection against abuse
- **Spring Security**: Advanced security configuration
- **Redis**: Caching and rate limiting
- **Security Best Practices**: Production-ready security

This knowledge is essential for building secure, scalable applications in production environments.
