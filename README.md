# Workout Tracker

## Team Information

### Team Members
- Gordon Wei
- Nicholas Zhang
- Randal Baumer
- Michael Li

---

## Project Description

### Domain
Health and Fitness

Workout Tracker is a Java desktop application (Swing, styled with FlatLaf) for planning and logging strength and running workouts. Users build reusable **routines** from a catalog of exercises, set **goals** for individual exercises, **log workouts** (either from scratch or by starting from a routine), and review their **workout history** to see how they have progressed. Exercise names and instructions come from the ExerciseDB API, and routines, goals and workout history are saved locally as JSON. The program follows Clean Architecture: entities, use-case interactors, interface adapters (controllers, presenters and view models) and views are kept in separate layers.

---

## User Stories

### User Story 1
As a user, I want to create a routine and choose which exercises it contains, so that I can plan my training week.

### User Story 2
As a user, I want to set goals for specific exercises (target reps and weight, or target time and pace), so that I have clear targets to work toward.

### User Story 3
As a user, I want to mark a goal as completed, so that I can see which targets I have reached.

### User Story 4
As a user, I want to search for exercises and read their instructions, so that I can add the right exercises and perform them correctly.

### User Story 5
As a user, I want to log a workout with the exercises, sets, reps and weight I did, so that I can keep track of my training.

### User Story 6
As a user, I want to start a workout from one of my routines, so that I do not have to re-enter the same exercises every time.

### User Story 7
As a user, I want to track runs by time and pace, so that I can monitor my running performance.

### User Story 8
As a user, I want to view, search and sort my workout history, so that I can see whether I have improved over time.

### User Story 9
As a user, I want to edit a previous workout, so that I can fix mistakes in what I logged.

### User Story 10
As a user, I want one dashboard that ties all of these features together, so that I can reach everything from one place.

---

## Use Cases

### Use Case 1: Manage Routines
**Primary Actor:** User  
**Precondition:** None.  
**Trigger:** The user opens the Routines screen and clicks **+ Add Routine**.  
**Main Success Scenario:**
1. The system shows the user's saved routines.
2. The user enters a name for the new routine and submits it.
3. The system creates the routine and saves it.
4. The system opens the Routine Editor for the new routine.
5. The user adds exercises to the routine (or removes them).
6. The system saves the updated routine.

**Extensions:**
- 2a. The name is blank → the system shows "Routine name cannot be blank." → the user re-enters a name.
- 2b. A routine with this name already exists → the system shows an error → the user re-enters a name.
- 2c. The user cancels → no routine is created → the use case ends.
- 5a. The exercise is already in the routine → the system shows an error → the routine is unchanged.
- 5b. The user deletes the routine → the system removes it from the saved routines.

**Success Outcome:** The routine and its exercises are saved and appear in the user's routine list.

### Use Case 2: Set and Track Goals
**Primary Actor:** User  
**Precondition:** None.  
**Trigger:** The user chooses to create a goal.  
**Main Success Scenario:**
1. The user picks an exercise and a goal type (Strength or Running).
2. The user enters a target: reps and weight for strength, or time and pace for running.
3. The system creates the goal and saves it.
4. The system shows the user's goals.
5. When the user reaches a target, they mark the goal as completed.
6. The system records the completion date and saves the goal.

**Extensions:**
- 2a. The target is invalid (for example, a target of zero, a negative weight, or a running goal with no pace) → the system shows an error → no goal is created.
- 5a. The goal no longer exists → the system shows "That goal does not exist."
- The user deletes a goal → the system removes it from the saved goals.

**Success Outcome:** The goal is saved, and once completed it shows its completion date.

### Use Case 3: Search Exercises
**Primary Actor:** User  
**Precondition:** The device is connected to the internet.  
**Trigger:** The user types an exercise name or part of one into the exercise search.  
**Main Success Scenario:**
1. The user enters a search term.
2. The system queries the ExerciseDB API.
3. The system shows the names of matching exercises.
4. The user selects an exercise.
5. The system shows that exercise's step-by-step instructions.

**Extensions:**
- 1a. The search term is blank → the system asks the user to enter an exercise name.
- 2a. The API request fails → the system reports that the search could not be completed.

**Success Outcome:** The user finds the exercise they want and can add it to a routine or workout.

### Use Case 4: Log a Workout
**Primary Actor:** User  
**Precondition:** None.  
**Trigger:** The user opens the Workout Editor to start a new workout.  
**Main Success Scenario:**
1. The system creates a workout draft timestamped with the current date and time.
2. The user adds exercises, entering sets, reps or time, and weight or pace for each one.
3. The system updates the draft after every change.
4. The user submits the workout.
5. The system saves the workout to the workout history and clears the draft.

**Extensions:**
- 1a. An unfinished draft already exists → the system restores it instead of creating a new one.
- 2a. The user removes an exercise → the system removes it from the draft.
- 4a. The draft has no exercises → the system shows "A workout must contain at least one exercise before it can be submitted."
- 4b. The workout cannot be saved → the system shows an error and keeps the draft.
- The user discards the draft → the draft is deleted and the workout history is unchanged → the use case ends.

**Success Outcome:** The workout history contains the newly logged workout.

### Use Case 5: Start a Workout from a Routine
**Primary Actor:** User  
**Precondition:** The user has at least one saved routine.  
**Trigger:** The user clicks **Use a Routine** and chooses a routine.  
**Main Success Scenario:**
1. The user chooses a routine.
2. The system creates a workout draft named after the routine, containing each of the routine's exercises.
3. The system opens the draft in the Workout Editor, where the user continues with Use Case 4.

**Extensions:**
- 1a. A workout draft already exists → the system asks the user to finish or discard it first.
- 1b. The routine no longer exists → the system shows "Routine not found."

**Success Outcome:** A workout draft pre-filled with the routine's exercises is ready to be logged.

### Use Case 6: View Workout History
**Primary Actor:** User  
**Precondition:** None.  
**Trigger:** The user opens the workout history.  
**Main Success Scenario:**
1. The user optionally enters search text and chooses newest-first or oldest-first.
2. The system loads every saved workout.
3. The system keeps the workouts whose name, or any of whose exercise names, contain the search text.
4. The system sorts them by date, then by name.
5. The system shows each workout with its exercises, sets, reps or time, and weight or pace.

**Extensions:**
- 2a. The history cannot be read → the system shows "Unable to load workout history. Please try again."

**Success Outcome:** The user sees their workout history, filtered and sorted as requested.

### Use Case 7: Edit a Workout
**Primary Actor:** User  
**Precondition:** The workout history contains at least one workout.  
**Trigger:** The user selects a workout in their history and chooses to edit it.  
**Main Success Scenario:**
1. The system opens the selected workout as an edit draft.
2. The user changes, adds or removes exercises.
3. The user submits the changes.
4. The system replaces the original workout in the history.

**Extensions:**
- The user discards the edit → the original workout is unchanged → the use case ends.

**Success Outcome:** The workout history shows the corrected workout.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Randal Baumer | Manage Routines; Set and Track Goals; Search Exercises (ExerciseDB API) |
| Gordon Wei | Start a Workout from a Routine |
| Michael Ming Hao Li | Log a Workout |
| Nicholas Zhang | View Workout History |

---

## Entities

### Routine
A reusable workout plan: a unique `id`, a `name`, and an ordered list of exercise names. Exercise names cannot be blank or repeated, and the routine name cannot be blank.

### Goal
A target for one exercise: `id`, `exerciseName`, `type` (a `GoalType`), `targetRepsOrTime`, `targetWeightOrPace`, `completed`, and `completedAt`. A goal records its completion time when it is marked completed.

### GoalType
An enumeration of goal kinds: `STRENGTH` or `RUNNING`.

### Exercise
One logged exercise (immutable): `name`, `loggedAt`, `sets`, `repsOrTime` and `weightOrPace`. The last two fields cover both strength exercises (reps and weight) and runs (time and pace).

### Workout
One logged training session (immutable): `name`, `loggedAt` and a list of `Exercise`s. If no name is given, the formatted date and time is used.

### WorkoutDraft
A workout that is still being created or edited. It holds the working `Workout`, whether it is a new workout, and, for an edit, the date and time of the original saved workout.

---

## API Usage

**API Name:** ExerciseDB API (open-source version)

**Documentation:** [https://oss.exercisedb.dev](https://oss.exercisedb.dev)

**How it is used in the program:**  
`data_access.ExerciseDbApi` implements the `ExerciseCatalogGateway` interface using Java's `HttpClient` and parses the JSON responses with Gson.
- **Search exercises:** `GET /api/v1/exercises/search?search={query}` returns the names of exercises that match the user's search.
- **Exercise instructions:** finds the exercise by name, then calls `GET /api/v1/exercises/{exerciseId}` and returns its step-by-step instructions.

---

## Design Diagrams

### UML Class Diagram


### Sequence Diagrams

---

## How to Run

**Requirements:** JDK 11 or newer, and Maven (bundled with IntelliJ IDEA). The exercise search needs an internet connection.

1. Clone the repository:
   ```
   git clone https://github.com/baumerr/team-project.git
   cd team-project
   ```
2. Open the project in IntelliJ IDEA as a Maven project so it downloads the dependencies: Gson, FlatLaf and JUnit.
3. Run `app.Main`.
4. To run the tests:
   ```
   mvn test
   ```

Routines are saved to `data/routines.json` in the project folder. The file is created on first run and is ignored by Git.

---

## Notes

- **Status:** Routines are wired into the app end to end. The Goal, Log Workout and Workout History use cases have their interactors, data access and tests in place. Their screens are still being connected to the main window.
- **Edit a Workout** is partly in place: `WorkoutDraft` already supports edit drafts, but there is no interactor for it yet.
- **Exercise history per exercise, run-specific views, and the meal and nutrition tracker** were in our original plan and are not implemented yet.
- The code follows the team's customized Google Java Style Checkstyle configuration (`google_checks.xml`).
