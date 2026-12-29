-- ============================================================
-- BLOODBOND DATABASE (MySQL 5.0)
-- Blood Donation and Blood Request Management System
-- ============================================================

CREATE DATABASE IF NOT EXISTS bloodbond DEFAULT CHARACTER SET utf8;
USE bloodbond;

-- ============================================================
-- 1. HOSPITAL TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS hospital (
    hospital_id INT(11) NOT NULL AUTO_INCREMENT,
    hospital_name VARCHAR(150) NOT NULL,
    city VARCHAR(100) DEFAULT NULL,
    address VARCHAR(255) DEFAULT NULL,
    latitude DOUBLE DEFAULT NULL,
    longitude DOUBLE DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    contact VARCHAR(15) DEFAULT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    PRIMARY KEY (hospital_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ============================================================
-- 2. DONOR TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS donor (
    id INT(11) NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) DEFAULT NULL,
    mobile VARCHAR(15) DEFAULT NULL,
    blood_group VARCHAR(5) DEFAULT NULL,
    city VARCHAR(100) DEFAULT NULL,
    latitude DOUBLE DEFAULT NULL,
    longitude DOUBLE DEFAULT NULL,
    location_enabled TINYINT(1) DEFAULT 0,
    location_updated_at DATETIME DEFAULT NULL,
    dob DATE DEFAULT NULL,
    adhar_no VARCHAR(20) DEFAULT NULL,
    gender VARCHAR(10) DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    password VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_donor_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ============================================================
-- 3. RECEIVER TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS receiver (
    id INT(11) NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) DEFAULT NULL,
    mobile VARCHAR(15) DEFAULT NULL,
    blood_group VARCHAR(5) DEFAULT NULL,
    city VARCHAR(100) DEFAULT NULL,
    dob DATE DEFAULT NULL,
    adhar_no VARCHAR(20) DEFAULT NULL,
    gender VARCHAR(10) DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    password VARCHAR(100) DEFAULT NULL,
    hospital_id INT(11) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_receiver_email (email),
    KEY idx_receiver_hospital (hospital_id),
    CONSTRAINT fk_receiver_hospital
        FOREIGN KEY (hospital_id) REFERENCES hospital (hospital_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ============================================================
-- 4. PATIENT TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS patient (
    patient_id INT(11) NOT NULL AUTO_INCREMENT,
    patient_name VARCHAR(100) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    hospital_id INT(11) NOT NULL,
    receiver_id INT(11) DEFAULT NULL,
    condition_details VARCHAR(255) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (patient_id),
    KEY idx_patient_hospital (hospital_id),
    KEY idx_patient_receiver (receiver_id),
    CONSTRAINT fk_patient_hospital
        FOREIGN KEY (hospital_id) REFERENCES hospital (hospital_id),
    CONSTRAINT fk_patient_receiver
        FOREIGN KEY (receiver_id) REFERENCES receiver (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ============================================================
-- 5. BLOOD_REQUESTS TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS blood_requests (
    id INT(11) NOT NULL AUTO_INCREMENT,
    receiver_id INT(11) NOT NULL,
    patient_id INT(11) NOT NULL,
    hospital_id INT(11) NOT NULL,
    donor_id INT(11) DEFAULT NULL,
    blood_group VARCHAR(5) NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDING',
    tracking_token VARCHAR(64) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_blood_request_receiver (receiver_id),
    KEY idx_blood_request_patient (patient_id),
    KEY idx_blood_request_hospital (hospital_id),
    KEY idx_blood_request_donor (donor_id),
    CONSTRAINT fk_blood_request_receiver
        FOREIGN KEY (receiver_id) REFERENCES receiver (id),
    CONSTRAINT fk_blood_request_patient
        FOREIGN KEY (patient_id) REFERENCES patient (patient_id),
    CONSTRAINT fk_blood_request_hospital
        FOREIGN KEY (hospital_id) REFERENCES hospital (hospital_id),
    CONSTRAINT fk_blood_request_donor
        FOREIGN KEY (donor_id) REFERENCES donor (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ============================================================
-- 6. DONOR_RESPONSE TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS donor_response (
    id INT(11) NOT NULL AUTO_INCREMENT,
    donor_id INT(11) NOT NULL,
    receiver_id INT(11) NOT NULL,
    hospital_id INT(11) NOT NULL,
    request_id INT(11) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    donor_latitude DOUBLE DEFAULT NULL,
    donor_longitude DOUBLE DEFAULT NULL,
    tracking_active TINYINT(1) DEFAULT 0,
    location_updated_at DATETIME DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_donor_response_donor (donor_id),
    KEY idx_donor_response_receiver (receiver_id),
    KEY idx_donor_response_hospital (hospital_id),
    KEY idx_donor_response_request (request_id),
    CONSTRAINT fk_donor_response_donor
        FOREIGN KEY (donor_id) REFERENCES donor (id),
    CONSTRAINT fk_donor_response_receiver
        FOREIGN KEY (receiver_id) REFERENCES receiver (id),
    CONSTRAINT fk_donor_response_hospital
        FOREIGN KEY (hospital_id) REFERENCES hospital (hospital_id),
    CONSTRAINT fk_donor_response_request
        FOREIGN KEY (request_id) REFERENCES blood_requests (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ============================================================
-- Optional starter data (a receiver must pick a hospital)
-- ============================================================
-- INSERT INTO hospital (hospital_name, city, email, contact)
-- VALUES ('City General Hospital', 'Pune', 'contact@citygeneral.com', '02012345678');

-- ============================================================
-- DATABASE TABLE STRUCTURE COMPLETED
-- ============================================================
