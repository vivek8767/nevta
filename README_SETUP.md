# Nevta Payment Form Application

A fully responsive web form application with Spring Boot backend, MySQL database, and Excel export functionality. This application handles payment form submissions with UPI QR code generation and dynamic data management.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Database Configuration](#database-configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Project Structure](#project-structure)
- [Usage Guide](#usage-guide)
- [Customization](#customization)
- [Troubleshooting](#troubleshooting)

## Features

### Frontend Features
✅ **Responsive Design** - Works seamlessly on mobile, tablet, laptop, and desktop
✅ **Form Validation** - Real-time validation for all required fields
✅ **Mobile Number Validation** - Enforces 10-digit validation
✅ **UPI QR Code Generation** - Dynamic QR code based on entered amount
✅ **Interactive UI** - Modern, clean design with smooth animations
✅ **Bootstrap Styling** - Professional UI with Bootstrap 5
✅ **Print & Download** - Print forms or download as Excel

### Backend Features
✅ **REST APIs** - Full CRUD operations for payment forms
✅ **JPA/Hibernate** - ORM for database operations
✅ **Apache POI** - Excel export functionality
✅ **Error Handling** - Comprehensive error handling and validation
✅ **Pagination** - Dashboard with pagination support
✅ **Statistics** - Real-time data analytics on dashboard
✅ **CORS Support** - Cross-origin requests enabled

### Database Features
✅ **MySQL Integration** - Persistent data storage
✅ **Audit Timestamps** - Auto-tracked creation and update times
✅ **Data Integrity** - Proper constraints and relationships

## Technology Stack

### Frontend
- HTML5
- CSS3 (Custom styling + Bootstrap 5)
- JavaScript (Vanilla JS, no frameworks)
- Bootstrap 5.3
- Font Awesome Icons
- QRCode.js Library

### Backend
- Spring Boot 4.0.5
- Spring Web MVC
- Spring Data JPA
- Hibernate ORM
- Apache POI (5.2.3)
- Lombok

### Database
- MySQL 8.0+

### Build & Tools
- Maven
- Java 17

## Prerequisites

Before you start, ensure you have:

1. **Java 17+** installed
   ```bash
   java -version
   ```

2. **Maven 3.6+** installed
   ```bash
   mvn -version
   ```

3. **MySQL 8.0+** installed and running
   ```bash
   mysql --version
   ```

4. A modern web browser (Chrome, Firefox, Edge, Safari)

## Installation & Setup

### Step 1: Clone or Download Project

```bash
cd C:\gavNevta\nevta
```

### Step 2: Update MySQL Credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/nevta_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

**Change these values** to match your MySQL configuration:
- `username`: Your MySQL username
- `password`: Your MySQL password
- `nevta_db`: Database name (will be created automatically)

### Step 3: Update UPI ID

Edit `src/main/java/com/nevta/dto/PaymentFormDTO.java`:

```java
private String upiId = "yourself@upi"; // Change this to your actual UPI ID
private String payeeName = "Nevta";   // Change this to your name
```

Replace `yourself@upi` with your actual UPI ID (e.g., `john@okhdfcbank`)

### Step 4: Create MySQL Database

```bash
mysql -u root -p
```

Then in MySQL console:

```sql
CREATE DATABASE nevta_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Exit with `exit` or `Ctrl+D`

### Step 5: Build the Project

```bash
mvn clean package
```

This will:
- Download all dependencies
- Compile the code
- Create the application JAR file

## Database Configuration

### Auto Schema Creation

The application automatically creates the necessary tables on first run due to this configuration:

```properties
spring.jpa.hibernate.ddl-auto=update
```

**Database Tables Created:**
- `payment_forms` - Stores all payment form submissions

### Manual Table Creation (Optional)

If auto-creation fails, manually create the table:

```sql
CREATE TABLE payment_forms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    date DATE NOT NULL,
    name VARCHAR(100) NOT NULL,
    amount DOUBLE NOT NULL,
    address TEXT,
    mobile_number VARCHAR(10) NOT NULL,
    relation VARCHAR(100) NOT NULL,
    additional_amount DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## Running the Application

### Option 1: Using Maven (Recommended)

```bash
mvn spring-boot:run
```

### Option 2: Using Maven Wrapper (Windows)

```bash
./mvnw.cmd spring-boot:run
```

### Option 3: Using JAR File

```bash
java -jar target/nevta-0.0.1-SNAPSHOT.jar
```

### Default URL

Once running, access the application at:
- **Home Page**: http://localhost:8080/
- **Dashboard**: http://localhost:8080/dashboard

## API Documentation

### Base URL
```
http://localhost:8080/api/payment-forms
```

### 1. Save Payment Form
**POST** `/api/payment-forms/save`

**Request Body:**
```json
{
    "date": "2024-01-15",
    "name": "John Doe",
    "amount": 500.00,
    "address": "123 Main Street, City",
    "mobileNumber": "9876543210",
    "relation": "Friend",
    "additionalAmount": 100.00,
    "upiId": "john@upi",
    "payeeName": "John Doe"
}
```

**Response (Success):**
```json
{
    "message": "Form saved successfully",
    "data": {
        "id": 1,
        "date": "2024-01-15",
        "name": "John Doe",
        "amount": 500.0,
        "address": "123 Main Street, City",
        "mobileNumber": "9876543210",
        "relation": "Friend",
        "additionalAmount": 100.0,
        "totalAmount": 600.0
    }
}
```

**Response (Error):**
```json
{
    "message": "Mobile number must be 10 digits",
    "error": "Error"
}
```

### 2. Get All Payment Forms
**GET** `/api/payment-forms`

**Response:**
```json
{
    "message": "Forms retrieved successfully",
    "data": [
        {
            "id": 1,
            "date": "2024-01-15",
            "name": "John Doe",
            "amount": 500.0,
            "totalAmount": 600.0,
            ...
        }
    ]
}
```

### 3. Get Payment Form by ID
**GET** `/api/payment-forms/{id}`

### 4. Update Payment Form
**PUT** `/api/payment-forms/{id}`

**Request Body:** Same as POST endpoint

### 5. Delete Payment Form
**DELETE** `/api/payment-forms/{id}`

### 6. Download Excel File
**GET** `/api/payment-forms/download/excel`

Returns an `.xlsx` file with all payment forms

### 7. Generate UPI URL
**POST** `/api/payment-forms/generate-upi`

**Request Body:**
```json
{
    "amount": 500.00,
    "additionalAmount": 100.00,
    "upiId": "john@upi",
    "payeeName": "John Doe"
}
```

**Response:**
```json
{
    "message": "UPI URL generated",
    "data": {
        "upiUrl": "upi://pay?pa=john@upi&pn=JohnDoe&am=600.00&cu=INR"
    }
}
```

## Project Structure

```
nevta/
├── src/
│   ├── main/
│   │   ├── java/com/nevta/
│   │   │   ├── NevtaApplication.java          # Spring Boot entry point
│   │   │   ├── controller/
│   │   │   │   ├── PaymentFormController.java # REST API endpoints
│   │   │   │   └── PageController.java        # HTML page endpoints
│   │   │   ├── service/
│   │   │   │   ├── PaymentFormService.java    # Business logic
│   │   │   │   └── ExcelExportService.java    # Excel export logic
│   │   │   ├── entity/
│   │   │   │   └── PaymentForm.java           # JPA entity
│   │   │   ├── repository/
│   │   │   │   └── PaymentFormRepository.java # Data access layer
│   │   │   └── dto/
│   │   │       └── PaymentFormDTO.java        # Data transfer object
│   │   ├── resources/
│   │   │   ├── application.properties         # Spring Boot config
│   │   │   ├── templates/
│   │   │   │   ├── index.html                 # Payment form page
│   │   │   │   └── dashboard.html             # Dashboard page
│   │   │   └── static/
│   │   │       ├── css/
│   │   │       │   └── style.css              # Custom styling
│   │   │       └── js/
│   │   │           ├── form.js                # Form logic & QR generation
│   │   │           └── dashboard.js           # Dashboard logic
│   │   └── test/
│   │       └── java/com/nevta/
│   │           └── NevtaApplicationTests.java # Test class
│   ├── pom.xml                                # Maven dependencies
│   └── HELP.md                                # Spring Boot help
├── mvnw & mvnw.cmd                           # Maven wrapper scripts
└── README.md                                  # This file
```

## Usage Guide

### Creating a Payment Form

1. **Navigate** to http://localhost:8080/
2. **Fill in the form** with required details:
   - Date (auto-filled with today)
   - Name
   - Amount
   - Address
   - Mobile Number (10 digits only)
   - Relation (dropdown)
   - Additional Amount (optional)

3. **Click "Pay Cash"** to:
   - Validate all fields
   - Display QR Code section
   - Show total amount

4. **Click "Generate QR"** to:
   - Create UPI payment URL
   - Generate QR code image
   - Display scannable QR

5. **Click "Save & Submit"** to:
   - Save data to MySQL database
   - Save data to Excel file
   - Show success message

### Viewing Dashboard

1. **Click** "Dashboard" button or navigate to http://localhost:8080/dashboard
2. **View Statistics:**
   - Total Forms submitted
   - Total Amount collected
   - Average Amount per form
   - Unique Names

3. **Table Features:**
   - View full data with pagination
   - View individual form details
   - Delete records
   - Download all data as Excel

### Downloading Excel

- From **Form Page**: Click "Download Excel" button (after saving)
- From **Dashboard**: Click "Download Excel" button
- Excel file includes all form data with formatted headers

## Customization

### Change UI Colors

Edit `src/main/resources/static/css/style.css`:

```css
:root {
    --primary-color: #0d6efd;     /* Change primary color */
    --success-color: #198754;     /* Change success color */
    --danger-color: #dc3545;      /* Change danger color */
}
```

### Modify Form Fields

1. Update HTML in `src/main/resources/templates/index.html`
2. Update Entity in `src/main/java/com/nevta/entity/PaymentForm.java`
3. Update DTO in `src/main/java/com/nevta/dto/PaymentFormDTO.java`
4. Update Controller validation in `src/main/java/com/nevta/controller/PaymentFormController.java`

### Change UPI ID

Edit `src/main/java/com/nevta/dto/PaymentFormDTO.java`:

```java
private String upiId = "yourname@bankname"; // Your UPI ID
private String payeeName = "Your Name";     // Your name
```

### Add New Database Fields

1. Add field to entity:
```java
@Column(nullable = false)
private String newField;
```

2. Add getter/setter (Lombok handles this with `@Data`)
3. Add to DTO
4. Add to HTML form
5. Add to JavaScript form data collection
6. Hibernate will auto-create/update table column

## Troubleshooting

### Issue: MySQL Connection Error

**Error:** `Can't connect to MySQL server on 'localhost'`

**Solution:**
1. Verify MySQL is running:
   ```bash
   mysql -u root -p
   ```
2. Check credentials in `application.properties`
3. Ensure database `nevta_db` exists

### Issue: Port 8080 Already in Use

**Error:** `Port 8080 is already in use`

**Solution:**
```bash
# Change port in application.properties
server.port=8081
```

### Issue: Lombok Not Working (getter/setter not generated)

**Error:** `Cannot find symbol: method getXXX()`

**Solution:**
1. Ensure annotation processor is configured in pom.xml
2. Run: `mvn clean compile`
3. Restart your IDE

### Issue: Excel Export Not Working

**Error:** `FileNotFoundException` or `IOException`

**Solution:**
1. Ensure Apache POI dependencies are installed:
   ```bash
   mvn dependency:resolve
   ```
2. Check disk space
3. Verify permissions

### Issue: QR Code Not Displaying

**Error:** QR code section appears but no image

**Solution:**
1. Check browser console for errors (F12)
2. Verify QRCode.js CDN is accessible
3. Check if amount is valid (> 0)

### Issue: Form Not Submitting

**Error:** Form validation errors or no response

**Solution:**
1. Open browser console (F12)
2. Check for validation errors
3. Verify backend is running (`http://localhost:8080/api/payment-forms`)
4. Check all required fields are filled

## Environment Variables

For production deployment, consider using environment variables:

```bash
# MySQL Configuration
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/nevta_db
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=root

# Server Configuration
SERVER_PORT=8080

# Logging
LOGGING_LEVEL_ROOT=INFO
```

## Security Considerations

⚠️ **Important for Production:**
1. Change default MySQL credentials
2. Use HTTPS instead of HTTP
3. Implement Spring Security for authentication
4. Add API rate limiting
5. Validate and sanitize all inputs
6. Use environment variables for sensitive data
7. Enable CSRF protection
8. Implement proper error handling without exposing system details

## Support & Maintenance

- **Logs:** Check Spring Boot logs in console
- **Database:** Use MySQL Workbench to view data
- **API Testing:** Use Postman or Insomnia for API testing

## License

This project is open source and available for personal and commercial use.

---

**Created with ❤️ using Spring Boot, MySQL, and JavaScript**

For more information, visit: https://spring.io/projects/spring-boot

