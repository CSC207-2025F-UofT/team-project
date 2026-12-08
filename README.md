# Workout Tracker

## Team Information

**Team Name:** 

### Team Members
- Gordon Wei
- Nicholas Zhang
- Randal Baumer
- Michael Li

---

## Project Description

### Domain
Health and Fitness

Workout Tracker is a Java desktop application for planning and logging strength and running workouts. It is built with Swing and styled with FlatLaf.

With it, users can:
- build reusable **routines** from a catalog of exercises;
- set **goals** for individual exercises;
- **log workouts**, either from scratch or by starting from a routine;
- review their **workout history** to see how they have progressed.

Exercise names and step-by-step instructions come from the ExerciseDB API. Routines, goals and workout history are saved locally as JSON files.

### Specification
A **user** plans their training by creating **routines**. A routine has a name and a list of **exercises**. To find an exercise, the user **searches** the exercise catalog and can **read its instructions** before **adding** it to the routine. The user can also **remove** exercises from a routine or **delete** the whole routine.

The user can **set goals** for an exercise. A strength goal has a target number of **reps** and a target **weight**. A running goal has a target **distance** and **time**. When the user reaches a goal, they **mark it as completed**, and the app records the date.

To **log a workout**, the user **starts** a new **workout** or **starts from a routine**, which fills the workout with that routine's exercises. For each exercise, the user enters the number of **sets** and either reps and weight or, for a run, distance and time, from which the app shows the **pace**. The unfinished workout is kept as a **draft** until the user **completes** it, which saves it to their **workout history**, or **discards** it. The user can **view** their workout history, **search** it by workout or exercise name, and **sort** it from newest or oldest first.

The program follows Clean Architecture. Entities, use-case interactors, interface adapters (controllers, presenters and view models) and views are kept in separate layers, and inner layers never depend on outer ones.

---

## User Stories

### User Story 1
As a user, I want to create a routine so I can plan my week. *(Use Cases 1 and 3)*

### User Story 2
As a user, I want to create a goal so I can keep myself accountable. *(Use Case 2)*

### User Story 3
As a user, I want to log a workout, so I can keep track of my reps, sets and exercises. *(Use Cases 3, 4 and 5)*

### User Story 4
As a user, I want to view my workout history to see if I've improved over time. *(Use Case 6)*

### User Story 5
As a user, I want a dashboard that allows me to access the features of the workout app. *(All use cases, through the navigation bar)*

---

## Use Cases

Use Cases 1–6 make up the **MVP** and are implemented. Use Cases 7–9 are planned for later, if time permits.

### Use Case 1: Manage Routines *(MVP)*
**Primary Actor:** User  
**Precondition:** None.  
**Trigger:** The user opens the **Routines** tab.  
**Main Success Scenario:**
1. The system shows the user's saved routines.
2. The user clicks **+ Add Routine**, enters a name and submits it.
3. The system creates the routine, saves it, and opens it for editing.
4. The user clicks **+ Add Exercise**, searches for an exercise (Use Case 3) and adds it to the routine.
5. The system saves the updated routine.
6. If needed, the user opens an exercise in the routine and removes it. The system saves the change.

**Extensions:**
- 2a. The name is blank → the system shows "Routine name cannot be blank." → the user re-enters a name.
- 2b. A routine with this name already exists → the system shows "A routine with this name already exists." → the user re-enters a name.
- 2c. The user cancels → no routine is created → the use case ends.
- 4a. The exercise is already in the routine → the system shows "Exercise already exists in routine." → the routine is unchanged.
- 6a. The user clicks **Delete Routine** and confirms → the system removes the routine from the saved routines.

**Success Outcome:** The routine and its exercises are saved and appear in the user's routine list.

### Use Case 2: Set and Track Goals *(MVP)*
**Primary Actor:** User  
**Precondition:** None.  
**Trigger:** On the **Workout** tab, the user chooses to change their goals and starts a new goal.  
**Main Success Scenario:**
1. The user searches for an exercise and chooses a goal type: **Strength** or **Running**.
2. The user enters a target:
   - for Strength, reps and weight (kg or lbs);
   - for Running, distance (km or miles) and time (hours : minutes : seconds).
3. The system creates the goal and saves it.
4. The system shows the user's goals on the Workout homepage.
5. When the user reaches a target, they mark the goal as completed.
6. The system records the completion date, saves the goal and confirms the completion.

**Extensions:**
- 2a. The target is invalid (for example, zero reps, a negative weight, or a running goal with no time) → the system shows "Cannot create goal." with the reason → no goal is created.
- 5a. The goal no longer exists → the system shows "That goal does not exist."
- 5b. The user discards a goal → the system removes it from the saved goals.

**Success Outcome:** The goal is saved and shown on the homepage. Once completed, it records its completion date.

### Use Case 3: Search Exercises *(MVP)*
**Primary Actor:** User  
**Precondition:** The device is connected to the internet.  
**Trigger:** On an add-exercise screen (for a routine, a workout or a goal), the user types an exercise name, or part of one, and clicks **Search**.  
**Main Success Scenario:**
1. The user enters a search term.
2. The system queries the ExerciseDB API on a background thread, so the window stays responsive.
3. The system shows the names of matching exercises.
4. The user selects an exercise.
5. The system fetches and shows that exercise's step-by-step instructions.

**Extensions:**
- 1a. The search term is blank → the system shows "Please enter an exercise name."
- 2a. The API request fails → the system shows "Unable to search for exercises."

**Success Outcome:** The user finds the exercise they want and can add it to a routine, a workout or a goal.

### Use Case 4: Log a Workout *(MVP)*
**Primary Actor:** User  
**Precondition:** None.  
**Trigger:** The user starts a new workout from the **Workout** tab.  
**Main Success Scenario:**
1. The system creates a workout draft timestamped with the current date and time, and opens the **Workout Editor**.
2. The user can add exercises to the workout draft in either of two ways:
  - The user clicks **+ Add Exercise**, searches for an exercise (Use Case 3) and enters:
    - the number of sets;
    - reps, or distance (km or miles);
    - weight (kg or lbs), or time.
  - The user clicks **+ Add Routine**, which opens the **My Routines** page. The user selects a routine and clicks **Start Workout / Add to Workout**.
3. When adding a routine, the system asks whether the user wants to use the routine's name as the workout's name or keep the current workout name (the default is the workout's creation time).
4. The system adds the exercise(s) to the existing workout draft and updates the editor. For exercises added through a routine, the user can select each exercise to modify its number of sets, reps or distance, and weight or time. These values are initially set to 0.
5. For a run, the system shows the estimated pace.
6. The user clicks **Complete Workout**.
7. The system saves the workout to the workout history, clears the draft, and shows a **Workout Complete!** summary.

**Extensions:**
- 1a. An unfinished draft already exists → the system reopens it instead of creating a new one.
- 2a. The exercise name is empty → the system shows "Exercise name cannot be empty."
- 2b. The user opens an exercise in the draft and deletes it → the system removes it from the draft.
- 2c. The user clicks **+ Add Routine** → the system opens the **My Routines** page, where the user can select a routine and add its exercises to the existing workout draft.
- 2d. The user chooses to use the routine's name → the system updates the workout name to match the selected routine.
- 2e. The user chooses to keep the current workout name → the system retains the existing workout name.
- 6a. The draft has no exercises, or the workout cannot be saved → the system shows "Unable to complete workout. Please try again." and keeps the draft.
- 6b. The user clicks **← Discard Workout** → the draft is deleted and the workout history is unchanged → the use case ends.

**Success Outcome:** The workout history contains the newly logged workout.

### Use Case 5: Start a Workout from a Routine *(MVP)*
**Primary Actor:** User  
**Precondition:** The user has at least one saved routine.  
**Trigger:** On the **Routines** tab, or through **Use a Routine** on the Workout tab, the user opens a routine and clicks **Start Workout / Add to Workout**.  
**Main Success Scenario:**
1. The system asks whether to name the workout after the routine.
2. The user chooses **Use routine name** or **Keep current / default name**.
3. The system creates a workout draft containing each of the routine's exercises.
4. The system opens the draft in the Workout Editor, where the user continues with Use Case 4.

**Extensions:**
- 3a. A workout draft already exists → the system adds the routine's exercises to that draft and keeps its date. It renames the draft only if the user chose the routine name.
- 3b. The routine no longer exists → the system reports "Routine not found."

**Success Outcome:** A workout draft containing the routine's exercises is ready to be logged.

### Use Case 6: View Workout History *(MVP)*
**Primary Actor:** User  
**Precondition:** None.  
**Trigger:** The user opens the **History** tab.  
**Main Success Scenario:**
1. The user can type search text, and can switch between newest-first and oldest-first with the **Newest first** toggle.
2. The system loads every saved workout.
3. The system keeps the workouts whose name, or the name of one of their exercises, contains the search text.
4. The system sorts the workouts by date, then by name, and shows them as a list.
5. The user opens a workout to see its exercises.
6. The user opens an exercise to see its sets, reps or distance, and weight or time.

**Extensions:**
- 2a. The history cannot be read → the system shows "Unable to load workout history. Please try again."
- 4a. No workouts match → the system shows an empty list.

**Success Outcome:** The user sees their workout history, filtered and sorted as requested, and can open the details of any workout and exercise.

### Use Case 7: Edit a Workout *(later)*
**Primary Actor:** User  
**Precondition:** The workout history contains at least one workout.  
**Trigger:** The user opens a workout in their history and chooses to edit it.  
**Main Success Scenario:**
1. The system opens the selected workout as an edit draft.
2. The user changes, adds or removes exercises.
3. The user submits the changes.
4. The system replaces the original workout in the history.

**Extensions:**
- 3a. The user discards the edit → the original workout is unchanged → the use case ends.

**Success Outcome:** The workout history shows the corrected workout.

### Use Case 8: View Exercise History *(later)*
**Primary Actor:** User  
**Precondition:** 
**Trigger:** The user opens the History tab and chooses an exercise.  
**Main Success Scenario:**
1. The user chooses an exercise.
2. The system retrieves every logged entry of that exercise.
3. The system shows the user's sets, reps or distance, and weight or time for that exercise over time.

**Extensions:** 
**Success Outcome:** The user sees their progression on the selected exercise.

### Use Case 9: Log a Meal *(later)*
**Primary Actor:** User  
**Precondition:** 
**Trigger:** The user chooses to log a meal.  
**Main Success Scenario:**
1. The user enters the meal's name, calories, protein, carbohydrates and other nutritional information.
2. The system stores the meal.
3. The system updates the user's meal history and shows it.

**Extensions:**
- 1a. The user cancels → the meal history is unchanged → the use case ends.

**Success Outcome:** The meal history contains the newly logged meal.

---

## Minimal Viable Product (MVP)

Each lead wrote most of the use case's interactor and interfaces, its controller and presenter, and the part of the UI that triggers it and shows the result.

| Team Member | MVP Use Case |
|-------------|--------------|
| Randal Baumer | Use Case 1: Manage Routines; Use Case 2: Set and Track Goals; Use Case 3: Search Exercises (ExerciseDB API) |
| Gordon Wei | Use Case 5: Start a Workout from a Routine; app front end (navigation and screens) |
| Michael Li | Use Case 4: Log a Workout; Use a Routine: integrating routines into the workout draft |
| Nicholas Zhang | Use Case 6: View Workout History |

**Later, if time permits**

| Team Member | Use Case |
|-------------|----------|
|  | Use Case 7: Edit a Workout |
|  | Use Case 8: View Exercise History |
|  | Use Case 9: Log a Meal |

---

## Entities

### Routine
A reusable workout plan.
- **Instance variables:**
  - `id: String` (unique)
  - `name: String` (cannot be blank)
  - `exercises: List<String>` (exercise names, which cannot be blank or repeated)
- **Methods:**
  - `addExercise(String)`: throws if the name is blank or already in the routine
  - `removeExercise(String)`: throws if the name is not in the routine
  - `setName(String)`
  - `getId()`, `getName()`
  - `getExercises()`: returns a copy of the list

### Goal
A target for one exercise.
- **Instance variables:**
  - `id: String`
  - `exerciseName: String`
  - `type: GoalType`
  - `targetRepsOrTime: double`
  - `targetWeightOrPace: double`
  - `completed: boolean`
  - `completedAt: LocalDateTime`
- **Methods:**
  - `markCompleted()`: sets `completed` and records the current time
  - `isCompleted()`, `getCompletedAt()`
  - `getId()`, `getExerciseName()`, `getType()`, `getTargetRepsOrTime()`, `getTargetWeightOrPace()`
- **Validation:** the constructor rejects:
  - a blank ID or exercise name;
  - a missing type;
  - a first target that is not positive;
  - a negative second target, or a zero second target for a running goal;
  - a completion date that does not match `completed`.

### GoalType
An enumeration of goal kinds: `STRENGTH` or `RUNNING`.

### Exercise
One logged exercise. It is immutable.
- **Instance variables:**
  - `name: String`
  - `loggedAt: LocalDateTime`
  - `sets: int`
  - `repsOrDistance: double`
  - `weightOrTime: double`
- **Methods:**
  - `getName()`, `getLoggedAt()`, `getSets()`, `getRepsOrDistance()`, `getWeightOrTime()`
  - `equals`, `hashCode`, `toString`
- **Validation:** the name cannot be blank, and none of the numbers can be negative. The last two fields cover both strength exercises (reps and weight) and runs (distance and time).

### Workout
One logged training session. It is immutable.
- **Instance variables:**
  - `name: String`
  - `loggedAt: LocalDateTime`
  - `exercises: List<Exercise>`
- **Methods:**
  - `getName()`, `getLoggedAt()`, `getExercises()`
  - `equals`, `hashCode`, `toString`
- **Validation:** if no name is given, the formatted date and time is used, for example "Dec 7, 2026 18:30".

### WorkoutDraft
A workout that is still being created or edited.
- **Instance variables:**
  - `workout: Workout`
  - `isNewWorkout: boolean`
  - `originalDateTime: LocalDateTime` (the date and time of the original saved workout, for an edit)
- **Methods:**
  - `getWorkout()`, `isNewWorkout()`, `getOriginalDateTime()`
- **Validation:** a new draft cannot have an original date and time, and an edit draft must have one.

### Meal *(later)*
- **Instance variables:** `name`, `calories`, `protein`, `carbohydrates`, other nutritional information
- **Methods:** 

---

## API Usage

**API Name:** ExerciseDB API (open-source version)

**Documentation:** [https://oss.exercisedb.dev/docs](https://oss.exercisedb.dev/docs)

**Status:** Successfully called. The app calls it whenever the user searches for an exercise, and `ExerciseDbApiTest.testSearchExercises` calls the live search endpoint.

**How it is used in the program:**
- **Search exercises:** `GET /api/v1/exercises/search?search={query}` returns the names of exercises that match the user's search. It is used when adding exercises to routines, workouts and goals.
- **Exercise instructions:** the program looks up the exercise by name, then calls `GET /api/v1/exercises/{exerciseId}` and shows that exercise's step-by-step instructions.
- **Implementation:**
  - `data_access.ExerciseDbApi` implements the `ExerciseCatalogGateway` interface. It sends requests with Java's `HttpClient` and parses the JSON with Gson.
  - `SearchExerciseDataAccessObject` passes requests from the use cases to this gateway.
  - The views run each request on a background worker (`ExerciseApiWorker`), so the UI does not freeze.

---

## Design Diagrams

### User Interface
A navigation bar at the bottom of the window switches between three tabs.

| Tab | Screens |
|-----|---------|
| **Routines** | Routine list with **+ Add Routine**; New Routine form; routine editor with **+ Add Exercise**; add-exercise screen with search and instructions; routine details with **Start Workout / Add to Workout** and **Delete Routine** |
| **Workout** | Homepage showing goals, starting a new workout, and **Use a Routine**; goal list and New Goal form; goal details (complete or discard); Workout Editor with **+ Add Exercise**, **Complete Workout** and **← Discard Workout**; New Exercise form with wheel pickers; exercise details (delete); **Workout Complete!** summary |
| **History** | Workout list with search and a **Newest first** toggle; workout details; exercise details |

### UML Class Diagram

Each use case has its own class diagram, laid out by Clean Architecture layer: view and controller, input boundary and input data, interactor, output data and output boundary, presenter and view model, and data access behind an interface. No arrow crosses another arrow or passes through a class.

**Legend:** blue header = class, green header = «interface», orange header = «enumeration»; *italic* methods are abstract. A solid line with an open arrow is an association (`*` = many), a dashed line with an open arrow is a dependency, and a dashed line with a hollow triangle is a realization (implements).

**Entities**

![Entities class diagram](images/uml-entities.png)

**Use Case 1: Create a Routine**

![Create Routine class diagram](images/uml-create-routine.png)

**Use Case 2: Create a Goal**

![Create Goal class diagram](images/uml-create-goal.png)

*The `GoalType` arrows from the controller, state, view and output data are left out to keep the diagram readable.*

**Use Case 3: Search Exercises**

![Search Exercise class diagram](images/uml-search-exercise.png)

**Use Case 4: Complete Workout**

![Submit Workout class diagram](images/uml-submit-workout.png)

*The arrows from `WorkoutDraftView` to `MasterViewManager`, `MasterViewListener` and `ExerciseData`, and from `WorkoutAccessView` to `ExerciseData`, are left out to keep the diagram readable.*

**Use Case 5: Start a Workout from a Routine**

![Use Routine class diagram](images/uml-use-routine.png)

*The arrows from `RoutineAccessView` to `MasterViewManager` and `MasterViewListener` are left out to keep the diagram readable.*

**Use Case 6: View Workout History**

![Workout History class diagram](images/uml-workout-history.png)

### Sequence Diagrams

**Use Case 1: Create a Routine**

```mermaid
sequenceDiagram
    actor User
    participant View as RoutineCreationView
    participant Ctrl as RoutineCreationController
    participant Int as CreateRoutineInteractor
    participant Repo as JsonRoutineRepository
    participant Pres as RoutineCreationPresenter
    participant VM as RoutineEditingViewModel

    User->>View: enter name, submit
    View->>Ctrl: execute(routineName)
    Ctrl->>Int: execute(CreateRoutineInputData)
    Int->>Repo: findByName(name)
    alt name taken or blank
        Int->>Pres: prepareFailView(message)
        Pres-->>View: error message shown
    else valid
        Int->>Repo: save(new Routine(id, name))
        Repo-->>Int: written to routines.json
        Int->>Pres: prepareSuccessView(CreateRoutineOutputData)
        Pres->>VM: set current routine + notifyStateChanged()
        Pres->>View: switch to "routine editing"
    end
```

**Use Case 5: Start a Workout from a Routine**

```mermaid
sequenceDiagram
    actor User
    participant View as RoutineAccessView
    participant Ctrl as WorkoutUseRoutineController
    participant Int as UseRoutineInteractor
    participant Repo as JsonRoutineRepository
    participant Draft as InMemoryWorkoutDraftDataAccess
    participant Pres as WorkoutUseRoutinePresenter
    participant VM as WorkoutDraftViewModel

    User->>View: click "Start Workout / Add to Workout", choose name option
    View->>Ctrl: execute(routineId, changeWorkoutName)
    Ctrl->>Int: execute(UseRoutineInputData)
    Int->>Repo: findById(routineId)
    alt routine not found
        Int->>Pres: prepareFailView("Routine not found.")
    else found
        Int->>Draft: getDraft()
        Draft-->>Int: existing draft or null
        Int->>Int: existing exercises + routine exercises
        Int->>Draft: saveDraft(WorkoutDraft)
        Int->>Pres: prepareSuccessView(UseRoutineOutputData)
        Pres->>VM: setWorkoutDraft + notifyStateChanged()
        Pres->>View: switch to "workout draft" (Workout Editor)
    end
```

**Use Case 4: Complete Workout**

```mermaid
sequenceDiagram
    actor User
    participant View as WorkoutDraftView
    participant Ctrl as WorkoutSubmitController
    participant Int as SubmitWorkoutDraftInteractor
    participant Draft as InMemoryWorkoutDraftDataAccess
    participant Hist as WorkoutHistoryDataAccessObject
    participant Pres as WorkoutSubmitPresenter
    participant VM as WorkoutAccessViewModel

    User->>View: click "Complete Workout"
    View->>Ctrl: execute()
    Ctrl->>Int: execute(SubmitWorkoutDraftInputData)
    Int->>Draft: getDraft()
    Draft-->>Int: WorkoutDraft
    alt no draft or no exercises
        Int->>Pres: prepareFailView(message)
        Pres-->>View: error shown, draft kept
    else draft has exercises
        Int->>Hist: saveWorkout(workout)
        Hist-->>Int: saved to "workout history.json"
        Int->>Draft: clearDraft()
        Int->>Pres: prepareSuccessView(SubmitWorkoutDraftOutputData)
        Pres->>VM: setWorkoutData + notifyStateChanged()
        Pres->>View: switch to "workout access" (Workout Complete!)
    end
```

**Use Case 6: Search and Sort Workout History**

```mermaid
sequenceDiagram
    actor User
    participant View as WorkoutHistoryView
    participant Ctrl as WorkoutHistorySearchController
    participant Int as WorkoutHistoryInteractor
    participant DAO as WorkoutHistoryDataAccessObject
    participant Pres as WorkoutHistorySearchPresenter
    participant VM as WorkoutHistorySearchViewModel

    User->>View: type search text / toggle "Newest first"
    View->>Ctrl: execute(query, ascending)
    Ctrl->>Int: execute(WorkoutHistoryInputData)
    Int->>DAO: getAllWorkouts()
    alt file cannot be read
        DAO-->>Int: WorkoutHistoryDataAccessException
        Int->>Pres: prepareFailView("Unable to load workout history...")
        Pres->>VM: setErrorMessage + notifyStateChanged()
    else loaded
        DAO-->>Int: List of Workout
        Int->>Int: filter by name / exercise name, sort by date then name
        Int->>Pres: prepareSuccessView(WorkoutHistoryOutputData)
        Pres->>VM: setHistory + notifyStateChanged()
        VM-->>View: list of matching workouts is redrawn
    end
```

---

## How to Run

**Requirements:**
- JDK 16 or newer
- Maven, which comes bundled with IntelliJ IDEA
- an internet connection, for the exercise search

1. Clone the repository:
   ```
   git clone https://github.com/baumerr/team-project.git
   cd team-project
   ```
2. Open the project in IntelliJ IDEA as a Maven project, so that it downloads the dependencies (Gson, FlatLaf and JUnit).
3. Run `app.Main`. The window opens on the **Workout Homepage** tab. Use the bar at the bottom to switch between **Routines**, **Workout Homepage** and **Workout History**.
4. To run the tests:
   ```
   mvn test
   ```

**Saved data:** the app stores its data in the `data/` folder of the project directory, in three files:
- `routines.json`
- `goals.json`
- `workout history.json`

The files are created on first run and are ignored by Git. To start with a clean slate, delete them while the app is closed.

---

## Notes

- **Testing:** JUnit tests are in `src/test/java`. They cover:
  - the interactors for routines, goals, logging workouts and workout history;
  - the JSON repositories;
  - the ExerciseDB client.
- **Routines store exercise names only.** Sets, reps and weights are entered when a routine is used to start a workout.
- **Edit a Workout (Use Case 7)** is partly prepared: `WorkoutDraft` already supports edit drafts, but there is no interactor for it yet.
- **Code style:** the code follows the team's customized Google Java Style Checkstyle configuration (`google_checks.xml`).
- **Development workflow:** 
