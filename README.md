# 🍽️ ShareBite - Community Food Sharing Platform

<p align="center">
  <b>Reducing food waste by connecting food donors with nearby people in need.</b>
</p>

---

## 📌 Overview

ShareBite is a full-stack community-driven food sharing platform that helps reduce food waste by allowing individuals, students, restaurants, cafés, and event organizers to share surplus food with nearby users.

The platform enables donors to post available food before it expires, while receivers can browse nearby listings, reserve food, communicate with donors, and confirm pickup.

---

## 🚀 Features

### 👤 User Management
- User Registration & Login
- JWT Authentication
- Secure Password Encryption (BCrypt)
- User Roles (Donor / Receiver / Admin)
- Profile Management

### 🍱 Food Listings
- Create Food Listings
- Edit/Delete Listings
- Upload Multiple Food Images
- Food Category (Veg / Non-Veg / Vegan)
- Servings Count
- Pickup Instructions
- Expiry Time
- Listing Status

### 📍 Location-Based Search
- Nearby Food Discovery
- Location Coordinates
- Distance Calculation
- Nearby Listings within Radius

### 🤝 Reservation System
- Reserve Food
- Reservation Status Tracking
- Pickup Confirmation
- Reservation History

### ⭐ Trust & Rating
- User Ratings
- Trust Score
- Activity History

### 💬 Communication
- Notifications
- Messaging System
- Food Pickup Updates

### 🛡️ Security
- Spring Security
- JWT Authentication
- Role-Based Authorization
- Secure REST APIs

---

# 🛠️ Tech Stack

## Backend
- Java 23
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Maven
- JWT Authentication

## Frontend
- HTML5
- CSS3
- JavaScript
- Bootstrap 5

## Database
- MySQL

## Build Tool
- Maven

## IDE
- IntelliJ IDEA

---

# 📂 Project Structure

```
sharebite
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.sharebite
│   │   │       ├── config
│   │   │       ├── controller
│   │   │       ├── dto
│   │   │       ├── entity
│   │   │       ├── repository
│   │   │       ├── security
│   │   │       ├── service
│   │   │       ├── util
│   │   │       └── ShareBiteApplication.java
│   │   │
│   │   └── resources
│   │       ├── static
│   │       ├── templates
│   │       ├── db
│   │       └── application.properties
│   │
│   └── test
│
└── pom.xml
```

---

# 🗄️ Database

Main Tables

- Users
- Roles
- Food Listings
- Food Images
- Reservations
- Messages
- Ratings
- Notifications
- Trust Scores
- Activity History
- Reports

---

# ⚙️ Installation

## Clone Repository

```bash
git clone https://github.com/YOUR_USERNAME/sharebite.git
```

---

## Navigate

```bash
cd sharebite
```

---

## Create Database

```sql
CREATE DATABASE sharebite_db;
```

---

## Configure Database

Update

```
src/main/resources/application.properties
```

```
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

---

## Run

```bash
mvn clean install
```

```bash
mvn spring-boot:run
```

---

Open

```
http://localhost:8080
```

---

# 🔐 Security

- BCrypt Password Encryption
- JWT Authentication
- Spring Security
- Role-Based Access Control
- Secure REST APIs

---

# 📸 Screenshots



- Home Page
- Registration
- Login
- Dashboard
- Food Listings
- Reservation
- Profile

---

# 🚧 Current Status

This project is under active development.

### Completed

- Spring Boot Setup
- Authentication Module
- User Management
- Food Listing Module
- Database Design
- JWT Security
- REST APIs
- Frontend Integration

 ### In Progress

- Dashboard Enhancements
- Messaging Module
- Notification System
- Image Upload Improvements
- UI Polish 

---

# 🎯 Future Enhancements

- Google Maps Integration
- Real-Time Chat (WebSocket)
- Email Notifications
- AI-Based Food Recommendations
- QR Code Pickup Verification
- Mobile Application
- Cloud Deployment
- Docker Support

---



# 📄 License

This project is developed for educational and learning purposes.

---

## ⭐ If you like this project, consider giving it a star.
