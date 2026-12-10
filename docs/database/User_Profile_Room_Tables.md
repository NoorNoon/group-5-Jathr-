# User and Profile Room Tables Documentation

## Overview
This document describes the local Room Database schema for user accounts, client profiles, specialist profiles, and notification settings in the Jathr application, strictly replacing Firebase Authentication and Firestore with a local offline-first Room implementation as specified in `Team05_M3A_Database(3).pdf`.

## Room Entities

### 1. USER_ACCOUNT (`user_account`)
Represents registered users in the system (Clients and Specialists).
- `user_id` (String, PK): Locally generated UUID.
- `email` (String, Unique): Required user email.
- `full_name` (String): Required user name.
- `phone` (String): Required contact phone number.
- `role` (String): Account type (`CLIENT` or `SPECIALIST`).
- `password_hash` (String): PBKDF2 with HmacSHA256 password hash.
- `password_salt` (String): PBKDF2 random cryptographic salt.
- `created_at` (Long): Timestamp of account creation.

### 2. CLIENT_PROFILE (`client_profile`)
Linked one-to-zero-or-one to `USER_ACCOUNT`.
- `user_id` (String, PK & FK referencing `user_account` on delete cascade).
- `age_years` (Int).
- `gender` (String).
- `height_cm` (Float).
- `initial_weight_kg` (Float).
- `target_weight_kg` (Float).
- `health_goal` (String).
- `conditions_text` (String).
- `allergies` (String).

### 3. SPECIALIST_PROFILE (`specialist_profile`)
Linked one-to-zero-or-one to `USER_ACCOUNT`.
- `user_id` (String, PK & FK referencing `user_account` on delete cascade).
- `license_number` (String, Unique): Professional license number.
- `experience_years` (Int).
- `specialty` (String).
- `session_fee` (Double).

### 4. NOTIFICATION_SETTING (`notification_setting`)
Linked one-to-one to `USER_ACCOUNT`.
- `user_id` (String, PK & FK referencing `user_account` on delete cascade).
- `in_app_enabled` (Boolean, default true).
- `email_enabled` (Boolean, default true).

## Relationships & Constraints
- `USER_ACCOUNT` to `CLIENT_PROFILE`: One-to-Zero-or-One.
- `USER_ACCOUNT` to `SPECIALIST_PROFILE`: One-to-Zero-or-One.
- `USER_ACCOUNT` to `NOTIFICATION_SETTING`: One-to-One.
- Foreign keys enforce cascade deletion (`onDelete = ForeignKey.CASCADE`).
- Unique indices on `email` and `license_number` prevent duplicates.
- Registration transactions are atomic.
