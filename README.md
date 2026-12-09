# NutriTrack — Calorie Tracker & Meal Planner

## Team Information

### Team Members

- Yucan Wei
- Letao Li
- Pangbo Li
- Tongzhou Wu

---

## Project Description

### Domain

NutriTrack is a Java Swing desktop application designed to help users manage food nutrition, plan meals, record actual food consumption, and review dietary history.

The application provides four major functional areas:

- **Food Bank Management:** Maintain a personal collection of foods with nutritional information per 100 grams, including importing foods from an external nutrition database.
- **Meal Planning and Recording:** Create and customize daily meal plans, manage meal slots and food portions, and record actual food consumption.
- **Recipe Generation:** Discover recipes based on selected ingredients and a calorie target, review and adjust estimated nutritional information, and optionally save generated dishes to a meal plan.
- **Nutritional Summary and Diet History:** Compare planned and actual nutritional intake for selected dates and review weekly dietary history and meal-plan adherence.

NutriTrack persists food and meal history locally using JSON. The project applies Clean Architecture and SOLID design principles to separate domain entities, application use cases, interface adapters, persistence, external APIs, and Swing views. Dependencies are assembled in the application layer.

---

## User Stories

### User Story 1 — Food Bank Management

As a user, I want to manage my personal Food Bank by adding, viewing, searching, editing, deleting, and importing foods from an external nutritional database, so that I can maintain a reliable and reusable collection of nutritional information.

### User Story 2 — Meal Planning and Recording

As a user, I want to create and customize daily meal plans, manage meal slots and food portions, and record the meals I actually consume, so that I can organize my planned meals and maintain an accurate record of my food intake.

### User Story 3 — Recipe Generation

As a user, I want to discover recipes based on my available ingredients and desired calorie target, review and adjust their estimated nutritional information, and optionally add a generated dish to my meal plan, so that I can conveniently plan meals using available ingredients.

### User Story 4 — Nutritional Summary and Diet History

As a user, I want to view my daily nutritional summary and browse historical comparisons between planned and actual food consumption, so that I can understand my nutritional intake and evaluate my adherence to meal plans over time.

---

## Use Cases

The application consists of 22 implemented interactor-based use cases, organized according to the four user stories. The primary actor is the user. Invalid input, missing records, and data-access failures produce appropriate feedback.

### User Story 1 — Food Bank Management

#### Use Cases 1–6

| Use Case | Main Success Scenario | Alternative / Failure Scenario |
|---|---|---|
| 1. Add Food | Enter a unique food name and nutritional information per 100 g, validate the input, and save the food. | Reject invalid nutrition or a duplicate name. |
| 2. View Food Bank | Retrieve and display stored foods and their nutritional information. | Display an empty list when no food is available. |
| 3. Search Food | Enter a name query and display matching local foods. | Display no matches when appropriate. |
| 4. Edit Food | Select an existing food, modify its name or nutrition, and save the changes. | Reject invalid values, duplicate names, or missing food. |
| 5. Delete Food | Select a food and confirm its removal from the Food Bank. | Cancel the operation or report a missing food or persistence error. |
| 6. Import Food | Search the external nutrition database, select a result, review its nutritional information, and import it into the Food Bank. | Report unavailable results, API failures, or invalid input. |

### User Story 2 — Meal Planning and Recording

#### Use Cases 7–13 — Planned Meal Management

| Use Case | Main Success Scenario | Alternative / Failure Scenario |
|---|---|---|
| 7. Create Plan | Select a date, specify meal slots, and create a daily meal plan with its schedule. | Reject duplicate plans, missing dates, or invalid slot information. |
| 8. Add Planned Meal Slot | Add a named meal slot to the selected plan. | Reject invalid input or an unavailable plan. |
| 9. Remove Planned Meal Slot | Remove a selected meal slot from the plan. | Reject an unavailable slot or report a failed save. |
| 10. Add Planned Portion | Select a meal slot, choose a food, and enter its quantity in grams. | Reject missing food, slot, plan, or invalid quantity. |
| 11. Change Planned Portion | Change the quantity of an existing food portion and recalculate its nutrition. | Reject an invalid quantity or unavailable portion. |
| 12. Remove Planned Portion | Remove a selected food portion from a planned meal. | Reject an unavailable portion or report an unsuccessful save. |
| 13. Swap Planned Meals | Select two meal slots and exchange their planned meal contents. | Reject invalid slot selections or an unavailable plan. |

Planned meal operations preserve the distinction between intended meals and actual consumption. Past meal plans are presented as read-only in the application.

#### Use Cases 14–18 — Actual Meal Management

| Use Case | Main Success Scenario | Alternative / Failure Scenario |
|---|---|---|
| 14. Add Actual Meal Slot | Add a named meal slot to today's actual food log. | Reject invalid slot information or report an unsuccessful save. |
| 15. Remove Actual Meal Slot | Remove a selected actual meal slot. | Reject an unavailable slot or report an unsuccessful save. |
| 16. Add Actual Portion | Select a food and quantity and record it in an actual meal. | Reject missing food, invalid quantity, or missing slot. |
| 17. Change Actual Portion | Adjust an existing recorded food quantity and recalculate nutrition. | Reject invalid input or an unavailable portion. |
| 18. Remove Actual Portion | Remove a selected recorded food portion. | Reject an unavailable portion or report an unsuccessful save. |

Actual meal editing is available for the current day. Actual meal slots and recorded portions are stored separately from planned meals.

### User Story 3 — Recipe Generation

#### Use Case 19 — Generate Meal

**Precondition:** The Food Bank contains selectable ingredients.

**Main Flow:**

1. Open the Meal Generator and select one or more ingredients from the Food Bank.
2. Enter a positive calorie target and request recipes.
3. The application searches recipe providers and resolves available ingredient measurements and nutritional data.
4. Review recipe names, ingredient quantities, available nutrition, and cooking instructions. Where supported by the available data, quantities are adjusted toward the requested target.
5. Optionally correct ingredient weights and nutritional information in the recipe table.
6. The application recalculates and displays the updated results.

**Alternative Flows:**

- Invalid ingredient selections or calorie targets produce appropriate feedback.
- Unsuccessful recipe searches display an error or an empty result.
- Missing measurements or nutrients are identified as incomplete rather than presented as verified values.
- Original recipe information may remain available when portion adjustment cannot be completed reliably.

**Postcondition:** Recipe results are displayed without automatically modifying the Food Bank or meal plan.

#### Use Case 20 — Save Generated Dish

**Precondition:** An eligible recipe result and an existing meal plan with an available meal slot for today or a future date.

**Main Flow:**

1. Select **Add Dish to Meal Plan** for a generated recipe.
2. Choose the destination date and meal slot.
3. If nutrition or weight is incomplete, review and explicitly confirm the incomplete dish when saving is permitted.
4. The application stores the dish as a nutritional snapshot within the selected planned meal.
5. The application reports whether the operation succeeded.

**Alternative Flows:**

- Reject invalid dates, missing meal plans, or unavailable meal slots.
- Reject invalid dish data or unconfirmed incomplete information.
- Report unsuccessful persistence without presenting the operation as successful.

**Postcondition:** The selected meal plan contains the generated dish. The Food Bank is not modified.

### User Story 4 — Nutritional Summary and Diet History

#### Use Case 21 — View Daily Summary

**Precondition:** The application is running.

**Main Flow:**

1. Select a date in the Daily Summary tab.
2. Retrieve the corresponding meal plan and actual food log, when available.
3. Calculate planned and actual nutritional totals.
4. Display meal slots, food portions, calories, protein, carbohydrates, and fat side by side.

**Alternative Flow:** Display an appropriate empty state when planned or recorded meals are unavailable.

**Postcondition:** The user can inspect the selected date without modifying its records.

#### Use Case 22 — Browse Diet History

**Precondition:** The application is running.

**Main Flow:**

1. Open the Diet History tab and select a week.
2. Retrieve planned and recorded nutritional information for the selected period.
3. Calculate available nutritional comparisons and meal-plan adherence information.
4. Display comparisons for calories, protein, carbohydrates, and fat through charts and adherence percentages.

**Alternative Flow:** Indicate unavailable or incomplete information rather than presenting unsupported comparisons as complete.

**Postcondition:** Historical meal records remain unchanged.

---

## Application Demos

The following four recordings demonstrate NutriTrack's main workflows using sample presentation data. Each timestamp refers to the corresponding video. Animated previews play directly in this README. Full-quality recordings are hosted on Google Drive; the timestamp tables refer to those recordings.

### User Story 1 — Food Bank Management (1:02)

![Food Bank Management demo](docs/demos/food-bank.gif)

[Watch the Food Bank Management demo](https://drive.google.com/file/d/1aSY2AQCyvv5txZZbYwgw3Jl7Mg3bJVVi/view?usp=drivesdk)

| Timestamp | Use case |
|---|---|
| 00:00–00:02 | UC02 — View Food Bank |
| 00:02–00:15 | UC01 — Add Food |
| 00:15–00:21 | UC03 — Search Food |
| 00:21–00:29 | UC04 — Edit Food |
| 00:29–00:36 | UC05 — Delete Food |
| 00:36–00:55 | UC06 — Import Food from USDA FoodData Central |
| 00:55–01:02 | UC03 — Search and verify the imported food |

### User Story 2 — Meal Planning and Recording (1:54)

![Meal Planning and Recording demo](docs/demos/meal-planning.gif)

[Watch the Meal Planning and Recording demo](https://drive.google.com/file/d/1rQA48NSwKov9qfMn9Y4swyV_iM0YPVwb/view?usp=drivesdk)

| Timestamp | Use case |
|---|---|
| 00:00–00:05 | UC07 — Create Plan |
| 00:05–00:24 | UC10 — Add Planned Portion |
| 00:24–00:33 | UC11 — Change Planned Portion |
| 00:33–00:41 | UC12 — Remove Planned Portion |
| 00:43–00:56 | UC08 — Add Planned Meal Slot |
| 00:56–01:11 | UC10 — Add Planned Portion to a custom slot |
| 01:12–01:21 | UC13 — Swap Planned Meals |
| 01:23–01:30 | UC09 — Remove Planned Meal Slot |
| 01:30–01:40 | UC14 — Add Actual Meal Slot |
| 01:40–01:51 | UC16 — Add Actual Portion |
| 01:51–01:54 | UC21 — Compare planned and actual nutrition |

Actual meal management supports analogous operations to those demonstrated on the planned side: Remove Actual Meal Slot (UC15), Change Actual Portion (UC17), and Remove Actual Portion (UC18). These interactions are not repeated in the recording for brevity.

### User Story 3 — Recipe Generation (0:54)

![Recipe Generation demo](docs/demos/recipe-generation.gif)

[Watch the Recipe Generation demo](https://drive.google.com/file/d/14kzIOxN7VKv31P-U_j9riqJ1zD_fKzzD/view?usp=drivesdk)

| Timestamp | Use case / functionality |
|---|---|
| 00:04–00:19 | UC19 — Select ingredients and specify a meal calorie target |
| 00:19–00:32 | UC19 — Retrieve and select matching recipes |
| 00:32–00:39 | UC19 — Review nutrition and automatically scaled ingredient quantities |
| 00:39–00:49 | UC20 — Save Generated Dish to the selected meal slot |
| 00:49–00:54 | UC21 — Verify the saved dish in Daily Summary |

Cooking instructions and manual ingredient corrections are available in the application but are not demonstrated in this recording.

### User Story 4 — Nutritional Summary and Diet History (0:44)

![Diet History demo](docs/demos/diet-history.gif)

[Watch the Diet History demo](https://drive.google.com/file/d/1UpJS9cLNdizPlz40IhsA1dxK5AlDOan6/view?usp=drivesdk)

| Timestamp | Use case / functionality |
|---|---|
| 00:00–00:07 | UC21 — Select a historical date |
| 00:07–00:23 | UC21 — Inspect planned and actual historical meals |
| 00:23–00:26 | UC21 — Navigate between dates |
| 00:26–00:30 | UC22 — Display weekly nutritional summaries |
| 00:30–00:35 | UC22 — Switch between nutrient charts |
| 00:35–00:44 | UC22 — Browse and compare historical weeks |

The videos demonstrate 19 of the 22 use cases directly; the three analogous actual-meal operations are described above. Persistence across application restarts is not shown in these recordings; see the persistence and testing notes below.

---

## Minimal Viable Product (MVP)

Each team member is primarily responsible for one of the four user stories and its associated functional area.

| Team Member | User Story | MVP Use Cases |
|---|---|---|
| Tongzhou Wu | US1 — Food Bank Management | Add Food, View Food Bank, Search Food, Edit Food, Delete Food, Import Food |
| Letao Li | US2 — Meal Planning and Recording | Create Plan, Planned Meal Management, Actual Meal Management |
| Pangbo Li | US3 — Recipe Generation | Generate Meal, Save Generated Dish |
| Yucan Wei | US4 — Nutritional Summary and Diet History | View Daily Summary, Browse Diet History |

### Implementation Status

| User Story | Number of Use Cases | Status |
|---|---:|---|
| Food Bank Management | 6 | Implemented |
| Meal Planning and Recording | 12 | Implemented |
| Recipe Generation | 2 | Implemented |
| Nutritional Summary and Diet History | 2 | Implemented |
| **Total** | **22** | **Implemented** |

The application also provides shared supporting functionality, including JSON persistence, input validation, error handling, and automated testing.

---

## Entities

The domain model is independent of Swing, JSON serialization, and external API implementations.

| Entity | Key Attributes | Responsibility |
|---|---|---|
| `FoodItem` | ID, name, nutrition per 100 g | Represent a reusable food and calculate nutrition for a given quantity. |
| `NutritionTotals` | Calories, protein, carbohydrates, fat, missing-nutrient flags | Represent nutrient values, support addition and scaling, and track incomplete data. |
| `FoodPortion` | Food ID, food name, quantity in grams, nutrition, partial-weight flag | Represent a food or dish snapshot within a meal. |
| `Meal` | ID, meal slot ID, list of portions | Abstract base entity for meal portion operations and nutritional aggregation. |
| `PlannedMeal` | Inherited meal attributes | Represent intended food consumption in a meal slot. |
| `RecordedMeal` | Inherited meal attributes, consumption timestamp | Represent actual food consumption. |
| `MealSlot` | ID, name | Identify a meal position, such as breakfast or dinner. |
| `MealSchedule` | Ordered list of meal slots | Manage the arrangement of planned meal slots. |
| `DailyMealPlan` | ID, date, planned meals | Represent planned meals for a date and aggregate planned nutrition. |
| `DailyFoodLog` | ID, date, recorded meals, actual slots | Represent actual consumption for a date and aggregate recorded nutrition. |

### Entity Relationships

- Each `FoodItem` contains nutritional information represented by a `NutritionTotals` object.
- Each `FoodPortion` contains a nutritional snapshot for a specific quantity of food or a generated dish.
- `PlannedMeal` and `RecordedMeal` inherit common meal responsibilities from the abstract `Meal` class.
- Each meal contains a collection of food portions and references a meal slot by its identifier.
- Each `DailyMealPlan` contains planned meals for a particular date.
- Each `DailyFoodLog` contains recorded meals and actual meal slots for a particular date.
- Each `MealSchedule` manages an ordered collection of planned meal slots.

Food portions retain nutritional snapshots rather than relying solely on live Food Bank values. Generated dishes also carry their own nutritional snapshots without requiring corresponding Food Bank entries.

---

## API Usage

### USDA FoodData Central

**API Name:** USDA FoodData Central

**Documentation:** [FoodData Central API Guide](https://fdc.nal.usda.gov/api-guide)

**How it is used in the program:**

- Search for foods by name.
- Retrieve available calories, protein, carbohydrates, and fat.
- Import external foods into the local Food Bank.
- Supplement nutritional information for recipe ingredients.
- Standardize available nutritional information to values per 100 grams.

### TheMealDB

**API Name:** TheMealDB

**Documentation:** [TheMealDB API](https://www.themealdb.com/api.php)

**How it is used in the program:**

- Search for recipes based on selected ingredients.
- Retrieve recipe names and ingredient lists.
- Retrieve original ingredient measurements and cooking instructions.

Nutrition and gram weights are resolved separately where needed.

### Spoonacular

**API Name:** Spoonacular Food API

**Documentation:** [Spoonacular API Documentation](https://spoonacular.com/food-api/docs)

**How it is used in the program:**

- Supplement recipe discovery.
- Estimate ingredient measurements and portion weights.
- Resolve ingredient information when supported by the API.

All three integrations are implemented through data-access classes. The use-case layer depends on data-access interfaces rather than directly performing HTTP requests or parsing API responses.

---

## Design Diagrams

### UML Class Diagram

The following diagram illustrates the domain entities and their primary relationships. Routine getters and constructors are omitted for readability. Meal-to-slot references are stored as identifiers.

```mermaid
classDiagram
    class FoodItem {
        -String id
        -String name
        -NutritionTotals nutritionPer100g
        +calculateNutrition(grams) NutritionTotals
    }

    class NutritionTotals {
        -double calories
        -double protein
        -double carbs
        -double fat
        -int missingNutrients
        +add(other) NutritionTotals
        +scale(factor) NutritionTotals
        +isComplete() boolean
    }

    class FoodPortion {
        -String foodId
        -String foodName
        -double quantityGrams
        -boolean partialWeight
        -NutritionTotals nutrition
    }

    class Meal {
        <<abstract>>
        -String id
        -String mealSlotId
        -List~FoodPortion~ portions
        +getTotalNutrition() NutritionTotals
    }

    class PlannedMeal

    class RecordedMeal {
        -LocalDateTime consumedAt
    }

    class DailyMealPlan {
        -String id
        -LocalDate date
        -List~PlannedMeal~ plannedMeals
        +getTotalNutrition() NutritionTotals
    }

    class DailyFoodLog {
        -String id
        -LocalDate date
        -List~RecordedMeal~ recordedMeals
        -List~MealSlot~ actualSlots
        +getTotalNutrition() NutritionTotals
    }

    class MealSchedule {
        -List~MealSlot~ slots
    }

    class MealSlot {
        -String id
        -String name
    }

    Meal <|-- PlannedMeal
    Meal <|-- RecordedMeal
    FoodItem --> "1" NutritionTotals : per 100 g
    FoodPortion --> "1" NutritionTotals : snapshot
    FoodPortion ..> FoodItem : may originate from
    Meal *-- "0..*" FoodPortion
    DailyMealPlan *-- "0..*" PlannedMeal
    DailyFoodLog *-- "0..*" RecordedMeal
    DailyFoodLog *-- "0..*" MealSlot : actual slots
    MealSchedule *-- "0..*" MealSlot : planned slots
    DailyMealPlan .. MealSchedule : associated by persistence
    Meal ..> MealSlot : references ID
```

### Clean Architecture

NutriTrack organizes its implementation into the following architectural layers:

| Package | Responsibility |
|---|---|
| `entity` | Domain objects and nutritional calculations. |
| `use_case` | Application rules, interactors, input/output boundaries, input/output data, and data-access interfaces. |
| `interface_adapter` | Controllers, presenters, and ViewModels that translate data between views and use cases. |
| `data_access` | JSON repositories, in-memory implementations, and external API integrations. |
| `view` | Swing screens, dialogs, and reusable visual components. |
| `app` | Application startup and dependency wiring through `Main` and `AppBuilder`. |

```mermaid
flowchart TD
    App["app: dependency wiring"] --> View["view"]
    App --> DAO["data_access"]
    View --> Adapter["interface_adapter"]
    Adapter --> UC["use_case"]
    DAO --> UC
    UC --> Entity["entity"]
    DAO --> Entity
```

The diagram illustrates the intended architectural dependency direction.

Interactors implement input boundaries and depend on output boundaries and data-access interfaces. Controllers communicate with input boundaries, presenters implement output boundaries, and concrete data-access objects implement the required data-access interfaces.

The application layer is responsible for constructing and connecting these components through dependency injection.

### Sequence Diagrams

#### User Story 1 — Food Bank Management: Add Food

```mermaid
sequenceDiagram
    actor User
    participant V as Food Bank View
    participant C as AddFoodController
    participant I as AddFoodInteractor
    participant D as Food Bank DAO
    participant P as AddFoodPresenter

    User->>V: Enter food and nutrition
    V->>C: Submit food
    C->>I: Execute input data

    alt Valid input
        I->>D: Check and save food

        alt Successful save
            D-->>I: Success
            I->>P: Prepare success view
        else Failed save
            I->>P: Prepare failure view
        end

    else Invalid input
        I->>P: Prepare failure view
    end

    P-->>V: Update through ViewModel
    V-->>User: Display result
```

#### User Story 2 — Meal Planning and Recording: Add Planned Portion

```mermaid
sequenceDiagram
    actor User
    participant V as Planned Meal View
    participant C as AddPlannedPortionController
    participant I as AddPlannedPortionInteractor
    participant D as Planned Meal DAO
    participant P as AddPlannedPortionPresenter

    User->>V: Select food, meal slot, and quantity
    V->>C: Submit planned portion
    C->>I: Execute input data
    I->>D: Retrieve plan, schedule, and food
    D-->>I: Return requested data

    alt Valid input and existing records
        I->>I: Calculate portion nutrition
        I->>D: Save updated meal plan

        alt Successful save
            D-->>I: Success
            I->>P: Prepare success view
        else Failed save
            I->>P: Prepare failure view
        end

    else Invalid input or missing records
        I->>P: Prepare failure view
    end

    P-->>V: Update through ViewModel
    V-->>User: Display result
```

#### User Story 3 — Recipe Generation: Generate Meal

```mermaid
sequenceDiagram
    actor User
    participant V as GenerateMealView
    participant C as GenerateMealController
    participant I as GenerateMealInteractor
    participant R as Recipe Search
    participant P as GenerateMealPresenter

    User->>V: Select ingredients and target
    V->>C: Generate meal
    C->>I: Execute input data
    I->>R: Search using selected foods

    Note over R: Resolve recipes, measurements, and nutritional information

    R-->>I: Return recipe results
    I->>P: Prepare recipe output
    P-->>V: Update through ViewModel
    V-->>User: Display recipes and incomplete data

    opt Correct ingredient values
        User->>V: Edit ingredient information
        V->>C: Submit correction
        C->>I: Correct ingredient
        I->>P: Return recalculated result
        P-->>V: Update through ViewModel
    end
```

#### User Story 3 — Recipe Generation: Save Generated Dish

```mermaid
sequenceDiagram
    actor User
    participant V as GenerateMealView
    participant C as GenerateMealController
    participant I as SaveGeneratedDishInteractor
    participant D as User History DAO
    participant P as GenerateMealPresenter

    User->>V: Select date and meal slot
    V->>C: Submit dish snapshot
    C->>I: Execute save request
    I->>D: Retrieve plan and schedule
    D-->>I: Plan and slot information

    alt Valid dish and destination
        I->>D: Save updated plan with dish

        alt Successful save
            D-->>I: Success
            I->>P: Prepare success result
        else Failed save
            I->>P: Prepare failure result
        end

    else Invalid data
        I->>P: Prepare failure result
    end

    P-->>V: Update through ViewModel
    V-->>User: Display save result
```

The generated-dish saving workflow does not write to the Food Bank.

#### User Story 4 — Nutritional Summary and Diet History: View Daily Summary

```mermaid
sequenceDiagram
    actor User
    participant V as DailySummaryView
    participant C as DailySummaryController
    participant I as DailySummaryInteractor
    participant D as Daily Summary DAO
    participant P as DailySummaryPresenter

    User->>V: Select a date
    V->>C: Request daily summary
    C->>I: Execute input data
    I->>D: Retrieve daily plan and food log
    D-->>I: Return planned and actual records
    I->>I: Prepare nutritional summary
    I->>P: Present summary output
    P-->>V: Update through ViewModel
    V-->>User: Display planned and actual nutrition
```

---

## How to Run

### Prerequisites

- Java Development Kit (JDK) 11 or later.
- Apache Maven.
- IntelliJ IDEA or another Java IDE.
- A graphical desktop environment for the Swing application.
- Internet access for external food and recipe searches.

### 1. Clone the Repository

```bash
git clone https://github.com/Toooooooooony/NutriTrack.git
cd NutriTrack
```

### 2. Configure API Keys

API keys are read from environment variables. Set them in the IntelliJ run configuration or in the environment used to launch the application.

| Environment Variable | Purpose |
|---|---|
| `USDA_API_KEY` | USDA food search and nutritional lookup. |
| `THEMEALDB_API_KEY` | Optional TheMealDB API key. The application uses its development key by default. |
| `SPOONACULAR_API_KEY` | Optional additional recipe and ingredient measurement support. |

Never commit API keys or personal credentials to the repository.

Local application features remain separate from external API availability.

### 3. Launch NutriTrack

1. Open the cloned repository in IntelliJ IDEA as a Maven project.
2. Select a compatible JDK and allow Maven to resolve dependencies.
3. Open `src/main/java/app/Main.java`.
4. Run `app.Main` with the repository root as the working directory.

The application opens with four tabs:

- Food Bank
- Meal Generator
- Daily Summary
- Diet History

### 4. Run Automated Tests

NutriTrack uses JUnit 5 and Maven to support automated unit, integration, and regression testing.

Run the standard automated test suite:

```bash
mvn clean test
```

To include tests that require a graphical desktop environment, run:

```bash
mvn clean test "-Djava.awt.headless=false"
```

To run Maven verification and the configured Checkstyle checks:

```bash
mvn clean verify
```

The automated tests cover:

- Domain entities and nutritional calculations.
- Use-case interactors.
- Interface adapters and presenters.
- Data-access objects and JSON persistence.
- External API integrations.
- Integrated application workflows.
- Selected Swing view behavior.

The default headless configuration may skip tests that require Swing windows.

### 5. Code Quality and Checkstyle

NutriTrack integrates Checkstyle through the Maven Checkstyle Plugin using Google's predefined Java coding standards (`google_checks.xml`).

Checkstyle analyzes both production and test source code to identify coding standard inconsistencies, including:

- Class, method, variable, and package naming conventions.
- Indentation, whitespace, and brace placement.
- Import ordering and wildcard imports.
- Line length and documentation formatting.
- Variable declaration and code organization conventions.

To run Checkstyle independently:

```bash
mvn checkstyle:check
```

To generate an HTML Checkstyle report:

```bash
mvn checkstyle:checkstyle
```

The generated report can be found at:

```text
target/site/checkstyle.html
```

To run automated tests and Checkstyle together:

```bash
mvn clean verify
```

To include graphical Swing tests during verification:

```bash
mvn clean verify "-Djava.awt.headless=false"
```

Checkstyle is configured to report coding standard findings without failing the Maven build. Developers should review the reported warnings and violations rather than relying solely on the build status.

The project currently follows four-space indentation in much of its source code, while the predefined Google configuration expects two-space indentation. Consequently, formatting-related warnings may be reported even when the application compiles and its automated tests pass.

Checkstyle complements automated testing and code reviews by providing reproducible static analysis of coding conventions. Its results support ongoing improvements to readability, consistency, and maintainability.

---

## Notes

### Persistence and Presentation Data

NutriTrack loads and saves local data through the following JSON files:

- `data/food_bank.json`
- `data/user_history.json`

The repository includes synthetic presentation data containing 50 foods and 15 days of planned and recorded meals from November 22 to December 6, 2026.

No additional initialization or data-generation scripts are required.

To start with an empty database:

1. Close the application.
2. Back up both JSON files.
3. Remove the local copies of the JSON files.
4. Relaunch `app.Main`.

Do not commit personal records or unintended runtime changes to the shared repository.

### Known Limitations

- Recipe search and nutrient availability depend on external providers, their available data, and service limits.
- Recipe quantities and nutritional values are estimates. Some ingredient weights or nutrients may remain unknown.
- Incomplete results are identified, and eligible incomplete dishes require confirmation before being saved.
- The calorie target is a recipe-generation input, not a guarantee of exact nutritional information when source data is incomplete.
- NutriTrack is a course project for food tracking and meal organization, not a clinical nutrition tool.

### Implementation and Design Status

The application implements 22 interactor-based use cases organized under four major user stories.

The implementation applies Clean Architecture through independent domain entities, explicit use-case boundaries, data-transfer objects, interface adapters, data-access interfaces, and dependency injection.

The project also applies SOLID principles through the separation of responsibilities, abstraction of external dependencies, and reusable architectural components.

Further improvements can focus on reducing large view responsibilities, refining interface segregation, and strengthening regression tests without changing the core user workflows.