# Nutrition Plan – Room Tables

Nutrition plans and their meals are stored locally with Room in `jathr.db` (`JathrDatabase`, version 1).
One plan has many meals. Deleting a plan deletes its meals (`ON DELETE CASCADE`).

## nutrition_plan

Entity: `NutritionPlanEntity` (`data/local/PlanEntities.kt`)

| Column | Type | Key | Description |
|---|---|---|---|
| id | Int | PK | Plan id |
| clientId | Int | | Client the plan belongs to |
| clientName | String | | Client name shown in the plan screens |
| week | Int | | Week number of the plan for this client |
| status | String | | `DRAFT` or `PUBLISHED` |
| days | String | | Plan days joined by commas, e.g. `SUN,MON` |
| notes | String | | Specialist notes for the client |

## meal

Entity: `MealEntity` (`data/local/PlanEntities.kt`)

| Column | Type | Key | Description |
|---|---|---|---|
| id | Int | PK, auto | Meal id |
| planId | Int | FK → nutrition_plan.id, indexed | Plan the meal belongs to |
| day | String | | Day of the meal (`SUN` … `SAT`) |
| position | Int | | Order of the meal within its day |
| name | String | | Meal name, e.g. breakfast |
| time | String | | Meal time |
| calories | Int | | Calories of the meal |
| items | String | | Food items |
| alternatives | String | | Alternative items |

## DAO

`PlanDao` (`data/local/PlanDao.kt`)

| Method | Purpose |
|---|---|
| `observePlans()` | Flow of all plans with their meals, ordered by week |
| `countPlans()` | Number of plans; used to add sample data on first launch |
| `savePlanWithMeals(plan, meals)` | Saves a plan and replaces its meals in one transaction |
| `updateStatus(planId, status)` | Publishes a plan |
| `deletePlan(planId)` | Deletes a plan and its meals |

## Changes from the M3-A design

| M3-A | Implemented | Why |
|---|---|---|
| `NUTRITION_PLAN` linked to `CARE_ASSIGNMENT` | `nutrition_plan` stores `clientId` and `clientName` | Care assignments are not stored in Room yet |
| `MEAL.day_of_week` as Int 0–6 | `meal.day` as text `SUN`…`SAT` | Matches the `WeekDay` enum used by the screens |
