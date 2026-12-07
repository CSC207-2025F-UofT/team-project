# Chess.com Game Analyzer

## Team Information

### Team Members
- Enoch Wang
- Caleb Chang
- Ryan Chan
- Levi He
- Samuele Bonardi

---

## Project Description

### Domain

Games / chess analysis.

Chess Game Analyzer is a desktop app for chess players who want to look back at the games they played on Chess.com. The player types in their Chess.com username, and the app shows all of their games, organised by month. The player picks a game to replay it on a board, seen from their own side, with both players' names, ratings and profile pictures. As they step through the game move by move, a bar beside the board shows which side was winning at that moment and by how much, according to a strong chess computer. The app remembers the player's games, so the next time it is opened, the same player's games are already there.

### How a player uses it

Type your Chess.com username and load it. Pick a month, then pick one of the games you played that month. The board shows the game from your side, with you at the bottom and your opponent at the top. Click forward and back through the moves while the bar beside the board shows who was winning. Close the app, and when you open it again your games are waiting for you, even without an internet connection.

---

## User Stories

### User Story 1
As a player, I want to load my Chess.com games by entering my username, so that I can find all of my games I want to look back on.

### User Story 2
As a player, I want my games organised by month, so that I can quickly find a game I played at a particular time.

### User Story 3
As a player, I want to open a game and see who played it, with their ratings and pictures, so that I know which game I am looking at.

### User Story 4
As a player, I want to step forward and backward through a game, so that I can revisit its key moments.

### User Story 5
As a player, I want to see which side was winning at each point of the game, so that I can find where the game turned and learn from my mistakes.

### User Story 6
As a player, I want the app to remember my games, so that I can come back later without having to load everything again.

---

## Use Cases

Each use case follows the lightweight format from the course notes.

### Use Case 1: Load a player's games

**User story:** 1, 6

**Primary actor:** Player

**Preconditions:**
- None.

**Trigger:** The player asks to load the games of a Chess.com username, or the last session is reopened (Use Case 7).

**Success outcome:** The player sees every month in which the named player has games, with the first month's games listed, and those games are remembered for next time.

**Main success scenario:**
1. The player enters a Chess.com username and asks to load its games.
2. The system gets all of that player's games: the remembered copy if the player was loaded before, otherwise the games from Chess.com, which it then remembers.
3. The system lists the months in which the player has games, oldest first.
4. The system tells the player whether the games came from the remembered copy ("Loaded from saved games") or were newly fetched ("Downloaded from Chess.com and saved").
5. The system shows the games from the first month (Use Case 2).
6. The system remembers this player as the last one loaded.

**Extensions:**
- **1a.** The use case was started by Use Case 7.
  1. The system fills in the remembered username for the player.
  2. The use case continues at step 2.
- **1b.** The same player is already shown.
  1. Nothing changes, and the use case ends.
- **2a.** The username doesn't exist, or the player has no games.
  1. The system tells the player that the user was not found.
  2. The months, games and last player stay as they were, and the use case ends.
- **2b.** Some of the player's games use rules the app doesn't support (for example, the Crazyhouse variant), or have no moves.
  1. The system leaves those games out and continues with the rest.

### Use Case 2: Show a month's games

**User story:** 2

**Primary actor:** Player

**Preconditions:**
- A player's games are loaded (Use Case 1).

**Trigger:** The player chooses a month. The first month is chosen automatically at the end of Use Case 1.

**Success outcome:** The player sees the games played in the chosen month.

**Main success scenario:**
1. The player chooses a month.
2. The system shows that month's games as a numbered list, each showing the player's name against their opponent's.

**Extensions:**
- **2a.** The month has no games.
  1. The list of games stays as it was, and the use case ends.

### Use Case 3: Open a game

**User story:** 3

**Primary actor:** Player

**Preconditions:**
- A month's games are shown (Use Case 2).

**Trigger:** The player chooses a game and asks to open it.

**Success outcome:** The board shows the start of the chosen game from the player's side, with both players shown and who is winning.

**Main success scenario:**
1. The player chooses a game and asks to open it.
2. The system shows the game's starting position on the board from the player's side: the player's pieces are at the bottom, so the board is turned around when they played Black.
3. The system shows the two players (Use Case 4).
4. The system shows who is winning (Use Case 6).

**Extensions:**
- **1a.** No game is chosen.
  1. The board stays as it was, and the use case ends.

### Use Case 4: Show the players

**User story:** 3

**Primary actor:** Player

**Preconditions:**
- A game has just been opened (Use Case 3).

**Trigger:** A game is opened.

**Success outcome:** Each player's card shows the right username, rating and picture.

**Main success scenario:**
1. The system shows a card for each player, with their username, rating and profile picture.
2. The system places the player's own card below the board and their opponent's card above it.

**Extensions:**
- **1a.** A player has no profile picture, or it can't be shown.
  1. That player's card shows a default picture, and the use case continues.

### Use Case 5: Step through a game

**User story:** 4

**Primary actor:** Player

**Preconditions:**
- A game is open (Use Case 3).

**Trigger:** The player asks to go to the next or previous move.

**Success outcome:** The board shows the position after the chosen move, and who is winning in it.

**Main success scenario:**
1. The player asks to go forward or back by one move (one player's turn).
2. The system shows the new position on the board.
3. The system shows who is winning in the new position (Use Case 6).

**Extensions:**
- **1a.** The game is already at its start (going back) or its end (going forward).
  1. The board stays as it was, and the use case ends.

### Use Case 6: Show who is winning

**User story:** 5

**Primary actor:** Player

**Supporting actor:** A chess computer (an online service that judges chess positions)

**Preconditions:**
- A position is shown on the board.

**Trigger:** A game is opened (Use Case 3), or the player moves through it (Use Case 5).

**Success outcome:** The bar beside the board shows which side is ahead in the position on the board, and by how much.

**Main success scenario:**
1. The system has the chess computer judge the position on the board.
2. The system fills the bar beside the board with white and black: the more of the bar a colour fills, the bigger that side's advantage.

**Extensions:**
- **1a.** The chess computer can't be reached (for example, there is no internet connection).
  1. The bar stays as it was, and the use case ends.
- **2a.** One side can force checkmate.
  1. The system fills the bar completely with that side's colour.

### Use Case 7: Reopen the last player

**User story:** 6

**Primary actor:** Player

**Preconditions:**
- None.

**Trigger:** The player opens the app.

**Success outcome:** The app shows the same player, with their months and games, as when it was last closed.

**Main success scenario:**
1. The system finds which player was shown when the app was last closed.
2. The system loads that player's games without the player entering anything (Use Case 1).

**Extensions:**
- **1a.** No player has been loaded before (for example, the first time the app is opened).
  1. Nothing is loaded, the username is left empty, and the use case ends.

---

## Minimal Viable Product (MVP)

All seven use cases are part of the MVP:

| Team Member | Leads | Also responsible for |
|-------------|-------|----------------------|
| Caleb Chang | Use Case 1: Load a player's games; Use Case 7: Reopen the last player | Data Storage|
| Levi He | Use Case 2: Show a month's games | Remembering games between sessions |
| Enoch Wang | Use Case 3: Open a game; Use Case 4: Show the players | The main window's layout |
| Samuele Bonardi | Use Case 5: Step through a game | Starting the app and connecting its parts |
| Ryan Chan | Use Case 6: Show who is winning | Getting data from Chess.com and the chess computer |

For each use case, its lead writes the code that carries it out and the parts of the window that start it and show its result.

---

## Entities

### ChessGame
- `ArrayList<String> boardStateList`: the game's positions in FEN; index 0 is the starting board, index n is the board after n half-moves
- `String date`: yyyy/MM
- `String whiteUser`, `String blackUser`: the two players' usernames
- `int whiteRating`, `int blackRating`
- Methods: a constructor with all fields, a default constructor for a blank starting board, getters and setters

### ComputerEval
- `double evaluation`: the engine's score for the position, in pawns from White's point of view
- `String nextMove`: the engine's best next move
- `String description`: the engine's expected continuation from the position
- Methods: a constructor with all fields, getters and setters

---

## API Usage

**API Name:** Chess.com Published-Data API

**Documentation:** [Link](https://www.chess.com/news/view/published-data-api)

**How it is used in the program:**
- `/pub/player/{username}/games/archives`, then each monthly archive it lists: downloads all of a player's games (Use Case 1).
- `/pub/player/{username}`: gets each player's profile picture (Use Case 4).
- Chess.com is where the player's games and profiles live, so it is the natural source for both.

**Successfully called:** Yes.

**API Name:** Stockfish Online API

**Documentation:** [Link](https://stockfish.online/)

**How it is used in the program:**
- Sends a position (in FEN) with a search depth of 12, and receives the evaluation, the best move and the expected continuation (Use Case 6).
- Stockfish is one of the strongest free chess engines, and this API lets the app use it without installing anything.

**Successfully called:** Yes.

---

## Design Diagrams

### UML Class Diagram

To be added.

### Sequence Diagrams

To be added.

---

## How to Run

1. Install JDK 11 or newer (the project targets Java 11).
2. Clone the repository and open the folder in IntelliJ IDEA. It loads as a Maven project.
3. Run `Main` (`src/main/java/Main.java`).
4. Enter a public Chess.com username and click "Load Archives". The first load downloads every month of games, so it can take a few seconds for players with many games.

The app needs an internet connection to download games, profile pictures and evaluations. Saved games are stored in a `data/` folder in the project directory.