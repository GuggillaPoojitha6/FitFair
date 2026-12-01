# FitFair — Gym Membership Freeze, Extension & Dispute Management System

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.8-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3.3-purple.svg)](https://getbootstrap.com/)
[![Tests](https://img.shields.io/badge/JUnit%205%20Tests-20%20Passed-success.svg)]()
[![AI/ML Rule](https://img.shields.io/badge/Rule-100%25%20Conventional%20Java%20(Zero%20AI%2FML)-informational.svg)]()

---

## 1. Executive Summary & Problem Statement

Gym members routinely pay upfront fees for multi-month or annual memberships (e.g., 6 months, 12 months). However, unavoidable real-world circumstances—such as acute medical illness, surgery recovery, academic exams, corporate travel, or family emergencies—frequently prevent members from utilizing gym facilities for extended periods.

In standard gym operations, one of two friction points occurs:
1. **Unfair Forfeiture:** Members lose paid days without recourse, leading to dissatisfaction, bad reviews, and lost renewals.
2. **Arbitrary / Opaque Extensions:** Staff grant informal, unrecorded verbal promises or inconsistent extensions, creating revenue leaks, bookkeeping chaos, and disputes over actual expiry dates.

### The FitFair Solution
**FitFair** is an enterprise-grade, transparent, college-level major Java Full Stack web application designed to solve this exact problem. FitFair standardizes membership freeze requests through explicit policy enforcement, computes mathematically rigorous calendar-day expiry extensions, maintains an immutable tamper-proof audit trail (`MembershipHistory`), and provides an integrated dispute resolution workflow.

> **Absolute Architectural Mandate:** FitFair contains **zero AI/ML components, zero LLMs, zero chatbots, and zero generative heuristics**. All business decisions, eligibility checks, and date adjustments are governed purely by explicit conventional Java logic, transactional ACID database invariants, and role-based access control.

---

## 2. Technology Stack & Architectural Decisions

### 2.1 Backend
- **Language:** Java 21 (LTS)
- **Framework:** Spring Boot 3.3.8
- **Web Layer:** Spring Web MVC (`@RestController`)
- **Persistence:** Spring Data JPA / Hibernate ORM 6.5.x
- **Security:** Spring Security 6.3.x (BCrypt hashing, Session-based authentication, Role-based endpoint authorization)
- **Validation:** Jakarta Bean Validation (`@Valid`, `@NotNull`, `@FutureOrPresent`, `@Size`)
- **Testing:** JUnit 5, Mockito, Spring Boot Test (`@SpringBootTest`, `MockMvc`)
- **Build & Dependency Management:** Apache Maven 3.9+

### 2.2 Database
- **Engine:** MySQL 8.0
- **Database Name:** `fitfair_db`
- **Dialect:** `org.hibernate.dialect.MySQLDialect`
- **Connection Pool:** HikariCP
- **Test Database:** In-memory H2 (MySQL Mode) for rapid, isolated test execution

### 2.3 Frontend & Integration
- **Markup & Styling:** HTML5, CSS3 (Custom Navy/Teal Theme), Bootstrap 5.3.3
- **Scripting:** Vanilla JavaScript (ES6+ Modules, async/await Fetch API)
- **Icons:** Bootstrap Icons 1.11.3
- **Authentication:** HTTP Session Cookie (`FITFAIR_SESSION`) with `SameSite=Lax` and `HttpOnly` protection
- **Data Exchange:** Pure JSON REST APIs with unified response wrapper `ApiResponse<T>`

---

## 3. High-Level System Architecture

```mermaid
flowchart TD
    subgraph ClientLayer["Frontend Layer (HTML5, Bootstrap 5, Vanilla JS)"]
        UI_Public["Public Pages\n(index.html, login.html, register.html)"]
        UI_Member["Member Dashboard\n(membership, freeze-requests, disputes)"]
        UI_Staff["Staff Dashboard\n(pending-requests, review, dispute-resolution)"]
        UI_Admin["Admin Dashboard\n(users, policies, audit-history, stats)"]
    end

    subgraph SecurityFilter["Spring Security Filter Chain"]
        AuthFilter["Session Authentication & BCrypt Password Checker"]
        RoleGuard{"Role Guard\n(ROLE_MEMBER, ROLE_STAFF, ROLE_ADMIN)"}
    end

    subgraph ControllerLayer["Spring REST Controllers (@RestController)"]
        C_Auth["AuthController (/api/auth)"]
        C_Member["MembershipController (/api/memberships)"]
        C_Freeze["FreezeController (/api/freezes)"]
        C_Staff["StaffController (/api/staff)"]
        C_Dispute["DisputeController (/api/disputes)"]
        C_Admin["AdminController (/api/admin)"]
        C_Advice["GlobalExceptionHandler (@RestControllerAdvice)"]
    end

    subgraph ServiceLayer["Business Logic Layer (@Service, @Transactional)"]
        S_Auth["AuthService"]
        S_Member["MembershipService"]
        S_Freeze["FreezeService\n(Inclusive Date Math & Policy Validation)"]
        S_Staff["StaffService"]
        S_Dispute["DisputeService"]
        S_Admin["AdminService"]
        S_Dash["DashboardService\n(Live DB Aggregations)"]
    end

    subgraph RepoLayer["Spring Data JPA Repositories (@Repository)"]
        R_User["UserRepository"]
        R_Mem["MembershipRepository"]
        R_Frz["FreezeRequestRepository"]
        R_Hist["MembershipHistoryRepository"]
        R_Pol["FreezePolicyRepository"]
        R_Disp["DisputeRepository"]
    end

    subgraph DatabaseLayer["MySQL 8.0 Database (fitfair_db)"]
        DB[(fitfair_db)]
    end

    UI_Public & UI_Member & UI_Staff & UI_Admin -->|HTTP Fetch + JSON| AuthFilter
    AuthFilter --> RoleGuard
    RoleGuard --> ControllerLayer
    ControllerLayer --> ServiceLayer
    ServiceLayer --> RepoLayer
    RepoLayer --> DatabaseLayer
```

---

## 4. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o{ MEMBERSHIPS : "subscribes"
    USERS ||--o{ FREEZE_REQUESTS : "submits"
    USERS ||--o{ FREEZE_REQUESTS : "decides (staff)"
    USERS ||--o{ DISPUTES : "raises"
    USERS ||--o{ DISPUTES : "resolves (staff)"
    USERS ||--o{ MEMBERSHIP_HISTORY : "actor"
    MEMBERSHIPS ||--o{ FREEZE_REQUESTS : "applies_to"
    MEMBERSHIPS ||--o{ MEMBERSHIP_HISTORY : "tracks_audit"
    FREEZE_REQUESTS ||--o{ DISPUTES : "references"

    USERS {
        bigint id PK
        varchar username UK
        varchar password
        varchar full_name
        varchar email UK
        varchar phone
        enum role "ROLE_MEMBER, ROLE_STAFF, ROLE_ADMIN"
        boolean active
        datetime created_at
    }

    MEMBERSHIPS {
        bigint id PK
        varchar membership_number UK
        bigint user_id FK
        varchar plan_name
        date start_date
        date original_expiry_date
        date expiry_date
        enum status "ACTIVE, FROZEN, EXPIRED, CANCELLED"
        int total_freeze_days_used
        int days_extended
        datetime created_at
        datetime updated_at
    }

    FREEZE_REQUESTS {
        bigint id PK
        varchar request_number UK
        bigint user_id FK
        bigint membership_id FK
        date start_date
        date end_date
        int requested_days
        varchar reason
        varchar supporting_document_note
        enum status "PENDING, APPROVED, REJECTED, CANCELLED"
        datetime submission_timestamp
        varchar staff_decision_remarks
        datetime decision_timestamp
        bigint decided_by_user_id FK
    }

    MEMBERSHIP_HISTORY {
        bigint id PK
        bigint membership_id FK
        date previous_expiry_date
        date new_expiry_date
        int days_added
        enum action_type "INITIAL_CREATION, FREEZE_APPROVED, MANUAL_EXTENSION, POLICY_ADJUSTMENT, STATUS_CHANGE"
        varchar explanation
        bigint actor_user_id FK
        datetime timestamp
    }

    FREEZE_POLICIES {
        bigint id PK
        varchar policy_name
        int max_freeze_days_per_request
        int max_total_freeze_days_per_membership
        int min_advance_notice_days
        boolean supporting_document_required
        boolean allow_member_cancellation
        datetime updated_at
        varchar updated_by
    }

    DISPUTES {
        bigint id PK
        varchar dispute_number UK
        bigint member_user_id FK
        bigint freeze_request_id FK
        varchar title
        varchar description
        enum status "OPEN, UNDER_REVIEW, RESOLVED, REJECTED"
        datetime submission_timestamp
        bigint assigned_staff_user_id FK
        varchar resolution_remarks
        datetime resolution_timestamp
    }
```

---

## 5. Freeze Calculation & Expiry-Date Extension Algorithm

FitFair follows explicit, unambiguous calendar-day mathematics conforming to ISO-8601 rules.

### 5.1 Inclusive Calendar-Day Calculation
In human gym policies, a freeze requested from **November 1 through November 7** must credit **7 full calendar days** (both start and end dates are inclusive).

The Java implementation uses `java.time.temporal.ChronoUnit`:
```java
long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
```

### 5.2 Expiry Date Extension Formula
When staff approve a pending freeze request with $D$ approved days:
$$\text{New Expiry Date} = \text{Current Expiry Date} + D\text{ days}$$
$$\text{Cumulative Freeze Days Used} = \text{Previous Used Days} + D$$
$$\text{Cumulative Days Extended} = \text{Previous Days Extended} + D$$

### 5.3 Edge Case & Boundary Handling
1. **Month Boundaries:** Adding days across 28, 30, and 31-day months (e.g. adding 14 days to February 20) uses `LocalDate.plusDays()`, which safely resolves to March 6 (or March 5 in a leap year).
2. **Leap Years:** Fully respected by `java.time.LocalDate` (e.g., Feb 29 in leap years is handled without truncation).
3. **Repeated Freezes:** Successive approvals cumulatively advance `expiryDate` while preserving `originalExpiryDate` for lifetime auditability.
4. **Overlapping Request Prevention:**
   A new freeze request is rejected if there exists another PENDING or APPROVED request for that membership satisfying:
   $$\text{request.startDate} \le \text{existing.endDate} \quad \text{AND} \quad \text{request.endDate} \ge \text{existing.startDate}$$
5. **Advance Notice Requirement:**
   $$\text{startDate} \ge \text{today} + \text{minAdvanceNoticeDays}$$
6. **Policy Allowance Caps:**
   - Single request cap: $\text{requestedDays} \le \text{policy.maxFreezeDaysPerRequest}$
   - Cumulative allowance cap: $\text{membership.totalFreezeDaysUsed} + \text{requestedDays} \le \text{policy.maxTotalFreezeDaysPerMembership}$
7. **Immutable Audit Entry:**
   Every approval automatically appends a record to `membership_history` inside the same database transaction (`@Transactional`). If either step fails, the entire transaction rolls back.

---

## 6. Security & Invariant Enforcement

1. **Role-Based Authorization:**
   - Public: `/`, `/index.html`, `/login.html`, `/register.html`, `/api/auth/login`, `/api/auth/register`
   - Member: `/member/**`, `/api/memberships/me`, `/api/freezes/**`, `/api/disputes/**`
   - Staff: `/staff/**`, `/api/staff/**`
   - Admin: `/admin/**`, `/api/admin/**`
2. **Insecure Direct Object Reference (IDOR) Defense:**
   All member queries explicitly verify ownership:
   ```java
   if (!record.getUser().getId().equals(currentUser.getId())) {
       throw new ForbiddenException("Access denied: You are not authorized to view this record.");
   }
   ```
3. **Public Registration Role Escalation Prevention:**
   Public `/api/auth/register` unconditionally forces `user.setRole(Role.ROLE_MEMBER)`. Staff and Admin accounts can only be provisioned by authenticated Administrators through `/api/admin/staff`.
4. **Zero Password Leakage:**
   `UserDto` strictly omits `password` or any password hashes. Passwords are never returned in JSON payloads.
5. **No Self-Approval:**
   Staff members who hold gym memberships are explicitly prohibited from approving or rejecting their own freeze requests.
6. **Audit Immutability:**
   There are no `DELETE` or `PUT` endpoints for `MembershipHistory`. Audit rows are write-once and permanently immutable.

---

## 7. Project Directory Structure

```
fitfair/
├── backend/
│   ├── pom.xml
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/fitfair/
│   │   │   │   ├── FitFairApplication.java
│   │   │   │   ├── config/
│   │   │   │   │   ├── DataInitializer.java        # DB seeder (Admin, Staff, Member, Policy)
│   │   │   │   │   └── WebConfig.java              # Static resource handler mappings
│   │   │   │   ├── controller/
│   │   │   │   │   ├── AdminController.java        # /api/admin/*
│   │   │   │   │   ├── AuthController.java         # /api/auth/*
│   │   │   │   │   ├── DisputeController.java      # /api/disputes/*
│   │   │   │   │   ├── FreezeController.java       # /api/freezes/*
│   │   │   │   │   ├── MembershipController.java   # /api/memberships/*
│   │   │   │   │   └── StaffController.java        # /api/staff/*
│   │   │   │   ├── dto/                            # Data Transfer Objects & ApiResponse<T>
│   │   │   │   ├── entity/                         # JPA Entities (User, Membership, etc.)
│   │   │   │   ├── enums/                          # Role, Status, ActionType enums
│   │   │   │   ├── exception/                      # GlobalExceptionHandler & custom exceptions
│   │   │   │   ├── repository/                     # Spring Data JPA Repositories
│   │   │   │   ├── security/                       # SecurityConfig, CustomUserDetailsService
│   │   │   │   └── service/                        # Transactional Business Services
│   │   │   └── resources/
│   │   │       ├── application.properties          # MySQL configuration
│   │   │       └── static/                         # Frontend served directly by Spring Boot
│   │   │           ├── index.html
│   │   │           ├── login.html
│   │   │           ├── register.html
│   │   │           ├── css/styles.css
│   │   │           ├── js/api.js, auth.js
│   │   │           ├── member/ (dashboard, membership, request-freeze, freeze-history, disputes)
│   │   │           ├── staff/ (dashboard, pending-requests, request-details, disputes)
│   │   │           └── admin/ (dashboard, users, memberships, policies, audit-history)
│   │   └── test/
│   │       ├── java/com/fitfair/
│   │       │   ├── controller/IntegrationFlowTest.java  # Full E2E lifecycle test
│   │       │   └── service/                             # AuthServiceTest, FreezeServiceTest, DisputeServiceTest
│   │       └── resources/
│   │           └── application.properties          # Fast H2 in-memory test configuration
│   └── target/
└── frontend/                                       # Standalone copy of frontend web files
    ├── index.html, login.html, register.html
    ├── css/styles.css
    ├── js/api.js, auth.js
    ├── member/
    ├── staff/
    └── admin/
```

---

## 8. REST API Reference

### 8.1 Authentication Endpoints (`/api/auth`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register new member (enforces `ROLE_MEMBER`) |
| `POST` | `/api/auth/login` | Public | Authenticate username/password and initialize session |
| `POST` | `/api/auth/logout` | Authenticated | Invalidate session and clear security context |
| `GET` | `/api/auth/me` | Authenticated | Retrieve current user profile (no passwords) |

### 8.2 Membership Endpoints (`/api/memberships`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/memberships/me` | Member | Retrieve member's active membership with dates |
| `GET` | `/api/memberships/my-all` | Member | Retrieve all membership subscriptions for member |
| `GET` | `/api/memberships/{id}` | Member/Staff/Admin | Retrieve membership by ID (IDOR protected) |
| `GET` | `/api/memberships/{id}/history` | Member/Staff/Admin | Retrieve immutable audit timeline for membership |

### 8.3 Freeze Request Endpoints (`/api/freezes`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/freezes` | Member | Submit new freeze request with date & policy validation |
| `GET` | `/api/freezes/my-requests` | Member | List current member's freeze requests |
| `GET` | `/api/freezes/{id}` | Member/Staff/Admin | View freeze request details (IDOR protected) |
| `POST` | `/api/freezes/{id}/cancel` | Member | Cancel pending freeze request (if allowed by policy) |
| `GET` | `/api/freezes/policy` | Authenticated | View active freeze policy parameters |

### 8.4 Staff Endpoints (`/api/staff`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/staff/dashboard` | Staff | Live operational statistics for gym staff |
| `GET` | `/api/staff/freezes/pending`| Staff | List all pending freeze requests |
| `GET` | `/api/staff/freezes` | Staff | List all freeze requests across gym |
| `POST` | `/api/staff/freezes/{id}/approve` | Staff | Approve freeze, extend expiry date, record history |
| `POST` | `/api/staff/freezes/{id}/reject` | Staff | Reject freeze with mandatory explanation |
| `GET` | `/api/staff/disputes` | Staff | View disputes raised by gym members |
| `POST` | `/api/staff/disputes/{id}/assign` | Staff | Self-assign dispute for review |
| `POST` | `/api/staff/disputes/{id}/resolve` | Staff | Mark dispute RESOLVED or REJECTED with remarks |

### 8.5 Dispute Endpoints (`/api/disputes`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/disputes` | Member | Raise dispute regarding a freeze decision or date |
| `GET` | `/api/disputes/mine` | Member | List current member's filed disputes |
| `GET` | `/api/disputes/{id}` | Member/Staff/Admin | View dispute details (IDOR protected) |

### 8.6 Admin Endpoints (`/api/admin`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/admin/dashboard` | Admin | Comprehensive system-wide statistics |
| `GET` | `/api/admin/users` | Admin | List all registered users |
| `POST` | `/api/admin/staff` | Admin | Create new Staff account |
| `PUT` | `/api/admin/users/{id}/toggle-active` | Admin | Activate or deactivate account access |
| `GET` | `/api/admin/memberships` | Admin | View all gym memberships |
| `GET` | `/api/admin/policies` | Admin | Retrieve current freeze policy |
| `PUT` | `/api/admin/policies` | Admin | Update freeze policy limits & rules |
| `GET` | `/api/admin/audit-history` | Admin | View complete immutable system audit log |

---

## 9. Installation & Setup Guide

### 9.1 Prerequisites
- **JDK 21 or higher** (Oracle JDK or OpenJDK)
- **Apache Maven 3.9+**
- **MySQL Server 8.0+** running on `localhost:3306`
- Modern web browser (Chrome, Edge, Firefox)

### 9.2 MySQL Database Configuration
1. Open MySQL Command Line or Workbench:
   ```sql
   CREATE DATABASE fitfair_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Verify MySQL credentials in `backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/fitfair_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=root6
   ```
   *(You can override the password via environment variable `SPRING_DATASOURCE_PASSWORD=your_password`)*

### 9.3 Build and Run the Backend
Open a terminal in the `backend/` directory:
```bash
cd backend
mvn clean install
mvn spring-boot:run
```
Upon startup:
- Spring Boot starts on `http://localhost:8080`.
- Hibernate generates all database tables in `fitfair_db`.
- `DataInitializer` seeds default policies, users, memberships, sample freeze requests, and history records.

### 9.4 Accessing the Web Application
Open your web browser and navigate to:
```
http://localhost:8080
```
- Direct access to home: `http://localhost:8080/index.html`
- Login page: `http://localhost:8080/login.html`

---

## 10. Default Demo Accounts

The database comes pre-seeded with ready-to-test accounts representing all three roles. Quick-fill credentials buttons are built directly into the login screen:

| Role | Username | Password | Full Name | Purpose |
|---|---|---|---|---|
| **MEMBER** | `member` | `member123` | John Doe | Member with Annual Elite Gold plan & pending request |
| **MEMBER** | `alice` | `alice123` | Alice Smith | Member with approved 14-day freeze & extended expiry |
| **STAFF** | `staff` | `staff123` | Sarah Staff | Gym Staff reviewing pending requests & resolving disputes |
| **ADMIN** | `admin` | `admin123` | Gym Administrator | System Admin managing users, policies & global audit trail |

---

## 11. End-to-End Workflow Demonstrations

### Workflow 1: Member Requests Freeze $\to$ Staff Approves $\to$ Expiry Extended
1. Log in as **`member`** (`member123`).
2. Navigate to **Request Freeze** (`/member/request-freeze.html`).
3. Select dates (e.g. `2026-11-20` to `2026-11-26` = 7 calendar days). Observe live calendar math and projected new expiry preview.
4. Enter reason: `"University final exam preparation"` and submit.
5. Log out and log in as **`staff`** (`staff123`).
6. Navigate to **Pending Requests** (`/staff/pending-requests.html`). Click **Review & Decide**.
7. Review the member's current expiry date (`2027-01-01`), requested days (`7`), and projected expiry (`2027-01-08`).
8. Enter decision remarks: `"Approved per academic exam schedule"` and click **Approve Request**.
9. Log in as **`member`** again $\to$ visit **Membership Details** (`/member/membership.html`).
10. Confirm:
    - Expiry date is now **`2027-01-08`** (7 days added).
    - Status is **ACTIVE**.
    - **Membership History Timeline** contains a new immutable entry with action `FREEZE_APPROVED`.

### Workflow 2: Member Raises Dispute $\to$ Staff Resolves
1. As **`member`**, navigate to **Disputes** (`/member/disputes.html`).
2. Click **Raise Dispute**, enter title `"Dispute over missing freeze days"`, link to freeze request `FRZ-2026-0001`, and submit.
3. Log in as **`staff`** $\to$ visit **Disputes** (`/staff/disputes.html`).
4. Click **Assign to Me** to move the dispute to `UNDER_REVIEW`.
5. Click **Resolve Dispute**, enter remarks: `"Adjusted policy and credited missing 3 days manually"`, and select **RESOLVED**.
6. The member can view the resolution status and staff remarks on their dispute portal.

---

## 12. Automated Testing Suite

FitFair contains a comprehensive, rigorous automated test suite covering unit, business logic, security, and end-to-end integration flows.

### 12.1 Running Tests
```bash
cd backend
mvn test
```

### 12.2 Test Results Summary (20 Tests Passed, 0 Failures)
- **`FreezeServiceTest` (12 Tests):**
  - `testCreateFreezeRequest_InvalidDateRange_ThrowsBadRequest` (Start date > end date rejected)
  - `testCreateFreezeRequest_AdvanceNoticeViolation_ThrowsBadRequest` (Notice rule enforced)
  - `testCreateFreezeRequest_ExceedsMaxDaysPerRequest_ThrowsBadRequest` (Cap per request checked)
  - `testCreateFreezeRequest_ExceedsTotalFreezeAllowance_ThrowsBadRequest` (Cumulative cap checked)
  - `testCreateFreezeRequest_OverlappingRequest_ThrowsConflict` (Overlapping dates rejected)
  - `testCreateFreezeRequest_Success_PendingStatus` (Expiry unaffected during pending status)
  - `testApproveFreezeRequest_Success_AddsExactCalendarDays` (Atomic expiry extension verified)
  - `testApproveFreezeRequest_LeapYearAndMonthBoundary_Calculation` (Boundary math validated)
  - `testApproveFreezeRequest_StaffSelfApproval_ThrowsForbidden` (Self-approval blocked)
  - `testApproveFreezeRequest_AlreadyDecided_ThrowsBadRequest` (Double-decision blocked)
  - `testRejectFreezeRequest_RequiresMandatoryRemarks_PreservesExpiry` (Rejection preserves expiry)
  - `testGetFreezeRequestById_IDORProtection_ThrowsForbidden` (Cross-member access blocked)
- **`AuthServiceTest` (3 Tests):**
  - `testRegister_HashesPasswordWithBCrypt_AndEnforcesMemberRole` (BCrypt + role safety)
  - `testRegister_DuplicateUsername_ThrowsConflict`
  - `testRegister_DuplicateEmail_ThrowsConflict`
- **`DisputeServiceTest` (4 Tests):**
  - `testCreateDispute_Success`
  - `testCreateDispute_OtherMemberFreeze_ThrowsForbidden` (IDOR defense)
  - `testResolveDispute_Success_WithRemarks`
  - `testResolveDispute_MissingRemarks_ThrowsBadRequest`
- **`IntegrationFlowTest` (1 Full E2E Flow):**
  - Executes full user lifecycle: Register $\to$ Login $\to$ Fetch Membership $\to$ Submit Freeze $\to$ Staff Login $\to$ Staff Review & Approve $\to$ Expiry Update Verification $\to$ Audit Log Generation $\to$ Member Dispute $\to$ Staff Resolution.

---

## 13. Academic Rigor & Future Enhancements (Non-AI)

### Academic Rigor Checklist
- [x] Clean layered architecture (Controller $\to$ Service $\to$ Repository $\to$ Database)
- [x] Strict Separation of Concerns (Business logic solely inside `@Service`)
- [x] Constructor-based dependency injection throughout
- [x] Strong entity relationships and foreign key integrity
- [x] DTOs with Jakarta Bean Validation for all input boundaries
- [x] Centralized error handling via `@RestControllerAdvice`
- [x] Strict compliance with **Absolute NO-AI/ML Rule**

### Future Enhancements (Conventional Java Engineering)
1. **Automated PDF Audit Statement Generator:** Generate downloadable PDF statements of membership freeze history using iText or Apache PDFBox.
2. **Email & SMS Notifications:** Integrate JavaMailSender / Twilio for transactional alerts when a freeze request is approved or rejected.
3. **Multi-Branch Gym Support:** Add a `Branch` entity allowing gym franchises to operate separate membership policies across multiple physical locations.
4. **Barcode/QR Access Integration:** Automatically sync active membership status and revised expiry dates with physical turnstile gate access controllers via REST webhooks.

---

## 14. License

This project was developed as a college-level major project for academic demonstration and gym membership operations. Distributed under the MIT License.
