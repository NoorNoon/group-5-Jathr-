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
