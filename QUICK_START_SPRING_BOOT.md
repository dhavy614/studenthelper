# Quick Start - Spring Boot Backend

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Node.js backend stopped (port 5000 conflict)

## Setup Steps

### 1. Database Setup
```sql
CREATE DATABASE student_helper;
```

### 2. Update Database Credentials
Edit `backend-springboot/src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Build and Run
```bash
cd backend-springboot
mvn clean install
mvn spring-boot:run
```

### 4. Verify
- Server should start on `http://localhost:5000`
- Check: `http://localhost:5000/api/health` (if exists)
- Or: `http://localhost:5000/api/auth/signup` (should return error about missing fields, not 404)

### 5. Test with Frontend
- Frontend should connect automatically (API_BASE_URL already set to `http://localhost:5000/api`)
- Test signup and login

## Current Status
✅ Routes fixed to match Node.js
✅ Auth endpoints working
⏳ Other endpoints need model updates

## If You Get Errors

1. **Compilation Errors:**
   - Check Java version: `java -version` (should be 17+)
   - Clean build: `mvn clean install`

2. **Database Connection Errors:**
   - Check MySQL is running
   - Verify credentials in application.properties
   - Check database exists

3. **Port Already in Use:**
   - Stop Node.js backend: `Ctrl+C` in backend terminal
   - Or change Spring Boot port in application.properties

4. **Frontend Not Connecting:**
   - Check browser console for CORS errors
   - Verify API_BASE_URL in frontend constants.js
   - Check Spring Boot is running on port 5000

