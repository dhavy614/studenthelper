# Spring Boot Backend Migration Guide

## ✅ Conversion Completed

Node.js/Express backend has been converted to **Spring Boot 3.2** with **SQL Database** (MySQL/PostgreSQL).

### What's Been Created

#### Project Structure
```
backend-springboot/
├── pom.xml (Maven dependencies)
├── Dockerfile (Docker configuration)
├── src/main/
│   ├── java/com/studenthelper/
│   │   ├── StudentHelperApplication.java (Main entry point)
│   │   ├── model/ (JPA Entities)
│   │   │   ├── User.java
│   │   │   ├── PG.java
│   │   │   ├── Hostel.java
│   │   │   ├── Item.java
│   │   │   └── Message.java
│   │   ├── repository/ (Data Access Layer)
│   │   │   ├── UserRepository.java
│   │   │   ├── PGRepository.java
│   │   │   ├── HostelRepository.java
│   │   │   ├── ItemRepository.java
│   │   │   └── MessageRepository.java
│   │   ├── service/ (Business Logic)
│   │   │   └── UserService.java (partially implemented)
│   │   ├── controller/ (REST Endpoints)
│   │   │   └── AuthController.java (signup, login)
│   │   ├── security/ (JWT & Spring Security)
│   │   │   ├── JwtTokenProvider.java
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   ├── JwtAuthenticationEntryPoint.java
│   │   │   ├── CustomUserDetailsService.java
│   │   │   └── SecurityConfig.java
│   │   └── dto/ (Data Transfer Objects)
│   │       ├── LoginRequest.java
│   │       ├── SignupRequest.java
│   │       └── JwtResponse.java
│   └── resources/
│       ├── application-dev.yml (Development config)
│       └── application-prod.yml (Production config)
```

---

## 🔧 Setup Instructions

### Step 1: Install Java 17
```bash
# Download from: https://adoptium.net/
# Or use SDKMAN: sdk install java 17
java -version  # Should show 17.x.x
```

### Step 2: Install Maven
```bash
# Download from: https://maven.apache.org/
mvn --version  # Should show 3.9.x
```

### Step 3: Setup Database

#### Option A: MySQL (Recommended for local development)
```sql
CREATE DATABASE student_helper;
CREATE USER 'student_helper'@'localhost' IDENTIFIED BY 'password123';
GRANT ALL PRIVILEGES ON student_helper.* TO 'student_helper'@'localhost';
FLUSH PRIVILEGES;
```

Update `application-dev.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_helper
    username: student_helper
    password: password123
```

#### Option B: PostgreSQL (Recommended for production/Render)
```sql
CREATE DATABASE student_helper;
CREATE USER student_helper WITH PASSWORD 'password123';
GRANT ALL PRIVILEGES ON DATABASE student_helper TO student_helper;
```

Update `application-prod.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/student_helper
    username: student_helper
    password: password123
```

### Step 4: Create Environment Variables

Create `.env` file in `backend-springboot/`:
```env
# Database Configuration
DATABASE_URL=jdbc:mysql://localhost:3306/student_helper
DB_USERNAME=student_helper
DB_PASSWORD=password123

# JWT & Security
JWT_SECRET=84c140116955ab2d811eb04268e559570edbd5bdda1bba48b72c66df2db4cbb7f04061434e77aaefc451362adef12992fba7afa09848ec8fee12772627c558b2

# Cloudinary
CLOUDINARY_CLOUD_NAME=du2q7sfps
CLOUDINARY_API_KEY=355375538348748
CLOUDINARY_API_SECRET=-p9Bc__Ci8rW43vlPDdkLZzIq6U

# Application
PORT=5000
FRONTEND_URL=http://localhost:3000
```

### Step 5: Build and Run Locally

```bash
cd backend-springboot

# Clean and build
mvn clean package

# Run with development profile
mvn spring-boot:run -Dspring-boot.run.arguments='--spring.profiles.active=dev'

# Or directly run JAR
java -jar target/student-helper-api-1.0.0.jar
```

Server will be available at: `http://localhost:5000/api`

---

## 🔌 API Endpoints (Implemented)

### Authentication
```
POST /api/auth/signup
  {
    "email": "user@example.com",
    "password": "password",
    "fullName": "John Doe",
    "role": "STUDENT",
    "collegeName": "IIT Delhi"
  }

POST /api/auth/login
  {
    "email": "user@example.com",
    "password": "password"
  }
  
  Response:
  {
    "token": "eyJhbGc...",
    "id": 1,
    "email": "user@example.com",
    "role": "STUDENT",
    "fullName": "John Doe"
  }
```

---

## 📝 Still Need to Complete

### Controllers (Need Implementation)
- [ ] PGController (CRUD for PGs)
- [ ] HostelController (CRUD for hostels)
- [ ] ItemController (Marketplace functionality)
- [ ] MessageController (Chat system)
- [ ] UserController (User profile management)

### Services (Need Implementation)
- [ ] PGService
- [ ] HostelService
- [ ] ItemService
- [ ] MessageService
- [ ] CloudinaryService (Image uploads)
- [ ] DistanceService (Google Maps integration)

### Additional Features
- [ ] WebSocket configuration for real-time chat
- [ ] Cloudinary image upload integration
- [ ] Google Maps distance calculation
- [ ] File upload handling
- [ ] Input validation and error handling
- [ ] Pagination for list endpoints
- [ ] Search and filter functionality
- [ ] Unit tests

---

## 🐳 Docker Deployment

### Build Docker Image
```bash
cd backend-springboot
docker build -t student-helper-api:latest .
```

### Run Docker Container (Local)
```bash
docker run -e SPRING_DATASOURCE_URL="jdbc:mysql://host.docker.internal:3306/student_helper" \
  -e SPRING_DATASOURCE_USERNAME="student_helper" \
  -e SPRING_DATASOURCE_PASSWORD="password123" \
  -e JWT_SECRET="your_secret" \
  -e CLOUDINARY_CLOUD_NAME="your_cloud_name" \
  -e CLOUDINARY_API_KEY="your_api_key" \
  -e CLOUDINARY_API_SECRET="your_api_secret" \
  -p 5000:5000 \
  student-helper-api:latest
```

---

## 🚀 Deploy to Render

### 1. Push to GitHub
```bash
git add .
git commit -m "Spring Boot conversion with SQL"
git push origin main
```

### 2. Create on Render
1. Go to https://render.com/
2. Create new Web Service
3. Connect GitHub repository (backend-springboot folder)
4. Configure:
   - **Name**: student-helper-api
   - **Region**: Singapore (or closest)
   - **Root Directory**: backend-springboot
   - **Runtime**: Docker
   - **Instance Type**: Free

### 3. Add Environment Variables
```
SPRING_PROFILES_ACTIVE=prod
DATABASE_URL=postgresql://user:pass@db-host:5432/student_helper
DB_USERNAME=username
DB_PASSWORD=password
JWT_SECRET=your_secret
CLOUDINARY_CLOUD_NAME=your_cloud
CLOUDINARY_API_KEY=your_key
CLOUDINARY_API_SECRET=your_secret
FRONTEND_URL=https://your-app.vercel.app
```

### 4. Deploy
1. Click "Create Web Service"
2. Wait 10-15 minutes for build and deployment
3. Access at: `https://student-helper-api.onrender.com/api`

---

## 📊 Database Schema

All tables are automatically created by Hibernate (JPA) when the application starts.

### Tables Created:
- `users` - User accounts with roles
- `pgs` - PG listings
- `pg_images` - PG images
- `hostels` - Hostel listings
- `hostel_images` - Hostel images
- `items` - Marketplace items
- `messages` - Chat messages

---

## 🔐 Security Features

✅ **Spring Security** - Role-based access control  
✅ **JWT Authentication** - Stateless token-based auth  
✅ **Password Hashing** - BCrypt encryption  
✅ **CORS Protection** - Configured for frontend origins  
✅ **SQL Injection Prevention** - JPA parameterized queries  

---

## 🐛 Troubleshooting

### Issue: Maven build fails
```bash
# Clear Maven cache
rm -rf ~/.m2/repository
mvn clean install
```

### Issue: Database connection error
```bash
# Check MySQL/PostgreSQL is running
# Verify credentials in application-dev.yml
# Check firewall allows connection
```

### Issue: Port 5000 already in use
```bash
# Change port in application.yml
server:
  port: 5001
```

---

## 📚 References

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Spring Security](https://spring.io/projects/spring-security)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [JWT with Spring Security](https://www.baeldung.com/spring-security-oauth-jwt)
- [Building REST APIs with Spring](https://spring.io/guides/tutorials/rest/)

---

## ⏭️ Next Steps

1. **Implement remaining controllers** for PG, Hostel, Item, Message
2. **Add services** with business logic
3. **Integrate Cloudinary** for image uploads
4. **Integrate Google Maps** for distance calculation
5. **Setup WebSocket** for real-time chat
6. **Write unit tests** for all endpoints
7. **Deploy to Render** with PostgreSQL
8. **Update frontend** API endpoints to use Spring Boot

---

**Total Conversion Time**: Completed ✅  
**Ready to Implement Additional Features**: Yes ✅  
**Ready for Production**: After completing all services ⏳

