# 🏠 Smart Home IoT Platform - Backend

A production-style backend application built with **Spring Boot** for managing smart home devices, processing IoT events, monitoring system health, and serving REST APIs for the Smart Home IoT Platform.

---

## ✨ Features

- 📱 Device Management
- 📊 Dashboard Summary
- 🚶 Motion Event Processing
- 📡 Device Heartbeat API
- ❤️ Health Monitoring
- 💰 Project Investment Management
- 🔐 Request Validation
- ⚠️ Global Exception Handling
- 🏗 Layered Architecture
- 🌐 RESTful APIs
- ☁️ AWS EC2 Deployment

---

## 🛠 Technology Stack

### Backend

- Java 21
- Spring Boot 3
- Spring Data JPA
- Hibernate
- Maven
- Lombok

### Database

- MySQL

### Deployment

- Executable Spring Boot JAR
- Systemd
- Nginx
- AWS EC2
- Let's Encrypt SSL

---

## 📂 Project Structure

```text
smart-home-backend
│
├── src
├── docs
├── pom.xml
└── README.md
```

Detailed project architecture is available in the **docs** directory.

---

## 🏗 Architecture

```text
                REST Client
                     │
                     ▼
              Spring Boot API
                     │
      ┌──────────────┴──────────────┐
      ▼                             ▼
 Business Services             Scheduled Tasks
      │
      ▼
 Repository Layer
      │
      ▼
    MySQL Database
```

---

## 📡 REST APIs

### Dashboard

| Method | Endpoint |
| ------ | -------- |
| GET | `/api/dashboard` |

### Devices

| Method | Endpoint |
| ------ | -------- |
| GET | `/api/devices` |
| POST | `/api/devices/heartbeat` |

### Activities

| Method | Endpoint |
| ------ | -------- |
| GET | `/api/activities` |
| POST | `/api/activities/motion` |

### Health

| Method | Endpoint |
| ------ | -------- |
| GET | `/api/health` |

Authentication, sensor, inventory, camera, notification, monitoring, and integration APIs are also implemented.

Complete API documentation is available in **docs/06-API-Documentation.md**.

---

## 📌 Project Status

### ✅ Completed

- Spring Boot Project Setup
- Layered Architecture
- MySQL Integration
- Spring Data JPA & Hibernate
- Dashboard APIs
- Device APIs
- Activity APIs
- Health APIs
- Device Heartbeat Processing
- Motion Event Processing
- JWT Authentication
- Sensor and Inventory APIs
- Camera and Notification APIs
- Monitoring APIs
- Request Validation
- Global Exception Handling
- AWS EC2 Deployment with GitHub Actions
- Executable JAR Deployment with Systemd
- HTTPS Configuration

### 🚧 In Progress

- Device Management (CRUD)
- ESP32 Integration Improvements
- Sensor Data APIs

### 🔮 Planned

- Home Automation Engine
- Analytics Dashboard
- ESP32-CAM Support
- OTA Firmware Updates
- WebSocket Integration
- Docker Support

---

## 🚀 Getting Started

### Prerequisites

- Java 21
- Maven (the included Maven Wrapper may be used)
- MySQL
- A shell with `bash` (Linux/macOS), or `mvnw.cmd` on Windows

### Clone Repository

```bash
git clone https://github.com/<your-username>/smart-home-backend.git
```

### Navigate to Project

```bash
cd smart-home-backend
```

### Build Project

```bash
./mvnw clean install
```

### Run Application

The default configuration is externalized for secrets and production database
settings. For local development, use the `local` profile and provide the
required secrets:

```bash
export SPRING_PROFILES_ACTIVE=local
export JWT_SECRET='a-long-random-secret-value'
export SMART_HOME_API_KEY='a-local-api-key'
./mvnw spring-boot:run
```

The local profile expects MySQL at `jdbc:mysql://localhost:3306/smart_home`
with username `root` and password `root`. Create the database before starting
the application, and change these values in `application-local.yml` if needed.
The production profile uses `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`; it
also expects `JWT_SECRET` and `SMART_HOME_API_KEY` to be supplied by the
service environment.

---

## 📚 Documentation

Detailed documentation is available in the **docs** directory.

- 📖 Project Overview
- 📋 Functional Requirements
- 🏗 System Architecture
- 🗄 Database Design
- ⚙ Backend Architecture
- 🌐 API Documentation
- 🌍 Network Architecture
- 🔐 Security
- 🚀 Deployment
- 📅 Sprint Roadmap
- 📐 Architecture Decisions

---

## 🗺 Roadmap

- ✅ Sprint 1 – Foundation
- ✅ Sprint 2 – Dashboard & Device Monitoring
- 🚧 Sprint 3 – Device Management
- ⏳ Sprint 4 – Security & Authentication
- ⏳ Sprint 5 – Project Investment Management
- ⏳ Sprint 6 – Health Monitoring Enhancements
- ⏳ Sprint 7 – Home Automation
- ⏳ Sprint 8 – Analytics & Reports
- ⏳ Sprint 9 – Notifications
- ⏳ Sprint 10 – Production Readiness

---

## 🚀 Future Technologies

- Spring Security
- JWT Authentication
- WebSocket
- Docker
- MQTT
- Grafana
- Prometheus
- Home Assistant Integration

---

## 👨‍💻 Author

**Suresh Ragam**

GitHub: https://github.com/sureshragam

---

## 📄 License

This project is intended for learning, experimentation, and portfolio purposes.
