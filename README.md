<p align="center">
  <h1 align="center">🧾 Smart CA, Tax & Compliance Automation Portal</h1>
  <p align="center">
    <em>A powerful multi-tenant SaaS platform for Chartered Accountants & Tax Professionals</em>
  </p>
  <p align="center">
    <img src="https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" />
    <img src="https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react&logoColor=black" />
    <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" />
    <img src="https://img.shields.io/badge/JWT-Auth-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white" />
    <img src="https://img.shields.io/badge/Vite-5-646CFF?style=for-the-badge&logo=vite&logoColor=white" />
    <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" />
  </p>
</p>

---

## 📌 About The Project

Chartered Accountants and tax professionals rely on **fragmented tools** for client onboarding, document collection, compliance tracking, and filings. **Smart CA Portal** consolidates all these functions into a **single, unified platform** — saving time, reducing errors, and ensuring compliance.

### ✨ Key Features

| Feature | Description |
|---------|-------------|
| 👥 **Client Onboarding** | Customizable workflows for Individual, Business & Trust clients |
| 📁 **Secure Document Vault** | Encrypted storage with role-based access & version history |
| ✅ **Compliance Task Automation** | Auto-generated tasks with priorities, deadlines & assignments |
| ⏰ **Deadline Alerts** | Multi-channel notifications at 30, 15, 7 & 1 day intervals |
| 📊 **Filing Status Tracking** | Track filings from Draft → Submitted → Acknowledged → Completed |
| 🤖 **OCR Auto-Fill** | AI-powered data extraction from uploaded tax forms |
| 📈 **Risk Dashboards** | Visual compliance analytics with risk scoring |

---

## 🛠️ Tech Stack

<table>
  <tr>
    <th>Layer</th>
    <th>Technology</th>
  </tr>
  <tr>
    <td>🎨 Frontend</td>
    <td>React.js 18, Vite, React Router, Axios</td>
  </tr>
  <tr>
    <td>⚙️ Backend</td>
    <td>Spring Boot 3.2, Spring Security, JPA/Hibernate</td>
  </tr>
  <tr>
    <td>🗄️ Database</td>
    <td>MySQL 8.0</td>
  </tr>
  <tr>
    <td>🔐 Authentication</td>
    <td>JWT (JSON Web Token) with BCrypt</td>
  </tr>
  <tr>
    <td>🐳 DevOps</td>
    <td>Docker, Kubernetes</td>
  </tr>
  <tr>
    <td>🧠 AI/ML</td>
    <td>TensorFlow (OCR & Error Detection)</td>
  </tr>
</table>

---

## 📂 Project Structure

```
📦 CA_Project/
├── 🔧 backend/                       # Spring Boot REST API
│   └── src/main/java/com/smartca/
│       ├── 📁 config/                # Security, CORS configuration
│       ├── 📁 controller/            # REST API controllers
│       ├── 📁 dto/                   # Request/Response DTOs
│       │   ├── 📁 request/
│       │   └── 📁 response/
│       ├── 📁 entity/                # JPA entity classes
│       ├── 📁 enums/                 # Status & type enumerations
│       ├── 📁 exception/             # Global exception handling
│       ├── 📁 repository/            # Spring Data JPA repositories
│       ├── 📁 security/              # JWT filter & token provider
│       └── 📁 service/               # Business logic layer
│           └── 📁 impl/
├── 🎨 frontend/                      # React + Vite application
│   └── src/
│       ├── 📁 components/            # Navbar, ProtectedRoute
│       ├── 📁 pages/                 # Page components
│       └── 📁 services/              # Axios API client
├── 📄 BRD_Document_CA_Project.pdf
├── 📄 HLD_Document.pdf
└── 📄 SRS_Document.pdf
```

---

## 🗃️ Database Schema

```mermaid
erDiagram
    USER ||--o| CA_PROFILE : has
    USER ||--o{ NOTIFICATION : receives
    CA_PROFILE ||--o{ CLIENT : manages
    CA_PROFILE ||--o| SUBSCRIPTION : subscribes
    CLIENT ||--o{ DOCUMENT : uploads
    CLIENT ||--o{ COMPLIANCE_TASK : has
    CLIENT ||--o{ FILING : files
    SUBSCRIPTION ||--o{ PAYMENT : pays
```

| Entity | Description |
|--------|-------------|
| 👤 `User` | Authentication, roles & profile info |
| 🏢 `CAProfile` | CA firm details linked to user |
| 🧑‍💼 `Client` | Client profiles managed by CA firms |
| 📄 `Document` | Encrypted document vault |
| ✅ `ComplianceTask` | Task tracking with priorities & deadlines |
| 📨 `Filing` | Tax filing status tracking |
| 🔔 `Notification` | Multi-channel alert system |
| 💳 `Subscription` | Tenant subscription plans |
| 💰 `Payment` | Payment transaction records |

---

## 🚀 Getting Started

### 📋 Prerequisites

| Tool | Version |
|------|---------|
| ☕ Java | 17+ |
| 📦 Maven | 3.8+ |
| 🟢 Node.js | 18+ |
| 🗄️ MySQL | 8.0+ |

### ⚙️ Backend Setup

```bash
# 1️⃣ Create MySQL database
mysql -u root -p -e "CREATE DATABASE smartca_db;"

# 2️⃣ Navigate to backend
cd backend

# 3️⃣ Run the Spring Boot application
mvn spring-boot:run
```

> 🌐 API starts at **`http://localhost:8080`**

### 🎨 Frontend Setup

```bash
# 1️⃣ Navigate to frontend
cd frontend

# 2️⃣ Install dependencies
npm install

# 3️⃣ Start development server
npm run dev
```

> 🌐 App starts at **`http://localhost:5173`**

---

## 🔗 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| 🟢 `POST` | `/api/auth/register` | Register a new user |
| 🟢 `POST` | `/api/auth/login` | Login & receive JWT token |
| 🔵 `CRUD` | `/api/clients` | Client management |
| 🔵 `CRUD` | `/api/documents` | Document vault operations |
| 🔵 `CRUD` | `/api/tasks` | Compliance task management |
| 🔵 `CRUD` | `/api/filings` | Filing status tracker |
| 🟡 `GET` | `/api/notifications` | User notifications |
| 🟡 `GET` | `/api/dashboard/stats` | Dashboard statistics |

---

## 👥 User Roles

| Role | Access Level |
|------|-------------|
| 🛡️ **CA Admin** | Full access — firm settings, staff management, all clients, reports |
| 👨‍💻 **CA Staff** | Day-to-day operations — tasks, documents, filings, client communication |
| 🧑‍💼 **Client** | Limited access — document upload, compliance status, communication |

---

## 📄 Documentation

| Document | Description |
|----------|-------------|
| 📘 [BRD](BRD_Document_CA_Project.pdf) | Business Requirements Document |
| 📗 [SRS](SRS_Document.pdf) | Software Requirements Specification |
| 📙 [HLD](HLD_Document.pdf) | High Level Design Document |

---

## 📜 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

<p align="center">
  Made with ❤️ by <strong>Team Arivon </strong>
</p>
"# CAComplianceProject" 
