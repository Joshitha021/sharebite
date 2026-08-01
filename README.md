ShareBite 🌿 — Community Food Sharing Platform

ShareBite connects people who have surplus food with nearby people who need it — before it goes to waste. Hostel students, cafes, and restaurants post leftover food with a live expiry timer. Nearby users see it on a map, reserve it in one click, and confirm pickup with a QR code or OTP.

Built as a full-stack portfolio project by Joshitha (1MJ22CS082), MVJ College of Engineering.

What it does
Post surplus food with photo, quantity, food type, and expiry timer
Browse nearby listings on a live Leaflet.js map sorted by distance
Reserve food before it expires (one reserver at a time — no double booking)
Confirm pickup via 6-digit OTP or QR code scan
Chat between donor and receiver tied to each reservation
Rate each other after pickup — builds a community trust score
Dashboard shows meals shared, CO₂ saved, water saved
Admin panel for moderation, reports, and platform stats
Auto-expire listings via background scheduled job
Role-based access: Donor, Receiver, Admin
Tech Stack
Layer	Technology
Backend	Java 23, Spring Boot 3.3
Security	Spring Security + JWT (stateless)
Database	MySQL 8 + Spring Data JPA
ORM	Hibernate
Frontend	HTML, CSS, JavaScript, Bootstrap 5
Maps	Leaflet.js + OpenStreetMap
QR Code	ZXing library
Build	Maven
How to run

Requirements: Java 17+, Maven, MySQL 8

bash
# 1. Create database
mysql -u root -p sharebite_db < src/main/resources/db/schema.sql

# 2. Set your MySQL password in
src/main/resources/application.properties

# 3. Run
mvn spring-boot:run

# 4. Open
http://localhost:8080
Project Structure
src/main/java/com/sharebite/
├── controller/     → REST API endpoints
├── service/        → Business logic
├── repository/     → Database queries (JPA + native SQL)
├── entity/         → 13 JPA mapped tables
├── security/       → JWT filter, BCrypt, role-based access
├── config/         → Security config, scheduled expiry job
├── dto/            → Request/Response objects
└── util/           → Haversine geo-distance, QR generator

src/main/resources/static/
├── index.html          → Landing page
├── browse.html         → Map + listings
├── listing.html        → Detail + reserve + chat
├── create-listing.html → Post food form
├── dashboard.html      → User stats + impact
├── notifications.html  → Alerts
└── admin.html          → Admin panel
Key Features (for interviewers)
Haversine formula in native SQL — real geographic distance sorting
State machine — listing moves through AVAILABLE → RESERVED → PICKED_UP → EXPIRED
JWT stateless auth — no sessions, token in every request header
Scheduled jobs — auto-expire listings, send reminders 30 min before expiry
QR + OTP pickup — prevents fake confirmations
Trust score system — builds over successful donations and pickups
