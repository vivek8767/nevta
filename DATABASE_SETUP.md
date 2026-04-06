# Database Setup Instructions

## MySQL Installation & Configuration

### Step 1: Install MySQL

**Windows:**
- Download from: https://dev.mysql.com/downloads/mysql/
- Run installer and follow setup wizard
- Choose "MySQL Server" during installation

**macOS:**
```bash
brew install mysql
```

**Linux (Ubuntu):**
```bash
sudo apt-get update
sudo apt-get install mysql-server
```

### Step 2: Start MySQL Service

**Windows:**
```bash
# MySQL should start automatically after installation
# Check Services: Win + R → services.msc → look for "MySQL80"
```

**macOS:**
```bash
brew services start mysql
```

**Linux:**
```bash
sudo systemctl start mysql
```

### Step 3: Create Database

```bash
# Connect to MySQL
mysql -u root -p

# Enter password (default: empty or set during installation)

# Create database
CREATE DATABASE nevta_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Verify
SHOW DATABASES;

# Exit
exit
```

### Step 4: Verify Connection

```bash
mysql -u root -p -h localhost -D nevta_db
```

---

## Application Configuration

### File: src/main/resources/application.properties

```properties
# ========================================
# Application Configuration
# ========================================

# Application Name
spring.application.name=nevta

# ========================================
# MySQL Database Configuration
# ========================================

# Database URL (Change nevta_db if using different database name)
spring.datasource.url=jdbc:mysql://localhost:3306/nevta_db?useSSL=false&serverTimezone=UTC

# MySQL Username
spring.datasource.username=root

# MySQL Password (Change if you set a password)
spring.datasource.password=root

# MySQL JDBC Driver
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# ========================================
# JPA/Hibernate Configuration
# ========================================

# Hibernate Dialect
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect

# Auto-generate/update database schema
# Options: create, create-drop, update, validate, none
spring.jpa.hibernate.ddl-auto=update

# Show SQL in console
spring.jpa.show-sql=true

# Format SQL output
spring.jpa.properties.hibernate.format_sql=true

# SQL dialect properties
spring.jpa.properties.hibernate.jdbc.batch_size=20
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true

# ========================================
# Server Configuration
# ========================================

# Server Port
server.port=8080

# Context Path
server.servlet.context-path=/

# ========================================
# File Upload Configuration
# ========================================

# Maximum file size
spring.servlet.multipart.max-file-size=10MB

# Maximum request size
spring.servlet.multipart.max-request-size=10MB

# ========================================
# Logging Configuration
# ========================================

# Root logger level
logging.level.root=INFO

# Spring framework logging
logging.level.org.springframework=INFO

# Hibernate logging
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Log pattern
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n

# ========================================
# Actuator Configuration (Optional)
# ========================================

# Enable health endpoint
management.endpoints.web.exposure.include=health,info

# Detailed health information
management.endpoint.health.show-details=always

# ========================================
# Development/Production Profile
# ========================================

# spring.profiles.active=dev
# or
# spring.profiles.active=prod
```

---

## UPI Configuration

### File: src/main/java/com/nevta/dto/PaymentFormDTO.java

```java
// Update these values with your details

private String upiId = "yourname@upi";           // Your UPI ID
private String payeeName = "Your Name";         // Your Name

// Examples:
// private String upiId = "john.doe@okhdfcbank";
// private String upiId = "jane@airtelpaymentsbank";
// private String upiId = "merchant@airtel";
```

**Common UPI Formats:**
```
yourname@upi              (Google Pay)
yourname@okhdfcbank       (HDFC Bank)
yourname@okaxis           (Axis Bank)
yourname@okicici          (ICICI Bank)
yourname@airtelpaymentsbank (Airtel Payments Bank)
```

---

## Alternative Configurations

### Using Environment Variables

**Windows (PowerShell):**
```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/nevta_db"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="mypassword"
$env:SERVER_PORT="8080"
```

**Linux/macOS:**
```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/nevta_db
export SPRING_DATASOURCE_USERNAME=root
export SPRING_DATASOURCE_PASSWORD=mypassword
export SERVER_PORT=8080
```

### Using application-prod.properties

**File:** `src/main/resources/application-prod.properties`

```properties
# Production configuration
spring.datasource.url=jdbc:mysql://prod-server:3306/nevta_db
spring.datasource.username=prod_user
spring.datasource.password=secure_password

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

logging.level.root=WARN
```

**Run with production profile:**
```bash
java -Dspring.profiles.active=prod -jar nevta-0.0.1-SNAPSHOT.jar
```

---

## MySQL Connection Issues

### Issue: Can't connect to MySQL server

**Cause:** MySQL service not running

**Solution:**
```bash
# Check if MySQL is running
mysql --version

# Windows: Check Services
# Win + R → services.msc → look for MySQL service

# Start MySQL service:
# Windows: net start MySQL80
# macOS: brew services start mysql
# Linux: sudo systemctl start mysql
```

### Issue: Access denied for user 'root'

**Cause:** Wrong password or user doesn't exist

**Solution:**
```bash
# Reset MySQL root password (Windows)
mysqld --skip-grant-tables
mysql> FLUSH PRIVILEGES;
mysql> SET PASSWORD FOR 'root'@'localhost' = PASSWORD('newpassword');

# Or simply use empty password
mysql -u root -h localhost (no -p flag)
```

### Issue: Unknown database 'nevta_db'

**Cause:** Database not created

**Solution:**
```bash
mysql -u root -p
CREATE DATABASE nevta_db;
exit
```

---

## Database Verification

### Check Database Status

```bash
# Connect to MySQL
mysql -u root -p

# Show all databases
SHOW DATABASES;

# Use nevta_db
USE nevta_db;

# Show tables
SHOW TABLES;

# Describe payment_forms table
DESCRIBE payment_forms;

# Count records
SELECT COUNT(*) FROM payment_forms;

# View sample data
SELECT * FROM payment_forms LIMIT 5;

# Exit
exit
```

### SQL Queries for Testing

```sql
-- Check if table exists
USE nevta_db;
SHOW TABLES;

-- View table structure
DESCRIBE payment_forms;

-- Count all forms
SELECT COUNT(*) as total_forms FROM payment_forms;

-- Calculate total amount
SELECT SUM(amount) as total_amount FROM payment_forms;

-- Get forms by date
SELECT * FROM payment_forms WHERE date = '2024-01-15';

-- Get unique names
SELECT DISTINCT name FROM payment_forms;

-- Export to CSV (from command line)
mysql -u root -p nevta_db -e "SELECT * FROM payment_forms" > export.csv
```

---

## Performance Optimization

### MySQL Configuration Optimization

**File:** `my.ini` (Windows) or `my.cnf` (Linux/macOS)

```ini
[mysqld]
# Max connections
max_connections=1000

# Buffer pool size (50-80% of available RAM)
innodb_buffer_pool_size=1G

# Cache size
query_cache_size=32M

# Thread cache
thread_cache_size=100

# Slow query log (for debugging)
slow_query_log=1
long_query_time=2
```

---

## Backup & Restore

### Backup Database

```bash
# Backup entire database
mysqldump -u root -p nevta_db > backup_nevta_db.sql

# Backup with date
mysqldump -u root -p nevta_db > backup_nevta_db_$(date +%Y%m%d).sql
```

### Restore Database

```bash
# Restore from backup
mysql -u root -p nevta_db < backup_nevta_db.sql

# Create new database and restore
mysql -u root -p < full_backup.sql
```

---

## Docker Setup (Optional)

**Dockerfile for MySQL:**

```dockerfile
FROM mysql:8.0

ENV MYSQL_ROOT_PASSWORD=root
ENV MYSQL_DATABASE=nevta_db

EXPOSE 3306
```

**Docker Compose:**

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: nevta_db
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  app:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - mysql
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/nevta_db
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root

volumes:
  mysql_data:
```

**Run with Docker Compose:**

```bash
docker-compose up
```

---

## Development vs Production

### Development Settings
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
logging.level.root=DEBUG
```

### Production Settings
```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false
logging.level.root=WARN
```

---

## Monitoring & Maintenance

### Check Database Size

```sql
SELECT 
    TABLE_NAME,
    ROUND(((data_length + index_length) / 1024 / 1024), 2) AS size_mb
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_SCHEMA = 'nevta_db';
```

### Optimize Tables

```sql
OPTIMIZE TABLE payment_forms;
```

### Check Slow Queries

```sql
-- Enable slow query log
SET GLOBAL slow_query_log = 'ON';
SET GLOBAL long_query_time = 2;

-- View slow queries
SHOW VARIABLES LIKE 'slow_query%';
```

---

## Quick Reference

| Task | Command |
|------|---------|
| Connect to MySQL | `mysql -u root -p` |
| Create database | `CREATE DATABASE nevta_db;` |
| Use database | `USE nevta_db;` |
| Show tables | `SHOW TABLES;` |
| Describe table | `DESCRIBE payment_forms;` |
| Count records | `SELECT COUNT(*) FROM payment_forms;` |
| Backup database | `mysqldump -u root -p nevta_db > backup.sql` |
| Restore database | `mysql -u root -p nevta_db < backup.sql` |
| Reset password | `mysqld --skip-grant-tables` |

---

**Database configuration complete! The application will auto-create the necessary tables on first run.**

