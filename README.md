<div align="center">

# 🚨 CareWave Backend

### Real-Time Emergency Response & Personal Safety Platform

Backend REST API powering **CareWave**, a real-time emergency response application that enables SOS alerts, GeoFence monitoring, live location tracking, disaster notifications, AI-powered emergency assistance, and guardian connectivity.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![JWT](https://img.shields.io/badge/JWT-Authentication-red)
![Firebase](https://img.shields.io/badge/Firebase-FCM-yellow)
![License](https://img.shields.io/badge/License-Educational-lightgrey)

</div>

---

# 📖 About

CareWave is a mobile-based emergency response platform developed as a Final Year B.E. Computer Engineering project. The backend is built using Spring Boot and exposes secure REST APIs that manage authentication, emergency events, GeoFence monitoring, guardian notifications, live location tracking, AI chatbot requests, and disaster alerts.

---

# ✨ Key Features

- 🚨 One-Tap SOS Emergency System
- 📍 Live Location Tracking
- 🛡️ GeoFence Monitoring
- 👨‍👩‍👧 Guardian Connectivity
- 🌍 Disaster Monitoring
- 🤖 Gemini AI Emergency Assistant
- 📧 Email OTP Authentication
- 🔐 JWT-Based Authentication
- 🔔 Firebase Push Notifications
- 🏥 Nearby Hospital Support

---

# 📸 Application Preview

| Login | Home |
|------|------|
| ![](docs/images/login.jpg) | ![](docs/images/HomeScreen.jpg) |

| SOS | Emergency Active |
|------|------|
| ![](docs/images/Sos.jpg) | ![](docs/images/HomeScreenWithAlertActivated.jpg) |

| GeoFence | Live Tracking |
|------|------|
| ![](docs/images/geofencing.jpg) | ![](docs/images/livelocationscreen.jpg) |

| AI Assistant | Nearby Hospitals |
|------|------|
| ![](docs/images/aichatbot.jpg) | ![](docs/images/NearbyHospitalScreen.jpg) |

| Email OTP |
|------|
| ![](docs/images/emailotp_page.jpg) |

# ⚙️ Backend Technology Stack

| Category | Technology |
|----------|------------|
| Language | Java 21 |
| Framework | Spring Boot |
| Security | Spring Security + JWT |
| ORM | Spring Data JPA + Hibernate |
| Database | MySQL |
| Notifications | Firebase Cloud Messaging |
| AI | Gemini API |
| Build Tool | Maven |

---

# 🔒 Security Features

- JWT Authentication
- Spring Security Filter Chain
- Protected REST APIs
- Email OTP Verification
- BCrypt Password Encryption
- Guardian Authorization
- Request Validation
- Secure API Access

---

# 🚨 Emergency Workflow

```text
User presses SOS
        │
        ▼
Backend creates Emergency Event
        │
        ▼
Guardian Notification via Firebase
        │
        ▼
Live Tracking Session Starts
        │
        ▼
Guardian Opens Tracking Screen
        │
        ▼
Location Updated Every 5 Seconds
        │
        ▼
Emergency Ends
        │
        ▼
Tracking Stops
```

---

# 🛡️ GeoFence Workflow

```text
User Creates Safe Zone
        │
        ▼
Background Location Updates
        │
        ▼
User Exits Safe Zone
        │
        ▼
Exit Cooldown
        │
        ▼
GeoFence Breach Detected
        │
        ▼
Guardian Notification
        │
        ▼
Live Tracking Activated
        │
        ▼
Guardian Tracks User
        │
        ▼
User Returns
        │
        ▼
Tracking Automatically Stops
```

---

# 🌍 Disaster Monitoring Workflow

```text
Scheduled Job
      │
      ▼
USGS Earthquake API
      │
      ▼
Process Earthquake Data
      │
      ▼
Store Disaster Event
      │
      ▼
Compare User Locations
      │
      ▼
Notify Affected Users
      │
      ▼
Notify Guardians
```

---

# 🌐 External Integrations

| Service | Purpose |
|----------|---------|
| Firebase Cloud Messaging | Push Notifications |
| Gemini AI | AI Emergency Assistant |
| USGS Earthquake API | Earthquake Monitoring |
| OpenStreetMap | Maps & Navigation |
| Gmail SMTP | Email OTP Verification |

---

# 📂 Project Structure

```text
src
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
└── service

```

---

# 🚀 Running the Project

### 1. Clone Repository

```bash
git clone https://github.com/Moin-Mankar/carewave-backend.git
```

### 2. Configure

Copy

```
application-example.properties
```

to

```
application.properties
```

Configure:

- MySQL
- JWT Secret
- Gemini API Key
- Firebase Service Account
- Gmail App Password

### 3. Run

```bash
mvn spring-boot:run
```

---

# 👨‍💻 Developer

**Moin Mankar**

Bachelor of Engineering (Computer Engineering)

Navsahyadri Groups of Institute
(Savitribai Phule Pune University)

---

# 📄 License

This repository is intended for educational and academic purposes.
