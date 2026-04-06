# 🚀 Quick Start Guide - Nevta Payment Form

## Prerequisites Check
- ✅ Java 17+ installed
- ✅ Maven 3.6+ installed
- ✅ MySQL 8.0+ installed and running
- ✅ Modern web browser

## Step-by-Step Setup (5 minutes)

### 1. MySQL Database Setup

```bash
# Start MySQL
mysql -u root -p

# Create database
CREATE DATABASE nevta_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Exit MySQL
exit
```

### 2. Configuration Updates

**File:** `src/main/resources/application.properties`

```properties
# Update these credentials to match your MySQL setup
spring.datasource.username=root
spring.datasource.password=root
```

**File:** `src/main/java/com/nevta/dto/PaymentFormDTO.java`

```java
// Update with your UPI ID
private String upiId = "yourname@bankname";
private String payeeName = "Your Name";
```

### 3. Build & Run

**Option A: Using Maven Wrapper (Recommended for Windows)**
```bash
cd C:\gavNevta\nevta
./mvnw.cmd spring-boot:run
```

**Option B: Using Maven**
```bash
cd C:\gavNevta\nevta
mvn spring-boot:run
```

### 4. Access Application

- **Payment Form:** http://localhost:8080/
- **Dashboard:** http://localhost:8080/dashboard

## What's Included

### 📱 Frontend
- ✅ Responsive HTML5 form
- ✅ Bootstrap 5 styling with custom CSS
- ✅ Real-time validation
- ✅ UPI QR code generation (QRCode.js)
- ✅ Mobile-optimized responsive design

### 🔧 Backend
- ✅ Spring Boot REST API
- ✅ JPA/Hibernate ORM
- ✅ MySQL database integration
- ✅ Apache POI Excel export
- ✅ Error handling & validation

### 📊 Database
- ✅ Auto-schema creation
- ✅ Payment forms table
- ✅ Audit timestamps

### 📋 Features
- ✅ Form submission with validation
- ✅ UPI payment QR code generation
- ✅ Excel export (.xlsx)
- ✅ Dashboard with statistics
- ✅ Data pagination
- ✅ CRUD operations

## Form Fields

| Field | Type | Required | Validation |
|-------|------|----------|-----------|
| Date | Date Picker | Yes | Auto-filled with today |
| Name | Text | Yes | - |
| Amount | Number | Yes | Must be > 0 |
| Address | Textarea | Yes | - |
| Mobile Number | Text | Yes | Exactly 10 digits |
| Relation | Dropdown | Yes | Predefined options |
| Additional Amount | Number | No | Must be > 0 if filled |
| Sr No | Auto | - | Auto-generated |

## API Endpoints

```
POST   /api/payment-forms/save              - Save new form
GET    /api/payment-forms                   - Get all forms
GET    /api/payment-forms/{id}              - Get form by ID
PUT    /api/payment-forms/{id}              - Update form
DELETE /api/payment-forms/{id}              - Delete form
GET    /api/payment-forms/download/excel    - Download Excel
POST   /api/payment-forms/generate-upi      - Generate UPI URL
```

## File Structure

```
src/
├── main/java/com/nevta/
│   ├── NevtaApplication.java
│   ├── controller/
│   │   ├── PaymentFormController.java
│   │   └── PageController.java
│   ├── service/
│   │   ├── PaymentFormService.java
│   │   └── ExcelExportService.java
│   ├── entity/
│   │   └── PaymentForm.java
│   ├── repository/
│   │   └── PaymentFormRepository.java
│   └── dto/
│       └── PaymentFormDTO.java
├── resources/
│   ├── application.properties
│   ├── templates/
│   │   ├── index.html
│   │   └── dashboard.html
│   └── static/
│       ├── css/style.css
│       └── js/
│           ├── form.js
│           └── dashboard.js
└── test/
    └── NevtaApplicationTests.java
```

## Troubleshooting

### Port Already in Use
```properties
# Change in application.properties
server.port=8081
```

### MySQL Connection Failed
```bash
# Check MySQL is running
mysql -u root -p

# Verify credentials in application.properties
```

### Build Fails
```bash
# Clean and rebuild
mvn clean package

# Check Java version
java -version  # Should be 17+

# Check Maven version
mvn -version   # Should be 3.6+
```

## Default Credentials

```
MySQL:
  Host: localhost
  Port: 3306
  Database: nevta_db
  Username: root
  Password: root

Spring Boot:
  Port: 8080
  Context Path: /
```

## Important Notes

1. **Change Default Credentials** for production use
2. **Update UPI ID** to your actual UPI handle
3. **MySQL must be running** before starting the application
4. **Database will auto-create** on first run
5. **Check console logs** for any errors

## Browser Compatibility

✅ Chrome 90+
✅ Firefox 88+
✅ Safari 14+
✅ Edge 90+
✅ Mobile browsers (iOS Safari, Chrome Mobile)

## Performance Tips

- Use Chrome DevTools for debugging
- Check network tab for API calls
- Review MySQL logs for queries
- Monitor Maven build output

## Next Steps

1. ✅ Start the application
2. ✅ Navigate to home page
3. ✅ Fill and submit a test form
4. ✅ Check the dashboard
5. ✅ Download Excel export
6. ✅ Explore API endpoints

## Support & Documentation

- **Full Documentation:** See README_SETUP.md
- **API Reference:** Included in README_SETUP.md
- **Troubleshooting:** README_SETUP.md section

## Commands Reference

```bash
# Build project
mvn clean package

# Run application
mvn spring-boot:run

# Run tests
mvn test

# Skip tests during build
mvn clean package -DskipTests

# View dependencies
mvn dependency:tree

# Check for updates
mvn versions:display-dependency-updates
```

---

**🎉 You're all set! Start the application and explore the payment form system.**

For more details, see **README_SETUP.md**

