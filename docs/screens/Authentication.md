# Authentication and Onboarding Screens Documentation

## Overview
The authentication and onboarding module in Jathr has been fully migrated to a local Room-only implementation, removing all Firebase dependencies from auth flows and operating completely offline.

## Screen Inventory

### 1. StartScreen
- Welcomes users and provides navigation buttons to Login, Sign Up, and Quick Assessment.

### 2. LoginScreen
- Collects email and password.
- Verifies credentials against local Room storage using PBKDF2 with HmacSHA256 password hashing.
- Handles error states, loading indicators, and navigates authenticated users to the Home screen based on their stored role (`CLIENT` or `SPECIALIST`).

### 3. SignUpScreen
- Supports role switching between Client and Specialist.
- Validates user input (name, email, phone, password, license number).
- Ensures email uniqueness through Room constraints.
- Creates default notification settings atomically in a Room transaction.
- Navigates clients to the nutritional assessment flow or specialists to their dashboard.

### 4. ForgotPasswordScreen
- Informs users that offline local authentication does not support automated email-based password recovery.
- Recommends contacting support or creating a new account if credentials are lost.

## Architecture
- **UI (Jetpack Compose)** → **AuthViewModel** → **UserRepository** → **UserDao** → **Room Database**
- State management via Kotlin Coroutines and `StateFlow`.
