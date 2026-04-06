# 🆘 Troubleshooting Guide

## Common Issues & Solutions

---

## 🗄️ Database Issues

### 1. MySQL Connection Error
**Error:** `Can't connect to MySQL server on 'localhost:3306'`

**Causes:**
- MySQL service not running
- Wrong host/port
- Firewall blocking connection
- MySQL not installed

**Solutions:**

**Windows:**
```bash
# Check if MySQL service is running
sc query MySQL80

# Start MySQL service
net start MySQL80

# Or check Services
# Win + R → services.msc → look for MySQL80
```

**macOS:**
```bash
# Check if running
brew services list

# Start MySQL
brew services start mysql

# Or manually start
mysql.server start
```

**Linux:**
```bash
# Check status
sudo systemctl status mysql

# Start service
sudo systemctl start mysql
```

---

### 2. Access Denied Error
**Error:** `Access denied for user 'root'@'localhost'`

**Causes:**
- Wrong password
- User doesn't exist
- Permissions issue

**Solutions:**
```bash
# Test connection with correct password
mysql -u root -p

# If correct password doesn't work, reset it
# Windows:
mysqld --skip-grant-tables
mysql> FLUSH PRIVILEGES;
mysql> SET PASSWORD FOR 'root'@'localhost' = PASSWORD('newpass');

# Or try empty password
mysql -u root -h localhost
```

---

### 3. Database Doesn't Exist
**Error:** `Unknown database 'nevta_db'`

**Causes:**
- Database not created
- Wrong database name
- Using wrong credentials

**Solutions:**
```bash
# Connect to MySQL
mysql -u root -p

# Create database
CREATE DATABASE nevta_db;

# Verify
SHOW DATABASES;

# Exit
exit
```

---

### 4. Connection Timeout
**Error:** `Connection timeout after 30000ms`

**Causes:**
- MySQL not running
- Network connectivity issue
- Firewall blocking
- Wrong configuration

**Solutions:**
```properties
# Check connection string in application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/nevta_db?useSSL=false&serverTimezone=UTC

# Increase timeout if needed
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.maximum-pool-size=5
```

---

## 🚀 Application Startup Issues

### 5. Application Won't Start
**Error:** `Application failed to start`

**Causes:**
- Port already in use
- Database not running
- Dependency issues
- Configuration errors

**Solutions:**

**Port in use:**
```properties
# Change port in application.properties
server.port=8081
```

**Database not running:**
```bash
# Start MySQL first (see issue #1)
mysql -u root -p
```

**Dependency issues:**
```bash
# Clean build
mvn clean package

# Clear Maven cache
rm -rf ~/.m2/repository
mvn clean package
```

---

### 6. Port 8080 Already in Use
**Error:** `Address already in use: bind`

**Causes:**
- Another application using port 8080
- Previous Spring Boot instance still running
- Port restriction

**Solutions:**

**Windows:**
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill process (replace PID with actual ID)
taskkill /PID <PID> /F

# Or change port in application.properties
server.port=8081
```

**macOS/Linux:**
```bash
# Find process using port 8080
lsof -i :8080

# Kill process
kill -9 <PID>

# Or change port
server.port=8081
```

---

### 7. Lombok Not Working
**Error:** `Cannot find symbol: method getXXX()`

**Causes:**
- Annotation processor not configured
- IDE not recognizing Lombok
- Build cache issue

**Solutions:**
```bash
# Clean rebuild
mvn clean compile

# Force IDE refresh
# IDE → File → Invalidate Caches → Restart

# Reinstall Lombok processor
mvn clean install

# Check pom.xml has annotation processor configured
```

---

## 🌐 Frontend Issues

### 8. QR Code Not Displaying
**Error:** QR section appears but no image

**Causes:**
- QRCode.js not loaded
- Amount is invalid
- JavaScript error

**Solutions:**
1. **Check browser console** (F12 → Console)
2. **Verify QRCode.js CDN** is accessible
3. **Check amount** is valid (> 0)
4. **Check JavaScript errors**

```html
<!-- Ensure QRCode.js is loaded -->
<script src="https://cdnjs.cloudflare.com/ajax/libs/qrcodejs/1.0.0/qrcode.min.js"></script>
```

---

### 9. Form Submission Not Working
**Error:** Form doesn't submit or no response

**Causes:**
- Backend not running
- API endpoint not responding
- Validation errors
- Network issue

**Solutions:**
1. **Check backend running:** http://localhost:8080/api/payment-forms
2. **Check browser console** (F12 → Console)
3. **Check Network tab** for failed requests
4. **Verify form validation** passes

```javascript
// Add logging to form.js
console.log('Submitting form:', formData);

// Check API response
fetch('/api/payment-forms/save')
    .then(r => r.json())
    .then(d => console.log('Response:', d))
```

---

### 10. Page Styling Broken
**Error:** Page looks unstyled/broken

**Causes:**
- CSS file not loading
- Bootstrap CDN issue
- Caching problem

**Solutions:**
```html
<!-- Verify CSS loaded correctly -->
<link href="/css/style.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">

<!-- Clear browser cache -->
<!-- Ctrl+F5 or Cmd+Shift+R -->
```

---

### 11. Mobile Responsiveness Issues
**Error:** Layout broken on mobile

**Causes:**
- Meta viewport missing
- CSS media queries not working
- JavaScript errors on mobile
- Touch event issues

**Solutions:**
```html
<!-- Ensure viewport meta tag exists -->
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<!-- Test on actual device or emulator -->
<!-- Chrome DevTools → Toggle device toolbar (F12 → Ctrl+Shift+M) -->
```

---

## 🔌 API Issues

### 12. API Returns 400 Bad Request
**Error:** `400 Bad Request`

**Causes:**
- Invalid JSON
- Missing required fields
- Invalid field values
- Wrong data types

**Solutions:**
```json
// Check request format
{
    "date": "2024-01-15",        // Required
    "name": "John Doe",          // Required
    "amount": 500.00,            // Required, must be > 0
    "address": "123 Main",       // Required
    "mobileNumber": "9876543210" // Required, exactly 10 digits
}

// Check validation errors in response
{
    "message": "Mobile number must be 10 digits",
    "error": "Error"
}
```

---

### 13. API Returns 404 Not Found
**Error:** `404 Not Found`

**Causes:**
- Wrong endpoint URL
- Wrong request method
- Resource doesn't exist
- Context path issue

**Solutions:**
```bash
# Verify endpoint URLs
http://localhost:8080/api/payment-forms       # GET all
http://localhost:8080/api/payment-forms/save  # POST
http://localhost:8080/api/payment-forms/1     # GET one

# Check logs for 404 errors
# Look for "No mapping found"
```

---

### 14. API Returns 500 Server Error
**Error:** `500 Internal Server Error`

**Causes:**
- Database error
- Null pointer exception
- Unhandled exception
- Configuration issue

**Solutions:**
1. **Check console logs** for stack trace
2. **Check database connection** is working
3. **Verify Spring Boot started** without errors
4. **Check application.properties** for typos

```bash
# Restart application with verbose logging
mvn spring-boot:run -Dlogging.level.root=DEBUG
```

---

## 📊 Excel Export Issues

### 15. Excel Download Not Working
**Error:** Download fails or file corrupted

**Causes:**
- POI library not loading
- File I/O error
- Memory issue
- Corrupted data

**Solutions:**
```bash
# Ensure Apache POI is installed
mvn dependency:resolve | grep poi

# Check disk space
# Windows: dir C:\
# Linux: df -h

# Try smaller dataset first
# Check for NaN or null values in data
```

---

### 16. Excel File Corrupted
**Error:** "Excel cannot open file" or corrupted file

**Causes:**
- Incomplete write
- Memory overflow
- Charset encoding issue
- Temporary file deletion

**Solutions:**
```java
// Ensure proper closure in ExcelExportService
ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
try {
    workbook.write(outputStream);
} finally {
    workbook.close();
}
return outputStream.toByteArray();

// Check for large datasets
// Use pagination or streaming for large exports
```

---

## 🔧 Build Issues

### 17. Maven Build Fails
**Error:** `BUILD FAILURE` or compilation errors

**Causes:**
- Dependency conflicts
- Java version mismatch
- Compilation errors
- Network issue

**Solutions:**
```bash
# Clean build
mvn clean package

# Show dependency tree
mvn dependency:tree

# Check for conflicts
mvn dependency:tree -Dverbose

# Update dependencies
mvn versions:display-dependency-updates

# Skip tests if blocking
mvn clean package -DskipTests
```

---

### 18. Java Version Mismatch
**Error:** `java.lang.UnsupportedClassVersionError`

**Causes:**
- Running with Java 8 or 11 (need 17+)
- JAVA_HOME pointing to wrong version
- IDE using wrong JDK

**Solutions:**
```bash
# Check Java version
java -version

# Should show: openjdk version "17.0.x" or similar

# Set JAVA_HOME (Windows)
set JAVA_HOME=C:\Program Files\Java\jdk-17

# Or (Linux/macOS)
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17/Contents/Home

# Verify in IDE
# IDE → Project Settings → Project SDK → Ensure Java 17
```

---

### 19. Dependency Download Fails
**Error:** `Could not find artifact`

**Causes:**
- Network issue
- Repository unavailable
- Wrong dependency version
- Maven cache corrupted

**Solutions:**
```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Try build again
mvn clean package

# Force update dependencies
mvn clean package -U

# Check internet connection
ping maven.apache.org
```

---

## 📱 Mobile Issues

### 20. Mobile Form Not Responsive
**Error:** Form not adapting to screen size

**Causes:**
- Viewport meta tag missing
- Bootstrap not loading
- CSS media queries failing
- JavaScript errors

**Solutions:**
```html
<!-- Verify meta tag exists -->
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<!-- Test with Chrome DevTools -->
<!-- F12 → Toggle device toolbar (Ctrl+Shift+M) -->

<!-- Check Bootstrap is loaded on mobile -->
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
```

---

## 🔐 Security Issues

### 21. CORS Error
**Error:** `No 'Access-Control-Allow-Origin' header`

**Causes:**
- CORS not enabled
- Wrong origin
- Preflight request failing

**Solutions:**
```java
// CORS already enabled in PaymentFormController
@CrossOrigin(origins = "*", maxAge = 3600)
public class PaymentFormController {
    // Already configured
}

// If still failing, check browser console
// Verify API URL matches
```

---

## 🐛 Debugging Tips

### General Debugging Approach

1. **Check Browser Console** (F12)
   - Look for JavaScript errors
   - Check Network tab for failed requests
   - Review API responses

2. **Check Server Logs**
   - Spring Boot console output
   - Look for stack traces
   - Check for ERROR level logs

3. **Check Database**
   ```bash
   mysql -u root -p nevta_db
   SELECT * FROM payment_forms LIMIT 5;
   ```

4. **Use Network Inspection**
   - Browser DevTools → Network tab
   - Check request headers
   - Check response data

5. **Enable Debug Logging**
   ```properties
   logging.level.root=DEBUG
   logging.level.org.springframework=DEBUG
   logging.level.org.hibernate=DEBUG
   ```

---

## 📞 Getting Help

### Information to Provide When Seeking Help

1. **Error message** (exact text)
2. **Stack trace** (if available)
3. **Steps to reproduce**
4. **Environment details:**
   - Java version
   - Maven version
   - MySQL version
   - Operating system
5. **Console output** (full logs)
6. **Screenshots** (if visual issue)

---

## 🆘 Emergency Procedures

### Database Crashed - Full Recovery

```bash
# 1. Backup current data
mysqldump -u root -p nevta_db > emergency_backup.sql

# 2. Drop corrupted database
mysql -u root -p
DROP DATABASE nevta_db;
exit

# 3. Recreate database
mysql -u root -p
CREATE DATABASE nevta_db;
exit

# 4. Restart application
# Application will auto-create tables

# 5. Restore data if needed
mysql -u root -p nevta_db < emergency_backup.sql
```

### Application Hangs - Force Stop

```bash
# Windows
tasklist /fi "imagename eq java.exe"
taskkill /IM java.exe /F

# macOS/Linux
ps aux | grep java
kill -9 <PID>

# Then restart
mvn spring-boot:run
```

---

## 📚 Useful Commands

```bash
# Build and run
mvn clean package
java -jar target/nevta-0.0.1-SNAPSHOT.jar

# Run with debug logging
mvn spring-boot:run -Dlogging.level.root=DEBUG

# Skip tests
mvn clean package -DskipTests

# View dependency tree
mvn dependency:tree

# Generate project info
mvn site

# Check for security vulnerabilities
mvn org.owasp:dependency-check-maven:check

# Check for outdated dependencies
mvn versions:display-dependency-updates
```

---

## ✅ Verification Checklist

Before considering an issue "resolved", verify:

- [ ] Application starts without errors
- [ ] Database connection successful
- [ ] Can submit form
- [ ] Data saved to database
- [ ] Can view dashboard
- [ ] Can download Excel
- [ ] QR code generates correctly
- [ ] Mobile view works
- [ ] No console errors (F12)
- [ ] No server errors in logs

---

## 📖 Additional Resources

- **Spring Boot Docs:** https://spring.io/projects/spring-boot
- **MySQL Docs:** https://dev.mysql.com/doc/
- **Bootstrap Docs:** https://getbootstrap.com/docs
- **Maven Docs:** https://maven.apache.org/guides/
- **Apache POI:** https://poi.apache.org/
- **Hibernate Docs:** https://hibernate.org/orm/

---

**If you still have issues after trying these solutions, check the logs carefully and search for the specific error message online.**

*Last Updated: March 31, 2026*

