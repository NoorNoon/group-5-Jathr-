🌱 Jathr | جذر

Jathr is a digital nutrition consultation platform designed to organize and simplify communication between clients and nutrition specialists.

✨ Features

* Appointment booking
* Dietary plans
* Laboratory result uploads
* Health progress tracking
* Weekly follow-ups
* Online payments
* Client & specialist dashboards
* Zoom session access
* File management

🎯 Goal

To provide a centralized, secure, and organized platform for managing nutrition consultations and client progress.

🚀 Status

Version: 1.0 (MVP)
Status: Under Development

🥗 Nutrition Plans

The specialist builds a weekly nutrition plan for each client and publishes it. The client sees the latest published plan.

| Screen | Who uses it | What it does |
|---|---|---|
| S13 Plans List | Specialist | Lists all plans, filters by draft / published and by client, starts a new plan |
| S14 Plan Editor | Specialist | Picks plan days, adds and edits meals with calories, adds notes, saves a draft |
| S15 Plan Preview | Specialist | Shows the plan as the client will see it and publishes it |
| My Nutrition Plan | Client | Shows the published plan by day with daily calories and specialist notes |

Plans are saved in a Room database, so they stay after the app is closed. Sample plans are added on first launch.
A new week starts as a copy of the previous week, and the preview shows the weekly calories total.
Details: `docs/database/Nutrition_Plan_Room_Tables.md` and `docs/screens/Nutrition_Plans.md`.
