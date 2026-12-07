# SOLID Meals: Meal Planner

## Team Information

**Team:** [TUT5102] Group 01

### Team Members
- Member A: Mochammad Fathirrazi Nafisandy
- Member B: Clifford Nathanael Julienson
- Member C: Muhammad Fauzan Hidayat
- Member D: Alang Babega Mahareza

---

## Project Description

### Domain
**Food & Productivity**

Our Meal Planner is a Java Swing desktop app that helps users decide what to cook and what to buy. Users search an online recipe database, save recipes to their own collection (with personal notes and edits), place saved recipes into a weekly meal plan, and generate a grocery list from that plan. Saved recipes, meal plans and grocery lists are stored locally in a SQLite database so they persist between sessions.

### Specification
A user searches for recipes by name or ingredient. Each result shows the recipe's name, category and image. The user can open any recipe's full details in a pop-up, and save a recipe, which stores its full details (ingredients, measures, instructions) in their collection. Saved recipes can be edited (servings, notes, ingredients), and each edit can be undone. The user can assign a saved recipe to a day of the week and a meal slot (breakfast, lunch or dinner) in their weekly plan. From the weekly plan, the user can generate a grocery list that groups ingredients across all planned meals, and check items off while shopping.

---

## User Stories

### User Story 1: Search recipes
As a user, I want to search for recipes by name or ingredient so that I can find something to cook.

### User Story 2: Save and manage recipes
As a user, I want to save a recipe and edit it (notes, ingredient swaps, servings) so that my collection matches how I actually cook.

### User Story 3: Plan my week
As a user, I want to assign saved recipes to days of the week so that I know what I am cooking each day.

### User Story 4: Grocery list
As a user, I want a grocery list generated from my weekly plan that I can check off so that I buy everything I need in one trip.

---

## Use Cases

### Use Case 1: Search Recipes
- **Primary actor:** User
- **Supporting actor:** TheMealDB (external recipe service)
- **Preconditions:** None.
- **Trigger:** The user asks to search for recipes by name or by ingredient.
- **Success outcome:** The user sees the recipes that match their search, each with its name, category and image.
- **Main success scenario:**
  1. The user enters a recipe name or a single ingredient and says which kind of search it is.
  2. The system requests matching recipes from the recipe service.
  3. The system displays the matching recipes with their name, category and image.
- **Extensions:**
  - **2a.** The recipe service cannot be reached or returns an error.
    1. The system explains that the search failed and the user may try again.
    2. The previously displayed results remain, and the use case ends.
  - **2b.** No recipes match.
    1. The system tells the user that no recipes were found, and the use case ends.

### Use Case 2: Save Recipe
- **Primary actor:** User
- **Supporting actor:** TheMealDB (external recipe service)
- **Preconditions:** The user is viewing search results.
- **Trigger:** The user asks to save one of the displayed recipes.
- **Success outcome:** The recipe, with its full ingredients, measures and instructions, is in the user's saved collection and is still there after the app restarts.
- **Main success scenario:**
  1. The user asks to save a recipe from the results.
  2. The system checks that the recipe is not already in the user's collection.
  3. The system retrieves the recipe's full details from the recipe service.
  4. The system stores the recipe in the user's collection.
  5. The system tells the user the recipe was saved.
- **Extensions:**
  - **2a.** The recipe is already in the collection.
    1. The system tells the user the recipe is already in their collection.
    2. The collection is unchanged, and the use case ends.
  - **3a.** The recipe service cannot provide the details.
    1. The system explains that the recipe was not saved and the user may try again.
    2. Nothing is saved, and the use case ends.

### Use Case 3: Add Meal to Plan
- **Primary actor:** User
- **Preconditions:** The user has at least one saved recipe.
- **Trigger:** The user asks to add a saved recipe to the weekly plan.
- **Success outcome:** The chosen day and meal slot in the weekly plan holds the chosen recipe, and the plan is kept between sessions.
- **Main success scenario:**
  1. The user chooses a saved recipe, a day of the week and a meal slot.
  2. The system checks that the slot is empty.
  3. The system records the recipe in that slot of the weekly plan.
  4. The system shows the updated weekly plan.
- **Extensions:**
  - **2a.** The slot already holds a meal.
    1. The system shows the meal currently in the slot and asks whether to replace it.
    2. If the user confirms, the use case continues at step 3 and the new recipe replaces the old one.
    3. If the user declines, the plan is unchanged and the use case ends.
  - **3a.** The system cannot record the entry.
    1. The system explains that the meal was not added and the user may try again.
    2. The plan is unchanged, and the use case ends.

### Use Case 4: Generate Grocery List
- **Primary actor:** User
- **Preconditions:** None.
- **Trigger:** The user asks for a grocery list for their weekly plan.
- **Success outcome:** A grocery list is saved and shown. It contains every ingredient from the planned meals, with each ingredient listed once alongside all of its measures.
- **Main success scenario:**
  1. The user asks to generate a grocery list.
  2. The system gathers the ingredients of every recipe in the weekly plan.
  3. The system combines ingredients with the same name, keeping each measure.
  4. The system saves the grocery list, replacing any previous list.
  5. The system displays the grocery list.
- **Notes:** The saved list is a snapshot. It is shown again after a restart, and it changes only when the user generates it again, so the screen reminds the user to press Generate after changing their plan.
- **Extensions:**
  - **2a.** The weekly plan has no meals.
    1. The system tells the user to add meals to their plan first.
    2. No list is created, and the use case ends.

### Use Cases After MVP

| Use case | What it does | Status |
|----------|--------------|--------|
| Edit Saved Recipe | Change the servings, notes or ingredients of a saved recipe. | Built |
| Undo Edit | Undo edits to a saved recipe one at a time, newest first (Memento pattern). | Built |
| View Recipe Details | Show a recipe's image, ingredients and instructions in a pop-up, from Saved Recipes (View) or from search results (Details). | Built |
| Check Off Grocery Item | Mark items as bought; the ticks are saved. | Built |
| Delete Saved Recipe | Remove a recipe from the collection (and from any plan entries). | Not built (#57, #58) |
| Remove or Move Plan Entry | Clear or move a meal slot. | Not built (#60) |
| Random Recipe | "Inspire me" button that shows a random recipe. | Not built (#59) |

Supporting use cases that load data for a screen: View Saved Recipes, View Meal Plan, Load Grocery List.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case | Also Responsible For | Post-MVP Use Case |
|-------------|--------------|----------------------|-------------------|
| Fathir (A) | Search Recipes | API gateway, app builder, view manager | Random Recipe (not built) |
| Clifford (B) | Save Recipe | Recipe/Ingredient entities, recipe DAO, saved recipes view | Edit Saved Recipe, View Recipe Details |
| Fauzan (C) | Add Meal to Plan | MealPlan/MealPlanEntry entities, plan DAO, meal plan view | Undo Edit (Memento) |
| Alang (D) | Generate Grocery List | GroceryItem entity, grocery DAO, grocery list view | Check Off Grocery Item |

---

## Entities

### Recipe
- **Instance variables:** `apiId`, `name`, `category`, `ingredients: List<Ingredient>`, `instructions`, `imageUrl`, `servings`, `userNotes`
- **Methods:** getters, `updateNotes(String)`, `replaceIngredientAt(int, Ingredient)`, `setServings(int)`, `createMemento()`, `restore(Memento)`
- **Nested class:** `Recipe.Memento`, a snapshot of `apiId`, `servings`, `userNotes` and `ingredients` that only `Recipe` can read (see Design Pattern)

### Ingredient
- **Instance variables:** `name`, `measure`
- **Methods:** getters

### MealPlan
- **Instance variables:** `weekStartDate`, `entries: List<MealPlanEntry>`
- **Methods:** `addEntry(MealPlanEntry)` (replaces any meal already in that slot), `removeEntry(DayOfWeek, MealType)` (returns whether a meal was removed), `getEntry(DayOfWeek, MealType)`, `getEntries()`, `getEntriesForDay(DayOfWeek)`, `getAllRecipes()`

### MealPlanEntry
- **Instance variables:** `day: DayOfWeek`, `mealType: MealType`, `recipe: Recipe`
- **Methods:** getters, `isInSlot(DayOfWeek, MealType)`

### MealType
- Enum: `BREAKFAST`, `LUNCH`, `DINNER`

### GroceryItem
- **Instance variables:** `ingredientName`, `measures: List<String>`, `checked`
- **Methods:** `addMeasure(String)`, `toggleChecked()`, getters

---

## API Usage

**API Name:** TheMealDB

**Documentation:** https://www.themealdb.com/api.php

**How it is used in the program:**
- `search.php?s={name}` to search recipes by name (Use Case 1)
- `filter.php?i={ingredient}` to search recipes by a single ingredient (Use Case 1)
- `lookup.php?i={id}` to fetch full recipe details before saving (Use Case 2) and for the details pop-up of a recipe that isn't saved yet

We use the free developer test key (`1`). Multi-ingredient filtering is a paid feature, so we only support single-ingredient search.

**Status:** Working. All three endpoints are called through one class, `data_access/MealDbApiGateway`. No use case knows the API exists; each depends on a small gateway interface it owns (`SearchRecipesGateway`, `RecipeDetailsGateway`, `ViewRecipeDetailsGateway`). `random.php` is not used, since Random Recipe was not built.

---

## Data Persistence

Data is stored locally in one SQLite file, `solid_meals.db`, using the `sqlite-jdbc` library. The file is created in the project root the first time the app runs (it is in `.gitignore`). Each kind of data has its own SQLite data access object: `SqliteRecipeDataAccessObject`, `SqliteMealPlanDataAccessObject` and `SqliteGroceryListDataAccessObject`.

| Table | Stores |
|-------|--------|
| `recipes` | saved recipes and user edits |
| `recipe_ingredients` | ingredients and measures for each saved recipe |
| `meal_plan_entries` | day, meal slot and recipe for each planned meal |
| `grocery_items` | generated grocery list items and checked state |
| `grocery_item_measures` | measures for each grocery list item |

Edited recipes are stored in our database, so user changes are never overwritten by the API.

- Saving a recipe writes `recipes` and `recipe_ingredients` in one transaction: all or nothing. `position` keeps the ingredients in order.
- The meal plan stores only each recipe's `recipe_api_id` and loads the recipe from the saved collection, so an edited recipe shows up in the plan with its edits.
- Undo history is kept in memory only, so it is lost when the app closes.

Diagram of all five tables: [`docs/diagrams/persistence.svg`](docs/diagrams/persistence.svg).

---

## Design Pattern: Memento

Undo Edit uses the Memento pattern (not one of the six patterns in the course notes).

| Role | Class | Job |
|------|-------|-----|
| Originator | `entity.Recipe` | `createMemento()` takes a snapshot of its own state; `restore(Memento)` puts it back. |
| Memento | `entity.Recipe.Memento` | Holds `apiId`, `servings`, `userNotes` and `ingredients`. Has no public methods, so only `Recipe` can read it. |
| Caretaker | `data_access.InMemoryRecipeEditHistory` | Keeps a stack of snapshots per recipe. Stores them but never looks inside. |

Before every edit, `EditSavedRecipeInteractor` records a snapshot through `RecipeSnapshotRecorder`. `UndoEditInteractor` takes the latest one back through `RecipeSnapshotHistory` and asks the recipe to restore itself. Each interactor depends only on its own small interface; the caretaker implements both.

Diagram: [`docs/diagrams/memento.svg`](docs/diagrams/memento.svg).

---

## Architecture

We follow Clean Architecture, mirroring the structure of the `ca-login` example from lecture.

```
src/main/java/
├── app/                 AppBuilder, MealPlanUseCaseFactory, Main
├── entity/              Recipe, Ingredient, MealPlan, MealPlanEntry, MealType, GroceryItem
├── use_case/            one package per use case (interactor, boundaries, data, DAO interface)
├── interface_adapter/   controllers, presenters, view models, ViewManagerModel
├── data_access/         MealDbApiGateway, SQLite DAOs, in-memory DAOs for testing
└── view/                Swing views and ViewManager
```

Dependencies point inward: `view` → `interface_adapter` → `use_case` → `entity`. Use cases depend only on interfaces they define; concrete SQLite and HTTP classes are wired in `AppBuilder`.

---

## Design Diagrams

PlantUML sources and rendered SVGs are in [`docs/diagrams/`](docs/diagrams/). Shared styling is in `style.iuml`. To re-render after an edit: `java -jar plantuml.jar -tsvg <name>.puml` in that folder.

| Diagram | Shows |
|---------|-------|
| [`ca_class.svg`](docs/diagrams/ca_class.svg) | Generate Grocery List across the four Clean Architecture layers; every arrow points inward |
| [`sequence.svg`](docs/diagrams/sequence.svg) | Flow of control for Generate Grocery List, from the button click to the redrawn table |
| [`memento.svg`](docs/diagrams/memento.svg) | The Memento pattern behind Edit and Undo Edit |
| [`solid1.svg`](docs/diagrams/solid1.svg) | Interface Segregation and Dependency Inversion: one small data access interface per use case, implemented by the in-memory and SQLite recipe DAOs |
| [`solid2.svg`](docs/diagrams/solid2.svg) | Single Responsibility in Save Recipe: interactor, gateway, DAO and presenter each have one reason to change |
| [`persistence.svg`](docs/diagrams/persistence.svg) | The five SQLite tables in `solid_meals.db` |
| [`api.svg`](docs/diagrams/api.svg) | How the use cases reach TheMealDB through `MealDbApiGateway` |

---

## How to Run

Requirements: JDK 11 or newer, Maven, and an internet connection (recipes come from TheMealDB).

1. Clone the repository and open it in IntelliJ IDEA as a Maven project.
2. Run `app.Main`. The app opens on the home screen, with buttons for Search, Saved Recipes, Meal Plan and Grocery List. `solid_meals.db` is created in the project root on first run.
3. Run the tests and Checkstyle with `mvn clean verify` (250 tests; entity and use case layers at 100% line coverage).

---

## Notes

- All changes go through pull requests, and two teammates review each PR (TeamContract.md).
- CI runs `mvn verify` (tests and Checkstyle with Google style) on every pull request and on pushes to `main`.
- Code follows Google Java Style. Format before opening a PR: `mvn com.spotify.fmt:fmt-maven-plugin:2.21.1:format` (JDK 11 or 17). `PackageName` is suppressed in `checkstyle-suppressions.xml` because our package names follow the course's `ca-login` example.
- Each PR updates this README if it changes a use case, entity or API status.

---

## Known Limitations

- Search runs on the Swing thread, so the window freezes during a slow search (#80).
- The weekly plan does not reset when a new week starts (#78).
- Undo history is lost when the app closes (it is kept in memory only).
