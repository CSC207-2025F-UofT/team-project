<div align="center">

<img src="src/assets/logo.png" alt="Family Feud logo" width="320">

# Family Feud

A desktop Family Feud game show app built in Java Swing, following Clean Architecture, and backed by MongoDB.

![Java](https://img.shields.io/badge/Java-11-orange)
![Build](https://img.shields.io/badge/build-Maven-blue)
![Database](https://img.shields.io/badge/database-MongoDB-green)

</div>

---

## Table of Contents

- [Team Information](#team-information)
- [Project Description](#project-description)
- [User Stories](#user-stories)
- [Use Cases](#use-cases)
- [Minimal Viable Product (MVP)](#minimal-viable-product-mvp)
- [Entities](#entities)
- [API Usage](#api-usage)
- [Design Diagrams](#design-diagrams)
- [How to Run](#how-to-run)
- [Notes](#notes)

---

## Team Information

### Team Members

- Charles Neale
- Caleb Gawthroupe
- Kevin Liu
- Jacob Chislett
- Eric Wu

---

## Project Description

- We are creating a Family Feud game show app that interacts with an external API to store and fetch questions.
- We are also storing teams that have played along with full game history of their game.

### Domain

- Entertainment

---

## User Stories

1. As a host, I want to create custom questions and answers, and save them, so that players can play the game in the future.
2. As a player, I want each round's question displayed with the correct number of hidden answers, so that I know how many answers there are to find.
3. As a host, I want to be able to type in a guess and see if it on the board, so that teams can earn points.
4. As a player, I want my team score tracked and displayed throughout the game and saved between sessions, so we can track our teams history.
5. As a user, I want a main menu that can start a game, manage questions, check history and exit, so that I can move through the app easily.
6. As a player, I want to be able to see a summary of the game, so that I can remember where I made mistakes to improve in the future.

---

## Use Cases

### Use Case 1: Add and store questions

**Primary actor:**
- Game host

**Preconditions:**
- The game is running and the user has navigated to the "Add Question" screen.

**Trigger:**
- The user selects the "Add Question" option from the menu and submits a new question with its answers.

**Main success scenario:**
1. The system displays the question creation frame.
2. The user enters the question and answers.
3. The system validates the input.
4. The system creates the Question entity.
5. The system saves the entity into the database.

**Extensions:**
- **3a: empty question or missing answers**
  - The system displays an error message.
- **3b: Duplicate Question**
  - The system warns the user about the duplicate.

### Use Case 2: Display a new question

**Primary actor:**
- Game show host

**Preconditions:**
- The game is currently running
- There is no active question, i.e. the game is just starting or the previous question has been completed

**Trigger:**
- The host asks the system to randomly select a new question to display on the board

**Main success scenario:**
1. The host asks for a new question to be displayed.
2. The system checks that there is an unused question that is available.
3. The system randomly selects a question from the set of available questions.
4. The system changes the active display to accommodate the new question and displays the question on the game board.
5. The system starts a new round of play with the selected question.

**Extensions:**
- **2a. There are no unused questions available to be played**
  1. The system explains that a new question cannot be loaded.
  2. The system does not load a new question, and the use case ends.

### Use Case 3: Guess Input

**Preconditions:**
- The game is currently running
- There is an active question, i.e. a current question board is loaded.

**Trigger:**
- The host inputs to the system to check if the contestants answer is valid.

**Main success scenario:**
1. The host inputs the answer to the system.
2. The system checks that the answer is in the list of correct answers.
3. The system displays where that answer was along with the points for the answer.
4. The system changes the active display to accommodate the correct and displays the answer on the game board.
5. The system updates the teams score with their answers score.
6. The system starts a new round of play with the selected question.

**Extensions:**
- **2a. The answer is not in the list of correct answers**
  1. The system does not reward any points.
  2. If the contestants now have 3 wrong answers they cannot input another answer, and they are forced to lead a new question
  3. If the input is empty, it will tell you to input an answer and won't log the input.

### Use Case 4: Save and Display Team Scores

**Primary actor:**
- Player

**Preconditions:**
- The game is currently running
- A team already exists

**Trigger:**
- The player is added in the game session

**Main success scenario:**
1. The system retrieves teams current scores.
2. The system displays teams current scores on the game board.
3. After each guess is made the system retrieves the teams updated scores and updates the display.
4. When the game ends the system saves both teams final scores.
5. The system displays the final scores.

**Extensions:**
- **2a. The team guesses an incorrect answer**
  1. The system does not update score
  2. The teams score remains unchanged

### Use Case 5: Start a New Game

**Primary actor:**
- Game show host

**Preconditions:**
- Application is open and the main menu is display
- No active game is being played

**Trigger:**
- The host asks the system to start a new game

**Main success scenario:**
1. The host asks to start a new game.
2. The system checks that there are questions available to play.
3. The system asks the host for the names of the two teams.
4. The host enters a name for each team.
5. The system checks that both team names are valid.
6. The system creates the new game with both teams starting at zero points.
7. The system changes the active display from the main menu to the game board, showing both team names and scores.

**Extensions:**
- **2a. There are no questions available to be played**
  1. The system explains that a game cannot be started until questions have been added.
  2. The system remains on the main menu, and the use case ends.
- **3a. The host decides not to start a game**
  1. The system discards any entered team names.
  2. The system returns to the main menu, and the use case ends with no game started.
- **4a. A team name is empty, or both teams have the same name**
  1. The system explains which team name needs to be changed and keeps the names that were entered.
  2. The use case continues at step 4.

### Use Case 6: Log Input

**Preconditions:**
- The game is currently running
- The inputted answer is of valid format, i.e. not null or empty.

**Trigger:**
- The host inputs to the system to check if the contestants answer is valid.
- The system should automatically log the input.

**Main success scenario:**
1. The host inputs the answer to the system.
2. The system checks that the answer is of valid format. (It could be a correct or a wrong answer just not null or "  ")
3. The system logs this answer into a guess record, with the team, points, if it was correct, etc.
4. This log is put into a round record and then a full game record.
5. The system displays this use case in the summary view.

**Extensions:**
- **2a. The answer is not of valid format**
  1. The system does not log the answer, and number of incorrect answers is not incremented.
  2. Question input use case backs out and requests a valid answer.

---

## Minimal Viable Product (MVP)

| Team Member      | MVP Use Case              |
|------------------|---------------------------|
| Charlie Neale    | Guess Input               |
| Caleb Gawthroupe | Start a New Game          |
| Kevin Liu        | Saving/display team score |
| Jacob Chislett   | Display a new question    |
| Eric Wu          | Add and store questions   |

---

## Entities

### Entity 1: Answer

**Instance Variables:**

| Field | Type | Description |
|-------|------|-------------|
| `-primaryAnswer` | `String` | The main representative answer. |
| `-acceptedVariants` | `List<String>` | A collection of additional acceptable answers / variants on the primary answer. |
| `-score` | `int` | The number of points allocated to a team for getting a given answer correct. |

**Relevant Methods:**
- `+Answer(primaryAnswer: String, acceptedVariants: List<String>, score: int)`
- `+isAccepted(potentialAnswer: String): boolean`
- `+getScore(): int`
- `+getPrimaryAnswer(): String` → return the main representative answer
- `+getAcceptedVariants(): List<String>` → return the additional acceptable variants

### Entity 2: Question

**Instance Variables:**

| Field | Type | Description |
|-------|------|-------------|
| `-questionText` | `String` | The main text of the question |
| `-correctAnswers` | `List<Answer>` | The acceptable answers to the question |

**Relevant Methods:**
- `+Question(questionText: String, correctAnswers: List<Answer>)`
- `+getQuestionText(): String` → Return the main text of the question
- `+verifyAnswer(potentialAnswer: String): int` → Return the number of points associated with a given answer, with 0 if the answer is not correct
- `+getAnswerIndex(answerText: String): int` → return the board position of the matching answer, or -1 if the answer is not correct
- `+getAnswerCount(): int` → return the number of correct answers (hidden slots on the board)
- `+getCorrectAnswers(): List<Answer>` → return the list of correct answers
- `+getAnswerPoints(): ArrayList<Integer>` → return the point value of each answer, in board order

### Entity 3: Team

**Instance Variables:**

| Field | Type | Description |
|-------|------|-------------|
| `-name` | `String` | the team's name |
| `-score` | `int` | the total number of points the team has earned in this current game |

**Relevant Methods:**
- `+Team(name: String)`
- `+getName(): String` → return the team's name
- `+addPoints(pointsToAdd: int): void` → increment the team's score by the provided number of points
- `+getScore(): int` → return the team's current score

### Entity 4: Board

Holds the live state of the game in progress: the current question, both teams, whose turn it is, and the wrong-guess count.

**Instance Variables:**

| Field | Type | Description |
|-------|------|-------------|
| `-currentQuestion` | `Question` | the question currently on the board |
| `-activeTeam` | `int` | which team is currently guessing (1 or 2) |
| `-team1` | `Team` | the first team |
| `-team2` | `Team` | the second team |
| `-wrongCount` | `int` | the number of wrong guesses made on the current question |

**Relevant Methods:**
- `+Board(firstQuestion: Question, team1: Team, team2: Team)` → create a board with team 1 active and no wrong guesses
- `+Board()` → create an empty board, filled in later as the game starts
- `+setCurrentQuestion(newQuestion: Question): void` / `+getCurrentQuestion(): Question`
- `+getTeam(team: int): Team` → return team 1 or team 2 (throws `IllegalArgumentException` for any other number)
- `+getActiveTeam(): Team` → return the team currently guessing
- `+changeActiveTeam(): void` → switch the active team
- `+getWrongCount(): int` / `+setWrongCount(wrongCount: int): void`
- `+setTeam1(team1: Team): void` / `+getTeam1(team1: Team): Team`
- `+setTeam2(team2: Team): void` / `+getTeam2(team2: Team): Team`

### Entity 5: GuessRecord

An immutable record of a single guess made during a round.

**Instance Variables:**

| Field | Type | Description |
|-------|------|-------------|
| `-teamName` | `String` | the team that made the guess |
| `-questionText` | `String` | the question the guess was for |
| `-guess` | `String` | the text that was guessed |
| `-correct` | `boolean` | whether the guess was on the board |
| `-pointsAwarded` | `int` | the points earned for the guess (0 if incorrect) |

**Relevant Methods:**
- `+GuessRecord(teamName: String, questionText: String, guess: String, correct: boolean, pointsAwarded: int)`
- `+getTeamName(): String`, `+getQuestionText(): String`, `+getGuess(): String`, `+isCorrect(): boolean`, `+getPointsAwarded(): int`

### Entity 6: RoundRecord

The history of one round (one question) of play.

**Instance Variables:**

| Field | Type | Description |
|-------|------|-------------|
| `-roundNumber` | `int` | the round's position in the game |
| `-questionText` | `String` | the question played this round |
| `-guesses` | `List<GuessRecord>` | every guess made this round, in order |

**Relevant Methods:**
- `+RoundRecord(roundNumber: int, questionText: String, guesses: List<GuessRecord>)`
- `+addGuess(guess: GuessRecord): void` → append a guess to this round
- `+getRoundNumber(): int`, `+getQuestionText(): String`, `+getGuesses(): List<GuessRecord>`

### Entity 7: GameRecord

The full history of a completed game, used for saving and displaying team history.

**Instance Variables:**

| Field | Type | Description |
|-------|------|-------------|
| `-team1` | `Team` | the first team |
| `-team2` | `Team` | the second team |
| `-rounds` | `List<RoundRecord>` | every round played in the game |
| `-playedAt` | `LocalDateTime` | when the game was played (set on creation) |

**Relevant Methods:**
- `+GameRecord(team1: Team, team2: Team, rounds: List<RoundRecord>)`
- `+getTeam1(): Team`, `+getTeam2(): Team`, `+getRounds(): List<RoundRecord>`, `+getPlayedAt(): LocalDateTime`
- `+getTeamScore(team: Team): int` → return the given team's score
- `+getTotalPoints(): int` → return both teams' combined score
- `+getWinner(): String` → return the winning team's name, or `null` on a tie

### Supporting Classes

| Class | Purpose | Methods |
|-------|---------|---------|
| `AnswerFactory` | Creates `Answer` entities | `+create(primaryAnswer: String, acceptedVariants: List<String>, score: int): Answer` |
| `QuestionBuilder` | Builds a `Question` step by step (used when loading questions from the database) | `+setQuestionText(questionText: String): QuestionBuilder`, `+addAnswer(primaryAnswer: String, acceptedVariants: List<String>, score: int): QuestionBuilder`, `+toQuestion(): Question` |

---

## API Usage

| | |
|---|---|
| **API Name** | MongoDB (via the [MongoDB Java Sync Driver](https://www.mongodb.com/docs/drivers/java/sync/current/) `5.6.1`) |
| **Documentation** | [Link](https://www.mongodb.com/docs/languages/java/) |
| **How it is used in the program** | Stores and fetches team, question and answer data in remote database. |

### Connection

`DatabaseDataAccessObject` connects on startup using the connection string in the `DATABASE_URI` environment variable and works against the `FamilyFeud` database:

```java
String uri = System.getenv("DATABASE_URI");
MongoClient mongoClient = MongoClients.create(uri);
MongoDatabase database = mongoClient.getDatabase("FamilyFeud");
```

### Collections

**`questions`**: one document per question. Each answer is stored as a set of indexed fields:

```json
{
  "question text": "Name something that can be inflated or deflated",
  "used": false,
  "answer count": 2,
  "primary answer (0)": "Balloon",
  "score (0)": 44,
  "accepted variants (0)": ["Balloons"],
  "primary answer (1)": "Tire",
  "score (1)": 25,
  "accepted variants (1)": ["Tyre", "Tires"]
}
```

**`teams`**: one document per team, keyed by name:

```json
{ "name": "Team 1", "score": 0 }
```

### Operations by use case

| Use case | Data access method(s) | MongoDB operation |
|----------|-----------------------|-------------------|
| Add Question | `questionExists`, `saveQuestion` | `find` on `"question text"`, `insertOne` |
| Load Question | `existsUnusedQuestion`, `getNextQuestion` | `find` on `"used": false`, `updateOne` to mark the question as used |
| Start Game | `teamExists`, `getTeam`, `setTeams` | `find` on `"name"`, `insertOne` for new teams |
| Guess Input / Log Input | `getCurrentBoard`, `getCurrentRoundRecord`, `setCurrentRoundRecord` | None yet. The board and round records are held in memory for now. |

An `InMemoryDataAccessObject` implements the same data access interfaces without a database and is used for testing.

---

## Design Diagrams

### UML Class Diagram

### Sequence Diagrams

---

## How to Run

### Prerequisites

- **JDK 11+**
- **Maven 3.x**, or IntelliJ IDEA (which bundles Maven)
- A **MongoDB** database you can connect to, such as a free MongoDB Atlas cluster or a local `mongod`

### 1. Clone the repository

```bash
git clone https://github.com/Charlie-Neale/CSC207-Team-Project.git
cd CSC207-Team-Project
```

### 2. Set the database connection string

The app reads its MongoDB connection string from the `DATABASE_URI` environment variable.

**macOS / Linux**
```bash
export DATABASE_URI="mongodb+srv://<user>:<password>@<cluster-host>/?retryWrites=true&w=majority"
```

**Windows (PowerShell)**
```powershell
$env:DATABASE_URI = "mongodb+srv://<user>:<password>@<cluster-host>/?retryWrites=true&w=majority"
```

**IntelliJ:** *Run → Edit Configurations… → `Main` → Environment variables*, then add `DATABASE_URI=<your connection string>`.

> [!WARNING]
> Never commit your connection string. It contains your database credentials.

### 3. Run the app

**From IntelliJ:** open the project, let Maven import the dependencies, then run `src/main/java/app/Main.java`.

**From the command line:**
```bash
mvn compile exec:java -Dexec.mainClass=app.Main
```

### 4. Run the tests

```bash
mvn test
```

---

## Notes

### Architecture

The project follows **Clean Architecture**. Source lives under `src/main/java`:

| Package | Responsibility |
|---------|----------------|
| `entity` | Core business objects: `Answer`, `Question`, `Team`, `Board`, plus `RoundRecord`, `GuessRecord` and `GameRecord` for game history |
| `use_case` | One package per use case, each with input/output boundaries, input/output data, an interactor, and a data access interface |
| `interface_adapter` | Controllers, presenters, view models and state for each screen |
| `view` | Swing views (`MainMenuView`, `CreateTeamView`, `GameRunningView`, `AddQuestionView`, `GameSummaryView`) switched through a `CardLayout` by `ViewManager` |
| `data_access` | `DatabaseDataAccessObject` (MongoDB) and `InMemoryDataAccessObject` (testing) |
| `app` | `Main` and `AppBuilder`, which wire every view and use case together |

### Implemented use cases

`add_question`, `load_question`, `question_input`, `log_input`, `start_game`, `main_menu_switch`, and `track_score`.

### Known limitations / TODO

- If `DATABASE_URI` is missing or the connection fails, the error is swallowed in the `DatabaseDataAccessObject` constructor. The app still opens but fails on the first database call.
- The current board and round records are held in memory, not yet persisted to MongoDB. The plan is to push the full game record at the end of each game.
- `getNextQuestion` currently returns the first unused question rather than a random one (see Use Case 2).
- Questions are marked as `used` permanently in the database. There is not yet a way to reset them.
- The `track_score` use case is not yet wired into `AppBuilder`.
- The "check history" option from User Story 5 is not yet on the main menu.
