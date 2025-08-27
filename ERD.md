# Omni Channel Finance Management System - Entity Relationship Diagram (ERD)

## Database Schema Overview

The Omni Channel Finance Management System consists of 8 main entities that work together to provide comprehensive financial management capabilities with maker-checker approval workflows.

## Entities and Relationships

### 1. **USERS** (Central Entity)
Primary table for all system users including customers, admins, makers, and checkers.

**Fields:**
- `id` (PK) - BIGINT (Auto-generated)
- `user_id` - VARCHAR(20) UNIQUE (Business identifier)
- `first_name` - VARCHAR(50) NOT NULL
- `last_name` - VARCHAR(50) NOT NULL
- `email` - VARCHAR(255) UNIQUE NOT NULL
- `password_hash` - VARCHAR(255) NOT NULL
- `phone_number` - VARCHAR(255) NOT NULL
- `role` - ENUM('CUSTOMER', 'ADMIN', 'MAKER', 'CHECKER') NOT NULL
- `status` - ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'LOCKED') NOT NULL
- `created_at` - TIMESTAMP NOT NULL
- `updated_at` - TIMESTAMP

**Relationships:**
- One-to-Many with ACCOUNTS (user_id → accounts.user_id)
- One-to-Many with PORTFOLIOS (user_id → portfolios.user_id)
- One-to-Many with NOTIFICATION_PREFERENCES (user_id → notification_preferences.user_id)
- One-to-Many with LOGIN_PREFERENCES (user_id → login_preferences.user_id)
- One-to-Many with DIGITAL_TOKEN_PREFERENCES (user_id → digital_token_preferences.user_id)
- One-to-Many with PENDING_REQUESTS as Maker (user_id → pending_requests.maker_id)
- One-to-Many with PENDING_REQUESTS as Checker (user_id → pending_requests.checker_id)
- One-to-Many with APPROVAL_WORKFLOWS as Default Approver (user_id → approval_workflows.default_approver_id)

---

### 2. **ACCOUNTS**
Financial accounts belonging to users (savings, checking, investment, etc.).

**Fields:**
- `id` (PK) - BIGINT (Auto-generated)
- `account_number` - VARCHAR(255) UNIQUE NOT NULL
- `account_name` - VARCHAR(255) NOT NULL
- `type` - ENUM('SAVINGS', 'CHECKING', 'INVESTMENT', 'CREDIT', 'LOAN', 'FIXED_DEPOSIT') NOT NULL
- `balance` - DECIMAL(19,2) NOT NULL
- `available_balance` - DECIMAL(19,2) NOT NULL
- `currency` - VARCHAR(255) NOT NULL
- `status` - ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'CLOSED', 'FROZEN') NOT NULL
- `user_id` (FK) - BIGINT NOT NULL → USERS.id
- `created_at` - TIMESTAMP NOT NULL
- `updated_at` - TIMESTAMP

**Relationships:**
- Many-to-One with USERS (user_id → users.id)

---

### 3. **PORTFOLIOS**
Investment portfolios for tracking financial assets and performance.

**Fields:**
- `id` (PK) - BIGINT (Auto-generated)
- `portfolio_name` - VARCHAR(255) NOT NULL
- `description` - TEXT
- `type` - ENUM('EQUITY', 'BONDS', 'MUTUAL_FUNDS', 'ETF', 'MIXED', 'RETIREMENT', 'SAVINGS') NOT NULL
- `total_value` - DECIMAL(19,2) NOT NULL
- `total_cost` - DECIMAL(19,2) NOT NULL
- `total_gain_loss` - DECIMAL(19,2)
- `performance_percentage` - DECIMAL(5,2)
- `currency` - VARCHAR(255) NOT NULL
- `status` - ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'CLOSED') NOT NULL
- `user_id` (FK) - BIGINT NOT NULL → USERS.id
- `created_at` - TIMESTAMP NOT NULL
- `updated_at` - TIMESTAMP

**Relationships:**
- Many-to-One with USERS (user_id → users.id)

---

### 4. **NOTIFICATION_PREFERENCES**
User preferences for different types of notifications and channels.

**Fields:**
- `id` (PK) - BIGINT (Auto-generated)
- `user_id` (FK) - BIGINT NOT NULL → USERS.id
- `type` - ENUM('SECURITY', 'TRANSACTION', 'ACCOUNT_UPDATE', 'PORTFOLIO_PERFORMANCE', 'MARKETING', 'SYSTEM_MAINTENANCE', 'PAYMENT_DUE', 'STATEMENT_READY') NOT NULL
- `channel` - ENUM('EMAIL', 'SMS', 'PUSH_NOTIFICATION', 'IN_APP', 'PHONE_CALL') NOT NULL
- `enabled` - BOOLEAN NOT NULL
- `marketing_opt_in` - BOOLEAN NOT NULL
- `security_alerts` - BOOLEAN NOT NULL
- `transaction_alerts` - BOOLEAN NOT NULL
- `account_alerts` - BOOLEAN NOT NULL
- `portfolio_alerts` - BOOLEAN NOT NULL
- `created_at` - TIMESTAMP NOT NULL
- `updated_at` - TIMESTAMP

**Relationships:**
- Many-to-One with USERS (user_id → users.id)

---

### 5. **LOGIN_PREFERENCES**
User authentication preferences and security settings.

**Fields:**
- `id` (PK) - BIGINT (Auto-generated)
- `user_id` (FK) - BIGINT NOT NULL → USERS.id
- `primary_method` - ENUM('USERNAME_PASSWORD', 'EMAIL_PASSWORD', 'PHONE_PASSWORD', 'TOUCH_ID', 'FACE_ID', 'FINGERPRINT', 'VOICE_RECOGNITION', 'SMS_OTP', 'EMAIL_OTP', 'HARDWARE_TOKEN', 'SOFTWARE_TOKEN', 'QR_CODE', 'SOCIAL_LOGIN', 'CERTIFICATE_BASED') NOT NULL
- `secondary_method` - ENUM (same as primary_method)
- `two_factor_enabled` - BOOLEAN NOT NULL
- `biometric_enabled` - BOOLEAN NOT NULL
- `remember_device` - BOOLEAN NOT NULL
- `session_timeout_minutes` - INTEGER NOT NULL
- `require_password_change` - BOOLEAN NOT NULL
- `password_expires_at` - TIMESTAMP
- `last_password_change` - TIMESTAMP
- `max_login_attempts` - INTEGER NOT NULL
- `account_locked_until` - TIMESTAMP
- `created_at` - TIMESTAMP NOT NULL
- `updated_at` - TIMESTAMP

**Relationships:**
- Many-to-One with USERS (user_id → users.id)

---

### 6. **DIGITAL_TOKEN_PREFERENCES**
Digital token settings for enhanced authentication methods.

**Fields:**
- `id` (PK) - BIGINT (Auto-generated)
- `user_id` (FK) - BIGINT NOT NULL → USERS.id
- `token_type` - ENUM('HARDWARE_TOKEN', 'SOFTWARE_TOKEN', 'SMS_TOKEN', 'EMAIL_TOKEN', 'PUSH_NOTIFICATION', 'BIOMETRIC_FINGERPRINT', 'BIOMETRIC_FACE', 'BIOMETRIC_VOICE', 'QR_CODE', 'NFC_TOKEN') NOT NULL
- `enabled` - BOOLEAN NOT NULL
- `default_token` - BOOLEAN NOT NULL
- `device_id` - TEXT
- `token_identifier` - TEXT
- `last_used` - TIMESTAMP
- `expires_at` - TIMESTAMP
- `status` - ENUM('ACTIVE', 'INACTIVE', 'EXPIRED', 'REVOKED', 'SUSPENDED') NOT NULL
- `created_at` - TIMESTAMP NOT NULL
- `updated_at` - TIMESTAMP

**Relationships:**
- Many-to-One with USERS (user_id → users.id)

---

### 7. **PENDING_REQUESTS**
Maker-Checker workflow requests for approval-based operations.

**Fields:**
- `id` (PK) - BIGINT (Auto-generated)
- `request_id` - VARCHAR(255) UNIQUE NOT NULL
- `maker_id` (FK) - BIGINT NOT NULL → USERS.id
- `checker_id` (FK) - BIGINT → USERS.id
- `request_type` - ENUM('USER_MANAGEMENT', 'ACCOUNT_MANAGEMENT', 'PORTFOLIO_MANAGEMENT', 'PREFERENCE_UPDATE', 'SYSTEM_CONFIGURATION', 'BULK_OPERATION') NOT NULL
- `status` - ENUM('PENDING', 'APPROVED', 'REJECTED', 'EXPIRED', 'CANCELLED') NOT NULL
- `entity_type` - VARCHAR(255) NOT NULL
- `entity_id` - VARCHAR(255) NOT NULL
- `action_type` - ENUM('CREATE', 'UPDATE', 'DELETE', 'ACTIVATE', 'DEACTIVATE', 'SUSPEND', 'RESTORE') NOT NULL
- `original_data` - TEXT
- `new_data` - TEXT
- `reason` - TEXT
- `checker_comments` - TEXT
- `submitted_at` - TIMESTAMP NOT NULL
- `reviewed_at` - TIMESTAMP
- `expires_at` - TIMESTAMP
- `created_at` - TIMESTAMP NOT NULL
- `updated_at` - TIMESTAMP

**Relationships:**
- Many-to-One with USERS as Maker (maker_id → users.id)
- Many-to-One with USERS as Checker (checker_id → users.id)

---

### 8. **APPROVAL_WORKFLOWS**
Configuration for approval workflows and business rules.

**Fields:**
- `id` (PK) - BIGINT (Auto-generated)
- `workflow_name` - VARCHAR(255) NOT NULL
- `description` - TEXT
- `workflow_type` - ENUM('SIMPLE_APPROVAL', 'MULTI_LEVEL_APPROVAL', 'PARALLEL_APPROVAL', 'ESCALATION_APPROVAL', 'AUTO_APPROVAL', 'CONDITIONAL_APPROVAL') NOT NULL
- `entity_type` - VARCHAR(255) NOT NULL
- `action_type` - ENUM('CREATE', 'UPDATE', 'DELETE', 'ACTIVATE', 'DEACTIVATE', 'SUSPEND', 'RESTORE', 'TRANSFER', 'APPROVE', 'REJECT') NOT NULL
- `requires_approval` - BOOLEAN NOT NULL
- `approver_count` - INTEGER NOT NULL
- `timeout_hours` - INTEGER NOT NULL
- `auto_approve_on_timeout` - BOOLEAN NOT NULL
- `priority` - ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') NOT NULL
- `default_approver_id` (FK) - BIGINT → USERS.id
- `is_active` - BOOLEAN NOT NULL
- `created_at` - TIMESTAMP NOT NULL
- `updated_at` - TIMESTAMP

**Relationships:**
- Many-to-One with USERS as Default Approver (default_approver_id → users.id)

---

## Visual ERD Representation

```
                                    ┌─────────────────┐
                                    │      USERS      │
                                    │  (Central Hub)  │
                                    │─────────────────│
                                    │ id (PK)         │
                                    │ user_id (UK)    │
                                    │ first_name      │
                                    │ last_name       │
                                    │ email (UK)      │
                                    │ password_hash   │
                                    │ phone_number    │
                                    │ role            │
                                    │ status          │
                                    │ created_at      │
                                    │ updated_at      │
                                    └─────────┬───────┘
                                              │
                    ┌─────────────────────────┼─────────────────────────┐
                    │                         │                         │
            ┌───────▼─────────┐     ┌─────────▼─────────┐     ┌─────────▼─────────┐
            │    ACCOUNTS     │     │    PORTFOLIOS     │     │ NOTIFICATION_     │
            │─────────────────│     │─────────────────  │     │  PREFERENCES      │
            │ id (PK)         │     │ id (PK)           │     │─────────────────  │
            │ account_number  │     │ portfolio_name    │     │ id (PK)           │
            │ account_name    │     │ description       │     │ user_id (FK)      │
            │ type            │     │ type              │     │ type              │
            │ balance         │     │ total_value       │     │ channel           │
            │ available_bal   │     │ total_cost        │     │ enabled           │
            │ currency        │     │ total_gain_loss   │     │ marketing_opt_in  │
            │ status          │     │ performance_%     │     │ security_alerts   │
            │ user_id (FK)    │     │ currency          │     │ transaction_alerts│
            │ created_at      │     │ status            │     │ account_alerts    │
            │ updated_at      │     │ user_id (FK)      │     │ portfolio_alerts  │
            └─────────────────┘     │ created_at        │     │ created_at        │
                                    │ updated_at        │     │ updated_at        │
                                    └───────────────────┘     └───────────────────┘
                    
                    ┌─────────────────────────┼─────────────────────────┐
                    │                         │                         │
            ┌───────▼─────────┐     ┌─────────▼─────────┐     ┌─────────▼─────────┐
            │ LOGIN_          │     │ DIGITAL_TOKEN_    │     │ PENDING_REQUESTS  │
            │ PREFERENCES     │     │ PREFERENCES       │     │─────────────────  │
            │─────────────────│     │─────────────────  │     │ id (PK)           │
            │ id (PK)         │     │ id (PK)           │     │ request_id (UK)   │
            │ user_id (FK)    │     │ user_id (FK)      │     │ maker_id (FK)     │
            │ primary_method  │     │ token_type        │     │ checker_id (FK)   │
            │ secondary_method│     │ enabled           │     │ request_type      │
            │ two_factor_en   │     │ default_token     │     │ status            │
            │ biometric_en    │     │ device_id         │     │ entity_type       │
            │ remember_device │     │ token_identifier  │     │ entity_id         │
            │ session_timeout │     │ last_used         │     │ action_type       │
            │ require_pwd_ch  │     │ expires_at        │     │ original_data     │
            │ pwd_expires_at  │     │ status            │     │ new_data          │
            │ last_pwd_change │     │ created_at        │     │ reason            │
            │ max_login_att   │     │ updated_at        │     │ checker_comments  │
            │ acc_locked_until│     └───────────────────┘     │ submitted_at      │
            │ created_at      │                               │ reviewed_at       │
            │ updated_at      │                               │ expires_at        │
            └─────────────────┘                               │ created_at        │
                                                              │ updated_at        │
                                                              └───────────────────┘
                                                                        │
                                                                        │
                                                              ┌─────────▼─────────┐
                                                              │ APPROVAL_         │
                                                              │ WORKFLOWS         │
                                                              │─────────────────  │
                                                              │ id (PK)           │
                                                              │ workflow_name     │
                                                              │ description       │
                                                              │ workflow_type     │
                                                              │ entity_type       │
                                                              │ action_type       │
                                                              │ requires_approval │
                                                              │ approver_count    │
                                                              │ timeout_hours     │
                                                              │ auto_approve_on_t │
                                                              │ priority          │
                                                              │ default_approver  │
                                                              │ is_active         │
                                                              │ created_at        │
                                                              │ updated_at        │
                                                              └───────────────────┘
```

## Key Relationships Summary

### Primary Relationships (Foreign Keys):
1. **USERS → ACCOUNTS**: One user can have multiple accounts (1:N)
2. **USERS → PORTFOLIOS**: One user can have multiple portfolios (1:N)
3. **USERS → NOTIFICATION_PREFERENCES**: One user can have multiple notification settings (1:N)
4. **USERS → LOGIN_PREFERENCES**: One user can have multiple login configurations (1:N)
5. **USERS → DIGITAL_TOKEN_PREFERENCES**: One user can have multiple token settings (1:N)
6. **USERS → PENDING_REQUESTS (Maker)**: One user can create multiple requests (1:N)
7. **USERS → PENDING_REQUESTS (Checker)**: One user can approve multiple requests (1:N)
8. **USERS → APPROVAL_WORKFLOWS**: One user can be default approver for multiple workflows (1:N)

### Business Logic Relationships:
- **Maker-Checker Pattern**: PENDING_REQUESTS connects makers and checkers through separate foreign keys
- **Approval Workflows**: APPROVAL_WORKFLOWS defines rules that govern PENDING_REQUESTS processing
- **User-Centric Design**: All financial and preference data is anchored to USERS table
- **Audit Trail**: All entities include created_at and updated_at for tracking changes

## Indexes and Constraints

### Recommended Indexes:
- `users.email` (UNIQUE)
- `users.user_id` (UNIQUE) 
- `accounts.account_number` (UNIQUE)
- `accounts.user_id` (Performance)
- `portfolios.user_id` (Performance)
- `pending_requests.request_id` (UNIQUE)
- `pending_requests.maker_id` (Performance)
- `pending_requests.checker_id` (Performance)
- `pending_requests.status` (Performance)

### Cascading Rules:
- User deletion should be restricted if related data exists
- Soft deletes recommended for audit trail preservation
- Foreign key constraints enforce referential integrity

This ERD represents a comprehensive financial management system with robust maker-checker workflows, user preference management, and multi-layered security configurations.