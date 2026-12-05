# Authentication & Onboarding Module

The authentication and onboarding module provides secure user authentication via Firebase Auth, persistent profile caching and data storage via Room Database (`jathr.db`), and backend role synchronization via Firestore.

## 1. Architecture & Components

- **Screens**:
  - `StartScreen.kt`: Entry point offering options to sign in or create a new account.
  - `LoginScreen.kt`: Handles client and specialist sign-in, including error messaging, loading indicators, and an explicit **Demo Mode** button for course evaluation.
  - `ForgotPasswordScreen`: Integrated inside `LoginScreen.kt`, triggers Firebase Auth password reset emails (`sendPasswordResetEmail`).
  - `SignUpScreen.kt`: Handles new user registration (Client or Specialist) with validation and role selection.
- **ViewModel**:
  - `AuthViewModel.kt`: Manages authentication state (`AuthState.Idle`, `Loading`, `Success`, `Error`, `ResetEmailSent`), communicates with `UserRepository`, and synchronizes `SessionRole`.
- **Repository**:
  - `UserRepository.kt`: Coordinates Firebase Authentication, Firestore backend role retrieval, and Room local database caching (`UserProfileEntity`).
- **Room Integration**:
  - `UserDao.kt` & `UserProfileEntity`: Caches user profile metadata (`uid`, `email`, `name`, `isSpecialist`, `createdAt`) locally.
  - `JathrDatabase.kt`: Version 3 database supporting non-destructive migration paths (`MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_1_3`) preserving Lara's nutrition plans and meals.

## 2. Navigation Flow

```
StartScreen
 ├──> LoginScreen ──> (Success) ──> HomeScreen (Role-based: Client / Specialist)
 │     └──> ForgotPasswordScreen
 └──> SignUpScreen ──> (Success Client) ──> AssessmentStep1Screen
       └──> (Success Specialist) ──> HomeScreen
```

## 3. Security & Best Practices

- **No Plaintext Passwords**: Passwords are handled exclusively by Firebase Authentication and are never stored or cached in Room.
- **Stable UID Identifier**: Firebase Auth `uid` is used as the primary identifier across Firestore and Room.
- **Role Verification**: User roles (`isSpecialist`) are retrieved from the trusted backend source (Firestore) rather than relying solely on client-side UI toggles.
- **Explicit Demo Mode**: Course demo mode is explicitly separated from real authentication and restricted to development/evaluation builds.
