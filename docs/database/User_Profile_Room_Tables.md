# User Profile & Authentication – Room Tables

User authentication accounts, profiles, preferences, and metadata are stored locally with Room in `jathr.db` (`JathrDatabase`, version 9).
Secure authentication is handled locally using **PBKDF2WithHmacSHA256** password hashing with a unique random salt. Room stores user credentials (`password_hash`, `password_salt`), user details, and profile entities.

## 1. Entities

### `user_account` (`UserAccountEntity`)
| Column | Type | Key | Description |
|---|---|---|---|
| userId | String | PK | Unique UUID for user account |
| email | String | Unique | User email address (Not Null) |
| fullName | String | | Full user name |
| phone | String | | Contact phone number |
| role | String | | "CLIENT" or "SPECIALIST" |
| authUid | String | Unique (Nullable) | Optional local auth identifier |
| createdAt | Long | | Timestamp of account creation |
| passwordHash | String | | PBKDF2WithHmacSHA256 password hash |
| passwordSalt | String | | Unique random salt |

### `client_profile` (`ClientProfileEntity`)
| Column | Type | Key | Description |
|---|---|---|---|
| userId | String | PK, FK | References `user_account(userId)` (onDelete: RESTRICT) |
| ageYears | Int | | Age in years (1-120) |
| gender | String | | Gender |
| heightCm | Double | | Height in cm (>0) |
| initialWeightKg | Double | | Initial weight in kg (>0) |
| targetWeightKg | Double | | Target weight in kg (>0) |
| healthGoal | String | | Health goal |
| conditionsText | String | | Chronic conditions |
| allergies | String | | Allergies (Nullable) |

### `specialist_profile` (`SpecialistProfileEntity`)
| Column | Type | Key | Description |
|---|---|---|---|
| userId | String | PK, FK | References `user_account(userId)` (onDelete: RESTRICT) |
| licenseNumber | String | Unique | Professional license number |
| experienceYears | Int | | Years of experience (>=0) |
| specialty | String | | Medical/Nutritional specialty |
| sessionFee | Double | | Session fee (>=0) |

### `notification_setting` (`NotificationSettingEntity`)
| Column | Type | Key | Description |
|---|---|---|---|
| userId | String | PK, FK | References `user_account(userId)` (onDelete: CASCADE) |
| inAppEnabled | Boolean | | In-app notification preference (default true) |
| emailEnabled | Boolean | | Email notification preference (default true) |

## 2. DAO & Transactions

- `UserAccountDao`: Provides methods for user account insertion, retrieval by email/ID, client and specialist profile saving, and transactional registration (`registerClient`, `registerSpecialist`) wrapping account creation, profile insertion, and notification settings into a single atomic Room Transaction.

## 3. Database Migrations

- Upgraded to Version 9 (`MIGRATION_8_9`), introducing `user_account`, `client_profile`, `specialist_profile`, and `notification_setting` tables with foreign keys and unique indices, while preserving all existing team tables (NutritionPlan, Meal, Availability, UserDetails, FollowUp, SubscriptionPackage, Appointment, UserSubscription).
