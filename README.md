# ShareBite 🌿
### Community food-sharing platform — Spring Boot + MySQL + HTML/CSS/JS

> Built as a portfolio/resume project demonstrating full-stack Java development:
> Spring Boot 3.3, Spring Security + JWT, Spring Data JPA, MySQL, Leaflet.js maps, QR pickup codes, live countdown timers, and a clean eco-themed frontend (Bootstrap 5).

---

## Prerequisites

| Tool | Version |
|------|---------|
| JDK  | 17+ |
| Maven | 3.9+ |
| MySQL | 8.x |

---

## Setup (5 steps)

**1. Create the database**
```sql
CREATE DATABASE sharebite_db;
```
Then run the schema:
```bash
mysql -u root -p sharebite_db < src/main/resources/db/schema.sql
```

**2. Set your MySQL password**

Open `src/main/resources/application.properties` and replace:
```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

**3. Build**
```bash
mvn clean package -DskipTests
```

**4. Run**
```bash
mvn spring-boot:run
```
Or run the JAR directly:
```bash
java -jar target/sharebite.jar
```

**5. Open**
```
http://localhost:8080
```

---

## Pages

| Page | URL | Auth |
|------|-----|------|
| Landing | `/` | Public |
| Register | `/register.html` | Public |
| Login | `/login.html` | Public |
| Browse nearby food | `/browse.html` | Public |
| Listing detail + reserve + chat | `/listing.html?id=N` | Login to reserve |
| Post new listing | `/create-listing.html` | Required |
| Dashboard | `/dashboard.html` | Required |
| Notifications | `/notifications.html` | Required |
| Admin panel | `/admin.html` | ADMIN role |

---

## REST API

All endpoints under `/api/`. Protected endpoints require header:
```
Authorization: Bearer <jwt_token>
```

### Auth
| Method | Endpoint | Auth | Body |
|--------|----------|------|------|
| POST | `/api/auth/register` | Public | `{fullName, email, password, userType, roles[], latitude, longitude, address}` |
| POST | `/api/auth/login` | Public | `{email, password}` |

### Listings
| Method | Endpoint | Auth | Notes |
|--------|----------|------|-------|
| GET | `/api/listings/nearby?lat=&lng=&radiusKm=&foodType=` | Public | Sorted by distance (Haversine) |
| GET | `/api/listings/{id}` | Public | |
| GET | `/api/listings/mine` | Required | Donor's own listings |
| POST | `/api/listings` | Required | Create listing |
| PUT | `/api/listings/{id}` | Required | Edit own listing |
| DELETE | `/api/listings/{id}` | Required | Soft-cancel |

### Reservations (state machine: PENDING → CONFIRMED → PICKED_UP)
| Method | Endpoint | Notes |
|--------|----------|-------|
| POST | `/api/reservations/listings/{listingId}` | Reserve a listing |
| POST | `/api/reservations/{id}/confirm-pickup` | Donor enters OTP to confirm handover |
| POST | `/api/reservations/{id}/cancel` | Either side can cancel |
| GET | `/api/reservations/mine` | Receiver's reservations |
| GET | `/api/reservations/for-my-listings` | Donor sees reservations on their listings |

### Chat
| Method | Endpoint |
|--------|----------|
| POST | `/api/chat/{reservationId}/messages` |
| GET | `/api/chat/{reservationId}/messages` |

### Ratings, Notifications, Reports, Dashboard
| Method | Endpoint |
|--------|----------|
| POST | `/api/ratings` |
| GET | `/api/notifications` |
| PATCH | `/api/notifications/{id}/read` |
| PATCH | `/api/notifications/read-all` |
| POST | `/api/reports` |
| GET | `/api/dashboard` |

### Admin (ADMIN role only)
| Method | Endpoint |
|--------|----------|
| GET | `/api/admin/stats` |
| GET | `/api/admin/listings` |
| DELETE | `/api/admin/listings/{id}` |
| PATCH | `/api/admin/users/{id}/deactivate` |
| PATCH | `/api/admin/users/{id}/reactivate` |
| GET | `/api/admin/reports` |
| PATCH | `/api/admin/reports/{id}` |

---

## Making yourself an Admin

After registering via the UI, run this in MySQL:
```sql
USE sharebite_db;
-- Get your user_id first
SELECT user_id FROM users WHERE email = 'your@email.com';
-- Then add the ADMIN role
INSERT INTO user_roles (user_id, role_id) VALUES (<your_user_id>, 3);
```

---

## Project Structure

```
sharebite/
├── pom.xml
├── src/main/java/com/sharebite/
│   ├── ShareBiteApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java       # JWT stateless security, CORS, role rules
│   │   ├── WebConfig.java            # Static resource handler for uploads
│   │   └── ListingExpiryScheduler.java  # Cron: auto-expire listings + reminders
│   ├── controller/                   # REST endpoints (Auth, Listing, Reservation, Chat, …)
│   ├── dto/                          # Request/Response shapes (no entity leakage)
│   ├── entity/                       # JPA entities (13 tables)
│   ├── enums/                        # FoodType, ListingStatus, ReservationStatus, …
│   ├── exception/                    # GlobalExceptionHandler + custom exceptions
│   ├── repository/                   # Spring Data JPA repos + Haversine native query
│   ├── security/                     # JwtUtil, JwtAuthFilter, UserPrincipal, UserDetailsService
│   ├── service/                      # Interfaces + impl/ implementations
│   └── util/                         # GeoUtils (Haversine), QrCodeUtil (ZXing)
└── src/main/resources/
    ├── application.properties
    ├── db/schema.sql                 # Full normalized MySQL schema
    └── static/
        ├── index.html               # Landing page
        ├── register.html / login.html
        ├── browse.html              # Map + filters + distance sort
        ├── listing.html             # Detail + reserve + chat + QR pickup
        ├── create-listing.html      # Post food form + map pin
        ├── dashboard.html           # Stats + trust score + ratings
        ├── notifications.html
        ├── admin.html               # Admin panel
        ├── css/style.css            # Design tokens + eco theme
        └── js/api.js                # JWT-aware fetch wrapper + shared helpers
```

---

## Key Technical Highlights (for interviews)

- **Haversine distance** in a native JPA query — returns nearby listings sorted by real geographic distance
- **State machine** — listing status (`AVAILABLE → RESERVED → PICKED_UP / EXPIRED / CANCELLED`) with reservation guard preventing double-booking
- **QR + OTP pickup confirmation** — 6-digit code generated at reservation; ZXing renders a QR image as base64 PNG in the API response
- **Scheduled jobs** — `@Scheduled` expiry runner checks every 60s; reminder notifications 30 min before expiry
- **JWT stateless security** — `OncePerRequestFilter`, role-based access (`ROLE_DONOR`, `ROLE_RECEIVER`, `ROLE_ADMIN`)
- **Chat polling** — frontend polls `/api/chat/{id}/messages` every 4s (upgrade path: WebSocket)
- **Environmental impact** — CO₂ and water savings displayed as dashboard stats using food-waste research estimates

---

*Built for MVJ College of Engineering — Industry Readiness Internship Portfolio, 2026.*
