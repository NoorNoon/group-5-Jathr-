# User Profile – Room Tables

User authentication profiles and metadata are stored locally with Room in `jathr.db` (`JathrDatabase`, version 3).
Secure authentication is handled by **Firebase Authentication**. Room **never** stores passwords or password hashes; it only caches local profile metadata (`uid`, `name`, `email`, `isSpecialist`).

## user_profile

Entity: `UserProfileEntity` (`data/local/UserEntities.kt`)

| Column | Type | Key | Description |
|---|---|---|---|
| uid | String | PK | Firebase User unique identifier |
| email | String | | User email address |
| name | String | | Full user name |
| isSpecialist | Boolean | | Role flag: true for specialist, false for client |
| createdAt | Long | | Timestamp of account creation |

## DAO

`UserDao` (`data/local/UserDao.kt`)

| Method | Purpose |
|---|---|
| `getUserByUid(uid)` | Retrieves user profile by Firebase UID |
| `getUserByEmail(email)` | Retrieves user profile by email |
| `insertUser(user)` | Inserts or replaces a user profile |
| `observeUsers()` | Flow of all registered user profiles |

## Database Migrations

- `MIGRATION_1_2`: Introduces initial `user_profile` table (v1 to v2).
- `MIGRATION_2_3`: Updates `user_profile` to use `uid` as the Primary Key instead of email (v2 to v3).
- `MIGRATION_1_3`: Direct upgrade path from v1 to v3.
- All migrations are non-destructive and preserve Lara's `nutrition_plan` and `meal` tables.

## Architecture & Integration

- Managed via `UserRepository` and `AuthViewModel`.
- Integrated with `LoginScreen`, `SignUpScreen`, and `ForgotPasswordScreen`.
- Room serves as local profile caching, while `FirebaseAuth` and Firestore handle secure authentication and backend role persistence.
