# Authentication & Onboarding Module (Room Only)

The authentication and onboarding module provides secure local user authentication using **Room Database** (`jathr.db`) and **PBKDF2WithHmacSHA256** password hashing.

## 1. Architecture & Components

- **Screens**:
  - `StartScreen.kt`: Entry point offering options to sign in, sign up, or quick start assessment.
  - `LoginScreen.kt`: Handles client and specialist sign-in with role verification, error messages, and an explicit **Demo Mode** button for course evaluation.
  - `ForgotPasswordScreen`: Informs users about local offline password management in Room-only mode.
  - `SignUpScreen.kt`: Handles new user registration (Client or Specialist) with full validation, role selection, license number, and profile details.
  - `AssessmentStep1Screen`, `AssessmentStep2Screen`, `AssessmentStep3Screen`: Implements the 3-step nutrition assessment workflow collecting age, gender, height, initial/target weight, health goal, chronic conditions, and allergies, persisting them into Room transactions.
- **ViewModel**:
  - `AuthViewModel.kt`: Manages authentication state (`AuthState.Idle`, `Loading`, `Success`, `Error`) and communicates with `UserRepository`.
  - `AssessmentViewModel.kt`: Manages multi-step nutrition assessment state and saves data into `client_profile` and `user_details`.
- **Repository**:
  - `UserRepository.kt`: Coordinates local Room authentication, password hashing (`PasswordHasher`), and session management (`SessionManager`).
- **Security**:
  - Uses `PBKDF2WithHmacSHA256` with 65,536 iterations and a unique random 16-byte salt. Never stores plaintext passwords. Executes hashing off the main thread.

## 2. Navigation Flow

```
StartScreen
 ├──> LoginScreen ──> (Success) ──> HomeScreen (Role-based: Client / Specialist)
 │     └──> ForgotPasswordScreen
 └──> SignUpScreen ──> (Success Client) ──> AssessmentStep1 -> Step2 -> Step3 ──> HomeScreen
       └──> (Success Specialist) ──> HomeScreen
```
