-- ============================================================
-- ShareBite Database Schema
-- MySQL 8.x
-- ============================================================

CREATE DATABASE IF NOT EXISTS sharebite_db;
USE sharebite_db;

-- ------------------------------------------------------------
-- ROLES
-- ------------------------------------------------------------
CREATE TABLE roles (
    role_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name   VARCHAR(30) NOT NULL UNIQUE   -- DONOR, RECEIVER, ADMIN
);

INSERT INTO roles (role_name) VALUES ('DONOR'), ('RECEIVER'), ('ADMIN');

-- ------------------------------------------------------------
-- USERS
-- ------------------------------------------------------------
CREATE TABLE users (
    user_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    phone           VARCHAR(15),
    user_type       ENUM('STUDENT','RESTAURANT','CAFE','EVENT_ORGANIZER','INDIVIDUAL') DEFAULT 'INDIVIDUAL',
    profile_image_url VARCHAR(500),
    latitude        DOUBLE,
    longitude       DOUBLE,
    address         VARCHAR(255),
    is_active       BOOLEAN DEFAULT TRUE,
    is_verified     BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Many-to-many: a user can be both donor & receiver
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- TRUST SCORE (1:1 with users)
-- ------------------------------------------------------------
CREATE TABLE trust_scores (
    trust_score_id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL UNIQUE,
    score           DECIMAL(5,2) DEFAULT 100.00,
    total_donations INT DEFAULT 0,
    total_receipts  INT DEFAULT 0,
    no_show_count   INT DEFAULT 0,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- BADGES
-- ------------------------------------------------------------
CREATE TABLE badges (
    badge_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    icon_url    VARCHAR(500),
    criteria    VARCHAR(255)  -- e.g. "10 successful donations"
);

CREATE TABLE user_badges (
    user_id   BIGINT NOT NULL,
    badge_id  BIGINT NOT NULL,
    earned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, badge_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (badge_id) REFERENCES badges(badge_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- FOOD LISTINGS
-- ------------------------------------------------------------
CREATE TABLE food_listings (
    listing_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_id        BIGINT NOT NULL,
    title           VARCHAR(150) NOT NULL,
    description     TEXT,
    food_type       ENUM('VEG','NON_VEG','VEGAN') NOT NULL,
    allergens       VARCHAR(255),               -- comma separated: nuts,dairy,gluten
    servings        INT NOT NULL DEFAULT 1,
    pickup_address  VARCHAR(255) NOT NULL,
    latitude        DOUBLE NOT NULL,
    longitude       DOUBLE NOT NULL,
    pickup_instructions VARCHAR(500),
    expiry_time     TIMESTAMP NOT NULL,
    status          ENUM('AVAILABLE','RESERVED','PICKED_UP','EXPIRED','CANCELLED') DEFAULT 'AVAILABLE',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (donor_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_status (status),
    INDEX idx_expiry (expiry_time),
    INDEX idx_location (latitude, longitude)
);

-- ------------------------------------------------------------
-- FOOD IMAGES (1 listing : many images)
-- ------------------------------------------------------------
CREATE TABLE food_images (
    image_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    listing_id  BIGINT NOT NULL,
    image_url   VARCHAR(500) NOT NULL,
    is_primary  BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (listing_id) REFERENCES food_listings(listing_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- RESERVATIONS
-- ------------------------------------------------------------
CREATE TABLE reservations (
    reservation_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    listing_id       BIGINT NOT NULL,
    receiver_id      BIGINT NOT NULL,
    status           ENUM('PENDING','CONFIRMED','PICKED_UP','EXPIRED','CANCELLED') DEFAULT 'PENDING',
    pickup_code      VARCHAR(10),          -- OTP for pickup confirmation
    qr_code_data     VARCHAR(500),         -- encoded QR payload
    reserved_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    picked_up_at     TIMESTAMP NULL,
    FOREIGN KEY (listing_id) REFERENCES food_listings(listing_id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY uq_active_reservation (listing_id)  -- one active reservation per listing at a time (app logic enforces "active" via status check)
);

-- ------------------------------------------------------------
-- MESSAGES (chat tied to a reservation)
-- ------------------------------------------------------------
CREATE TABLE messages (
    message_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id  BIGINT NOT NULL,
    sender_id       BIGINT NOT NULL,
    content         TEXT NOT NULL,
    is_read         BOOLEAN DEFAULT FALSE,
    sent_at         TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- RATINGS
-- ------------------------------------------------------------
CREATE TABLE ratings (
    rating_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id  BIGINT NOT NULL,
    rater_id        BIGINT NOT NULL,     -- who is giving the rating
    ratee_id        BIGINT NOT NULL,     -- who is being rated
    stars           TINYINT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment         VARCHAR(500),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE,
    FOREIGN KEY (rater_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (ratee_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY uq_rating_per_reservation_rater (reservation_id, rater_id)
);

-- ------------------------------------------------------------
-- NOTIFICATIONS
-- ------------------------------------------------------------
CREATE TABLE notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    type            ENUM('RESERVATION','MESSAGE','EXPIRY_REMINDER','PICKUP','RATING','SYSTEM') NOT NULL,
    title           VARCHAR(150) NOT NULL,
    body            VARCHAR(500),
    reference_id    BIGINT,          -- e.g. listing_id or reservation_id
    is_read         BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- REPORTS (abuse / flagging)
-- ------------------------------------------------------------
CREATE TABLE reports (
    report_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    reporter_id     BIGINT NOT NULL,
    reported_user_id BIGINT,
    listing_id      BIGINT,
    reason          VARCHAR(255) NOT NULL,
    status          ENUM('OPEN','REVIEWED','RESOLVED','DISMISSED') DEFAULT 'OPEN',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reporter_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (reported_user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    FOREIGN KEY (listing_id) REFERENCES food_listings(listing_id) ON DELETE SET NULL
);

-- ------------------------------------------------------------
-- ACTIVITY HISTORY (audit trail / dashboard feed)
-- ------------------------------------------------------------
CREATE TABLE activity_history (
    activity_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    action_type VARCHAR(50) NOT NULL,   -- LISTING_CREATED, RESERVED, PICKED_UP, RATED, etc.
    description VARCHAR(255),
    reference_id BIGINT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
