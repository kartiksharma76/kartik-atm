# 🏦 KartikATM - Complete Banking Management System v3.0
### Java 17 + Spring Boot 3.2 + **MySQL 8** + Thymeleaf + HTML/CSS/JS

---

## ✅ Complete Feature List

### 👤 User Module (10 pages)
| Page | Features |
|------|----------|
| 🔐 Login | Spring Security, BCrypt, Remember Me (7 days), Demo credentials |
| 📝 Register | Full KYC form — name, email, mobile, PAN, address |
| 📊 Dashboard | Balance hero, quick actions, recent 8 transactions, loan summary, alerts |
| 💳 Accounts | Open Savings/Current/FD/RD, Issue ATM card, Set PIN, Add nominee, Download CSV statement |
| 💸 Transactions | Deposit · Withdraw · Transfer, Date filter, Type filter, Statement download |
| 📄 Loans | Apply with live EMI calculator, 6 loan types, loan tracking with progress |
| 👥 Beneficiaries | Add/delete saved payees, quick transfer button |
| 🔔 Notifications | Banking alerts with read/unread status, mark all read |
| 🎫 Support | Create tickets, track status, FAQ section |
| 👤 Profile | 4-tab view: Edit info · Change password · My accounts · My loans |

### 🛡️ Admin Module (8 pages)
| Page | Features |
|------|----------|
| 📊 Dashboard | Financial overview, recent transactions, pending loans quick-approve |
| 👥 Users | Search, block/activate, view all with joined date & last login |
| 👤 User Detail | Full KYC + accounts + loans + tickets per user, role change |
| 💳 Accounts | Freeze/activate accounts, balance overview |
| 💸 Transactions | Net flow stats, all transactions with reversal info |
| 📄 Loans | Approve/reject with notification to user, pending alert |
| 🎫 Support | Respond to tickets, status tracking |

### ⚙️ Backend
- 7 JPA Models: User, Account, Transaction, Loan, Beneficiary, Notification, SupportTicket
- 7 Repositories with custom JPQL queries
- 7 Services with full business logic
- 4 Controllers: Auth, Dashboard, Admin, REST API
- Scheduled task: midnight daily limit reset
- CSV statement download
- Transaction reversal (Admin)

---

## 🛠️ Tech Stack
| Layer | Tech |
|-------|------|
| Backend | Java 17, Spring Boot 3.2 |
| Security | Spring Security 6, BCrypt |
| **Database** | **MySQL 8** (primary) |
| ORM | Spring Data JPA / Hibernate |
| Frontend | Thymeleaf + HTML5 + CSS3 + JS |
| Fonts | Space Grotesk + JetBrains Mono |
| Icons | Font Awesome 6.5 |

---

## 🗄️ MySQL Setup (Required)

### Step 1: Create database
```sql
CREATE DATABASE kartikdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Step 2: Update application.properties
File: `src/main/resources/application.properties`
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/kartikdb?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true
spring.datasource.username=root          # your MySQL username
spring.datasource.password=root          # your MySQL password
```

---

## ▶️ Run the Application

```bash
# Prerequisites: Java 17+, Maven 3.8+, MySQL 8 running

# 1. Extract the project
cd KartikATM

# 2. Run
mvn spring-boot:run

# 3. Open browser
http://localhost:8080
```

---

## 🔑 Demo Credentials

| Role | Username | Password | Info |
|------|----------|----------|------|
| 👑 Admin | `admin` | `admin123` | Full admin access |
| 👤 User 1 | `demo` | `demo123` | Rahul Kumar, Noida — 2 accounts, 10 txns, 1 loan |
| 👤 User 2 | `priya` | `priya123` | Priya Sharma, Pune — Current account |
| 👤 User 3 | `amit` | `amit123` | Amit Singh, Chennai — Savings account |

All demo users include pre-loaded: accounts, transactions, active loan, beneficiary, 3 notifications

---

## 📁 Project Structure

```
KartikATM/
├── pom.xml                              # Maven — MySQL driver
├── README.md
└── src/
    ├── main/
    │   ├── java/com/kartik/atm/
    │   │   ├── KartikAtmApplication.java
    │   │   ├── model/                   # 7 JPA entities
    │   │   │   ├── User.java            (roles, status, KYC)
    │   │   │   ├── Account.java         (ATM card, PIN, nominee)
    │   │   │   ├── Transaction.java     (all tx types, channels)
    │   │   │   ├── Loan.java            (6 types, EMI, tenure)
    │   │   │   ├── Beneficiary.java     (saved payees)
    │   │   │   ├── Notification.java    (banking alerts)
    │   │   │   └── SupportTicket.java   (customer support)
    │   │   ├── repository/              # 7 JPA repositories
    │   │   ├── service/                 # 7 service classes
    │   │   ├── controller/
    │   │   │   ├── AuthController.java       (login, register)
    │   │   │   ├── DashboardController.java  (all user pages)
    │   │   │   ├── AdminController.java      (all admin pages)
    │   │   │   └── ApiController.java        (REST endpoints)
    │   │   ├── config/
    │   │   │   ├── SecurityConfig.java       (Spring Security)
    │   │   │   ├── DataInitializer.java      (demo data)
    │   │   │   └── ScheduledTasks.java       (midnight limit reset)
    │   │   └── security/
    │   │       └── CustomUserDetailsService.java
    │   └── resources/
    │       ├── application.properties        # MySQL config
    │       ├── schema-mysql.sql              # DB setup script
    │       ├── static/
    │       │   ├── css/main.css              # Shared styles
    │       │   └── js/main.js                # Shared JS
    │       └── templates/
    │           ├── auth/        login.html, register.html
    │           ├── user/        8 user pages
    │           ├── admin/       8 admin pages
    │           └── error/       error.html
    └── test/
        └── resources/
            └── application-test.properties   # H2 for unit tests
```

---

## 🔗 REST API

| Method | URL | Auth | Description |
|--------|-----|------|-------------|
| GET | `/api/public/health` | Public | System health check |
| GET | `/api/user/balance/{id}` | User | Get account balance |
| POST | `/api/user/quick-transfer` | User | Fund transfer |

---

## 🌐 All URLs

| URL | Page |
|-----|------|
| `/login` | Login page |
| `/register` | Register |
| `/dashboard` | User dashboard |
| `/accounts` | Manage accounts + ATM card |
| `/transactions` | Deposit/withdraw/transfer + statement |
| `/loans` | Loans with EMI calculator |
| `/beneficiaries` | Saved payees |
| `/notifications` | Banking alerts |
| `/support` | Support tickets |
| `/profile` | Profile + password change |
| `/admin/dashboard` | Admin home |
| `/admin/users` | User management |
| `/admin/users/{id}` | User detail |
| `/admin/accounts` | Account management |
| `/admin/transactions` | Transaction log |
| `/admin/loans` | Loan approvals |
| `/admin/support` | Support center |

---

*KartikATM v3.0 — Built with Spring Boot 3.2 + MySQL 8*
