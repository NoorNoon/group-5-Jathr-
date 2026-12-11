# Nutrition Plan Screens

Owner: Lara Al-Shamrani

Each screen follows the course pattern: a `<Name>Route` that owns the ViewModel and navigation, and a stateless `<Name>Screen` that receives the UI state and sends events up.

| Screen | Route / Screen | ViewModel | Nav route |
|---|---|---|---|
| S13 Plans List | `PlansListRoute` / `PlansListScreen` | `PlansListViewModel` | `nutrition_plans` |
| S14 Plan Editor | `PlanEditorRoute` / `PlanEditorScreen` | `PlanEditorViewModel` | `plan_editor/{clientId}` |
| S15 Plan Preview | `PlanPreviewRoute` / `PlanPreviewScreen` | `PlanPreviewViewModel` | `plan_preview/{clientId}` |
| My Nutrition Plan | `NutritionPlanRoute` / `NutritionPlanScreen` | `NutritionPlanViewModel` | `nutrition_plan` |

## Flow

1. The specialist opens the plans list and picks a client.
2. A draft plan opens in the editor. A published plan opens in the preview, because a published plan is not edited; the specialist creates the next week's plan instead.
3. In the editor the specialist picks days, adds meals and notes, and saves the draft.
4. In the preview the specialist publishes the plan and returns to the list.
5. The client opens My Nutrition Plan and sees the latest published plan.

## Editor rules

- A meal cannot be finished until its items are written.
- Deleting a written meal asks for confirmation first; an empty meal is removed at once.
- A new week's plan starts as a copy of the previous week, so the specialist only changes what is different.
- The preview shows the daily calories and the weekly total.
- The client screen shows a loading indicator until the saved plans are read from Room, then the plan or an empty state.

## Which client sees the plan

- The client picker in the plans list shows the sample clients and every client account registered in the app (`user_account`, role `CLIENT`).
- A registered account whose name matches a sample client (for example لارا الشمراني) uses that client, so its plans are shared and the name is not listed twice. The match ignores extra spaces and the letter forms أ/إ/آ, ة/ه and ى/ي.
- Any other account gets its own client id, worked out from its user id, so it never changes.
- The client screen shows the latest published plan of the signed-in account. Demo Mode shows نورة القحطاني.

Example: a client signs up as لارا الشمراني. The specialist picks لارا الشمراني, adds breakfast, lunch and dinner, and publishes. When لارا logs in, My Nutrition Plan shows the same meals.

## Data

All four ViewModels read from `PlanRepository`, which exposes the plans as a `StateFlow` backed by Room (`PlanDao.observePlans()`). Changes made in the editor or the preview show on the other screens at once.

The editor and the preview get the client id from the navigation arguments through `SavedStateHandle`.

## Strings

All text of these screens is in `res/values/strings_plans.xml`.

## Tests

| Test | What it checks |
|---|---|
| `DietPlanTest` | Day order, daily, weekly and average calories of a plan |
| `PlanMappersTest` | A plan is saved to Room entities and read back without losing days, meal order, notes or status |
| `PlanEditorUiStateTest` | Current day, day meals, unsaved changes and when preview is allowed |
| `NutritionPlanUiStateTest` | Loading state and which day the client screen shows |
| `ClientNameMatchTest` | Matching a name to a sample client |
| `AccountClientTest` | Linking a registered account to a client and merging the client list |
