# 🍽️ ShareBite — Community Food Sharing Platform

ShareBite is a full-stack community food-sharing platform designed to reduce food waste by connecting people and organizations with surplus food to nearby users who can collect it before it expires.

Donors can create food listings with expiry times and pickup details, while receivers can discover nearby food, reserve it, communicate with donors, and complete pickup using a secure pickup code / QR code.

---

## 📌 Overview

Food waste is a major problem, while many people still struggle to access affordable food.

ShareBite provides a simple platform where:

- Individuals, students, restaurants, cafés, and event organizers can share surplus food.
- Nearby users can discover available food.
- Receivers can reserve food before it expires.
- Donors and receivers can communicate through the platform.
- Pickup can be verified using a pickup code / QR code.
- Users can build trust through completed transactions and ratings.

---

# 🚀 Features

## 👤 User Management

- User registration and login
- JWT-based authentication
- BCrypt password encryption
- Donor and Receiver roles
- Admin role support
- Profile management
- Secure session handling

---

## 🍱 Food Listings

- Create food listings
- Edit food listings
- Delete/cancel listings
- Multiple food image support
- Food categories:
  - Veg
  - Non-Veg
  - Vegan
- Servings count
- Food description
- Allergen information
- Pickup address
- Pickup instructions
- Expiry time validation
- Listing status management

---

## 📍 Location-Based Food Discovery

- Capture user's current location
- Store latitude and longitude
- Find nearby available food
- Radius-based search
- Distance calculation
- Sort listings by distance

---

## 🤝 Reservation System

- Reserve available food
- Reservation status tracking
- Prevent duplicate reservations
- Reservation cancellation
- Receiver reservation history
- Donor reservation management
- Pickup confirmation

### 🔐 Pickup Verification

- Unique pickup code generated for reservations
- QR code generation
- Donor can confirm pickup using the pickup code
- Reservation status changes after successful pickup

---

## 📊 Dashboard

The dashboard provides an overview of the user's ShareBite activity.

### Statistics

- Meals shared
- Meals received
- Estimated CO₂ saved
- Estimated water saved
- Trust score

### Activity

- Active food listings
- Active reservations
- Food shared history
- Food received history
- Pending ratings

---

## ⭐ Trust & Rating System

- Rate completed food-sharing transactions
- 1–5 star ratings
- User average rating
- Trust score
- Duplicate rating prevention
- Ratings available only after pickup completion
- Rating notifications

---

## 💬 Communication & Notifications

- Donor-receiver messaging
- Reservation notifications
- Pickup-related notifications
- Rating notifications
- User notification history

---

## 🛡️ Security

ShareBite uses Spring Security and JWT-based authentication.

Security features include:

- JWT authentication
- BCrypt password hashing
- Role-based authorization
- Protected REST APIs
- Authentication filters
- CORS configuration
- Input validation
- Duplicate transaction protection

---

# 🛠️ Tech Stack

## Backend

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- REST APIs
- JWT
- Maven
- Lombok

## Frontend

- HTML5
- CSS3
- JavaScript
- Bootstrap 5

## Database

- MySQL

## Libraries

- JJWT — JWT authentication
- ZXing — QR code generation

## Development Tools

- IntelliJ IDEA
- MySQL Workbench
- Git
- GitHub

---

# 🏗️ Architecture

ShareBite follows a layered Spring Boot architecture:

```text
Frontend
   │
   ▼
REST Controllers
   │
   ▼
Service Layer
   │
   ▼
Repository Layer
   │
   ▼
MySQL Database
