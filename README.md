# Team Project

Please keep this up-to-date with information about your project throughout the term.

The readme should include information such as:
- a summary of what your application is all about
- a list of the user stories, along with who is responsible for each one
- information about the API(s) that your project uses 
- screenshots or animations demonstrating current functionality

By keeping this README up-to-date,
your team will find it easier to prepare for the final presentation
at the end of the term.

# Cuble
## Team Information
### Team Members
Adrian Arrojo  
Tanish Ariyur  
Song Hyeokjae  
Jiu Lee

---
## Project Description
### Domain: 
Recreation & Competition 

### Description:
Cuble is a Daily Rubik's Cube Challenge game, providing daily scrambles for users, inspired by Wordle. Users can track their daily scramble progress and view their global rankings in a range of official WCA events.

---

## User Stories
### User Story 1
As a cuber, I want to solve the daily scramble (Tanish)

### User Story 2
As a cuber, I want to view a daily leaderboard to see where I globally rank, and see the top cubers and solve times for the day. (Jiu)

### User Story 3
As a cuber, I want to be able to view my past daily scramble solve times, so I can measure my progress (Jae)

### User Story 4
As a cuber, I want to create an account and login so I can solve the daily scramble and track my solves (Adrian)

### User Story 5
As a cuber, I want to send a friend request so I can compare times with my friends (Adrian)

## Use Cases
### Use Case 1 (Tanish)
Solve the daily scramble(s) and save it.

#### Primary Actor
The user (player) who wants to solve the Daily Scramble
#### Preconditions
- The user is logged in to their Cuble account
- The user has selected a Daily Scramble challenge (out of the options: 2x2x2, 3x3x3, 4x4x4, 5x5x5, 6x6x6, 7x7x7, Skewb, 
Megaminx, Pyraminx, Square-1)
- The user has not yet attempted the selected Daily Scramble challenge for that day
#### Trigger
The user clicks “Solve Daily Scramble”, prompting them to the Daily Scramble view. Then, the user can select the desired challenge to see the scramble of the day, and hold the space bar for at least 2 seconds, then release it to begin the timer.
#### Success Outcome
When the user ends the timer (by clicking their spacebar while the timer is on), the scramble is deemed “solved”, and the Solve is saved to the user’s account, tracking the scramble and the time taken to solve (i.e. the Solve is recorded as soon as the timer is stopped).

#### Main Success Scenario:
    i. The user asks to solve the daily scramble
    ii. The user is prompted to the Daily Scramble view (no scramble displayed yet).
    iii. The user selects a scramble from the dropdown menu, featuring 10 different WCA challenges.
    iv. The system checks whether the user has solved the selected challenge for that day. 
        - If yes, "Already Solved" is displayed, with the solve time for that day.
        - If not, the scramble is displayed, and the user may begin the solve. 
    v. The user holds the spacebar for at least 2 seconds, then releases to start the timer.
    vi. The system begins the timer when the user releases the spacebar (releasing before 2 seconds cancels)
    vii. The user clicks the spacebar once, while the timer is running, to stop the timer.
    viii. The system saves the scramble, and time taken, as a Solve, for the user.
    ix. The system displays the time taken for the user to solve today’s Daily Scramble, for the selected challenge.

### Use Case 2 (Jae)
View and query my past daily scramble times. 

#### Primary Actor 
The user (player) who wants to view and query their past Daily Scramble times.
#### Preconditions
- The user is logged in to their Cuble account
#### Trigger
The user clicks "View Past Times", prompting them to the Past Times view, where they can see their previous times represented in a histogram (Scramble Time vs. Solve Date). If the user has no previous Daily Scramble times, then the histogram will have no data. The user can then click "View Histogram" or "View List" to toggle between the histogram view and the list view, where the list view shows the past times in a tabular format. In either view, the user can filter their past times by Solve Type and date range. 
#### Success Outcome
When the user is able to view the histogram/list of their previous times. 

#### Main Success Scenario:
    i. The user asks to view their past Daily Scrambles
    ii. The user is prompted to the Past Times view
    iii. The system requests this user's past daily scramble times
    iv. The system constructs the histogram and list view, and shows the histogram in the view (hiding the table)
    v. If the user toggles between the histogram and list view, the corresponding view type will be displayed.
    vi. If the user applies filters, the system will update both the histogram and list view.

### Use Case 3 (Jiu)
View the daily leaderboard, displaying top solve times from cubers for that daily scramble

#### Primary Actor
the user (cuber) who wants to check their rank and see the fastest record for the day
#### Preconditions:
The user is logged in to their Cuble account
Leaderboard data is available by the selected date and the cube type
#### Trigger 
the user selects “view daily leaderboard”
#### Success Outcome
The system displays leaderboard for the selected date and cube type, showing the top 10 cubers and the user’s rank if they have a solve record.

#### Main Success Scenario 
    i. The user asks to view the Daily Leaderboard
    ii. The system displays the leaderboard for the current day, refreshed with that day’s recorded solves
    iii. The user selects a cube type and date to filter the leaderboard
    iv. The system displays the top 10 cubers and their solve times matching the selected filters.
    vi. If the user has a solve record for the selected date and cube type, the system displays their rank.
    v. The user selects “view more” to see the next 10 cubers 
    vi. The system displays the next 10 results. The user can repeat this to view more results.

### Use Case 4 (Adrian)
Signup and login:

#### Primary Actor
The user who wants to login
#### Preconditions
- The user does not have a Cuble account, or;
- The user is not logged in to their Cuble account
#### Trigger
The user clicks “Create Account”, prompting them to create a username and password. Or, they select "Login" to enter their existing username and password
#### Success Outcome
The user is created and saved in the database, or the user is now logged in and can solve the daily scramble.

#### Main Success Scenario:
    i. The user asks to create an account and enters a username and password
    ii. The system checks that the username does not already exist
    iii. The system saves the user in the database
    iv. The user is prompted to login and enters their username and password
    v. The system obtains the users data from the database
    vi. The user is now logged in and can solve the daily scramble

### Use Case 5 (Adrian)
Send friend request and view friends times:

#### Primary Actor
The user who wants to send a friend request
#### Preconditions
- The user is logged in
- The user is not already friends with the other user and there is no pending request between them
#### Trigger
The user searches for a username and asks the system to send a friend request to that user
#### Success Outcome
The request is recorded as pending and the other user can see the request

#### Main Success Scenario:
    i. The user asks to send a friend request
    ii. The system checks that the two users are not friends and that there is no pending request
    iii. The system records the pending friend request
    iv. The system shows the user that the request is pending
    v. The other user can now view and accept the request
    vi. Both users can now view each others daily scramble times on the friends leaderboard
---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Tanish | Solve the daily scramble and save it |
| Jiu | View the daily leaderboard |
| Jae | View previous daily scramble solve times |
| Adrian | Signup and login, send friend request |
---
## Entities
### Cuber
### Scramble
The daily for one puzzle type on one date (puzzle type, date, scramble moves).
### PuzzleType
An enum of the 10 supported WCA events: 2x2x2, 3x3x3, 4x4x4, 5x5x5, 6x6x6, 7x7x7, Skewb, Megaminx, Pyraminx and Square-1.
### Timer
Not a separate entity class: the stopwatch runs in `DailyScrambleView`, and the measured solve time (in milliseconds) is saved on the `Solve`.
### Solve
A user's completed solve of a daily scramble (username, scramble, solve time in milliseconds)
### Leaderboard
---
## API Usage
**API Name:** TNoodle Library - the official WCA scramble program
**Documentation:** https://github.com/thewca/tnoodle-lib 
**How it is used in the program:** `TNoodleScrambleProvider` uses TNoodle's `lib-scrambles` to generate an official WCA scramble for the selected puzzle.
The first time anyone requests a puzzle's scramble on a given day, `MongoDailyScrambleProvider` generates it with
TNoodle and stores it in the `dailyScrambles` collection; every later request that day reads the stored scramble,
so all users solve the same scramble.


## Database
**Service:** MongoDB Atlas (free M0 tier), database `cuble`.
**Driver:** `org.mongodb:mongodb-driver-sync` (see `pom.xml`).
**Access:** all database code lives in `data_access/`. DAOs get the shared connection from `MongoConnection.getDatabase()`.

### Formats for Data
- Dates are stored as `"yyyy-MM-dd"` strings
- Puzzle types are stored as the `PuzzleType` enum's `name()` (e.g. `"THREE"`, not `"3x3x3"`)
- Solve times are stored as a `long` in milliseconds

---
## Design Diagrams
### UML Class Diagram

#### Use Case 1: Solve the daily scramble
![Use Case 1 class diagram](docs/diagrams/uc1-class-diagram.png)

#### Use Case 2: View past solve times
![Use Case 2 class diagram](docs/diagrams/uc2-class-diagram.png)

### Use Case 3: Display Leaderboard
![Use Case 3 class diagram](docs/diagrams/classdiagram_leaderboard.png)

### Use Case 4: Signup and Login
![Use Case 4 class diagram](docs/diagrams/uc4-account_class_diagram.png)

### Use Case 5: Friends System
![Use Case 3 class diagram](docs/diagrams/uc5-friends_class_diagram.png)

### Sequence Diagrams

#### Use Case 1a: Load today's scramble
![Load scramble sequence diagram](docs/diagrams/uc1-sequence-load-scramble.png)

#### Use Case 1b: Time and submit a Solve
![Submit solve sequence diagram](docs/diagrams/uc1-sequence-submit-solve.png)

#### Use Case 2: View past solve times
![View past times sequence diagram](docs/diagrams/uc2-sequence-view-past-times.png)

#### Use Case 3a : Load Leaderboard
![Load_leaderboard sequence diagram](docs/diagrams/sequencediagram_leaderboard.png)

#### Use Case 3b : Display Leaderboard
![Display_leaderboard sequence diagram](docs/diagrams/sequencediagram_displayleaderboard.png)

#### Use Case 4a : Signup
![Display_leaderboard sequence diagram](docs/diagrams/uc4-account_sequence_diagram_signup.png)

#### Use Case 4b : Login
![Display_leaderboard sequence diagram](docs/diagrams/uc4-account_sequence_diagram_login.png)

#### Use Case 4c : Logout
![Display_leaderboard sequence diagram](docs/diagrams/uc4-account_sequence_diagram_logout.png)

#### Use Case 5 : Friends System
![Display_leaderboard sequence diagram](docs/diagrams/uc5-friends_sequence_diagram.png)

---
## How to Run
### Requirements
- **JDK 11** or newer
- **Maven**
- An internet connection, since accounts, scrambles and solves are stored in a MongoDB Atlas database
- A **MongoDB connection string** (see Step 1)


### 1. Set the database connection
After cloning the project, connect the project to the MongoDB Atlas database.
Cuble reads its connection string from an environment variable named `MONGODB_URI`. Ask a team member for it, or use your own MongoDB Atlas cluster. Cuble creates the `cuble` database and its collections when data is first saved.

The connection string has this format:
```
mongodb+srv://<username>:<password>@<cluster-address>/
```

**Windows (PowerShell):**
```
[Environment]::SetEnvironmentVariable("MONGODB_URI", "<connection string>", "User")
```
**macOS (zsh):** add this line to `~/.zshrc`. **Linux (bash):** add it to `~/.bashrc`.
```
export MONGODB_URI='<connection string>'
```
Then fully restart your terminal and IntelliJ so that they pick up the variable.

### 3. Run the app
**These instructions are for IntelliJ IDEA:**
1. Open the `team-project` folder (let Maven download the dependencies).
2. Open `src/main/java/app/Main.java` and run the `Main` class.
- Instructions are analagous if other IDEs are used.

**Terminal:**
```
mvn compile exec:java "-Dexec.mainClass=app.Main"
```

### 4. Use the app
1. Click **Create account** and sign up, then log in.
2. Welcome to Cuble! Choose an option from the home screen:
    - **Solve Daily Scramble:** pick a puzzle and scramble your cube. Hold the space bar for at least 2 seconds and release it to start the timer, then press it again to stop. Each puzzle can be solved once per day.
    - **Leaderboard:** see the fastest solves and your rank for a puzzle and date.
    - **View Past Times:** see your previous solves as a histogram or a list.

### Running the tests
```
mvn test
```

### Troubleshooting
| Problem | Solution |
|---------|----------|
| `Environment variable MONGODB_URI is not set` | Complete step 2, then restart your terminal and IntelliJ. |
| `MongoTimeoutException`, or the app freezes while connecting | Check your internet connection and the connection string. Your IP address must also be allowed in Atlas under **Network Access**. |
| `Failed looking up SRV record` | The cluster address in `MONGODB_URI` is wrong, or still a placeholder. |
| A scramble takes a few seconds to appear | This is normal the first time a puzzle is opened each day, while its scramble is generated. |

---
## Notes
[Any additional project information.]
