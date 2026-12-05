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


Chess Game Analyzer is a Java Swing desktop app for chess players who want to revisit their Chess.com games. The player enters a public Chess.com username; the app downloads that player's games and lists them by month. The player opens a game to see the board from their own side, with both players' names, ratings and profile pictures, and steps through it move by move. At every position, a Stockfish chess engine evaluates the board, and an evaluation bar shows which side is better and by how much.


---


## User Stories


### User Story 1
As a player, I want to load my Chess.com games by entering my username, so that I can see which months I played in.


### User Story 2
As a player, I want to choose a month and see the games I played in it, so that I can find a specific game.


### User Story 3
As a player, I want to open one of my games and see both players' names, ratings and pictures, so that I know which game I am looking at.


### User Story 4
As a player, I want to step forward and backward through a game, so that I can revisit its key moments.


### User Story 5
As a player, I want to see an engine's evaluation of the position I am looking at, so that I can tell which side was better at each point of the game.


---


## Use Cases


The primary actor for every use case is the Player.


### Use Case 1: Load user archives


**User story:** 1


**Preconditions:**
- A Chess.com username has been typed in.


**Trigger:** The player enters a Chess.com username and clicks "Load Archives".


**Main success scenario:**
1. The player enters a username and clicks "Load Archives".
2. The system downloads all of that player's games from Chess.com.
3. The system displays the months that contain games, oldest first.
4. The system selects the first month and shows its games (Use Case 2).


**Alternative flows:**
- Unknown username, or a player with no games: the system shows "User not found" under the username field.
- The same player is already loaded: the games already on screen stay as they are.
- Games the app can't replay (such as Crazyhouse, or games with no moves): they are left out of the lists.


**Success outcome:** The month list shows the months in which that player played.


### Use Case 2: Load monthly games


**User story:** 2


**Preconditions:**
- A player's games are loaded (Use Case 1).


**Trigger:** The player selects a month from the "Select Month" list (the first month is selected automatically after Use Case 1).


**Main success scenario:**
1. The player selects a month.
2. The system finds the loaded games from that month.
3. The system displays them as a numbered list, each showing the searched player's name against their opponent's.


**Alternative flows:**
- No games in that month: the game list does not change.


**Success outcome:** The game list shows the games from the selected month.


### Use Case 3: Load a game


**User story:** 3


**Preconditions:**
- A month's games are displayed (Use Case 2).


**Trigger:** The player selects a game from the "Select Game" list and clicks "Load Game".


**Main success scenario:**
1. The player selects a game and clicks "Load Game".
2. The system opens it at its starting position.
3. The system displays the starting position on the board, seen from the searched player's side (the board is flipped when they played Black).
4. The system loads the players' information (Use Case 4) and evaluates the starting position (Use Case 6).


**Alternative flows:**
- Invalid selection: the system keeps the current game.


**Success outcome:** The board shows the selected game's starting position, from the searched player's side.


### Use Case 4: Load player information


**User story:** 3


**Preconditions:**
- A game has been opened (Use Case 3).


**Trigger:** A game has just been opened.


**Main success scenario:**
1. The system requests both players' profile pictures from Chess.com.
2. The system shows the searched player's card below the board and their opponent's card above it.
3. Each card shows that player's username, rating and profile picture.


**Alternative flows:**
- A player has no profile picture, or it can't be downloaded: that card shows a default picture.
- The request fails: the cards are not changed.


**Success outcome:** Each card shows the correct player's username, rating and picture (or the default picture).


### Use Case 5: Navigate a game


**User story:** 4


**Preconditions:**
- A game is open (Use Case 3).


**Trigger:** The player clicks ">" (next move) or "<" (previous move).


**Main success scenario:**
1. The player clicks ">" or "<".
2. The system moves one half-move forward or back.
3. The system updates the board to that position.
4. The system evaluates the new position (Use Case 6).


**Alternative flows:**
- Already at the first or last position: the board does not change.


**Success outcome:** The board shows the position after the chosen move.


### Use Case 6: Evaluate a position


**User story:** 5


**Preconditions:**
- A position is shown on the board.


**Trigger:** A new position is shown, after a game is opened (Use Case 3) or a move is made (Use Case 5).


**Main success scenario:**
1. The system sends the position to the Stockfish chess engine.
2. The engine returns its evaluation of the position.
3. The system updates the evaluation bar beside the board to show which side is better and by how much.


**Alternative flows:**
- The engine can't be reached or returns no evaluation: the evaluation bar is not updated.


**Success outcome:** The evaluation bar reflects the engine's evaluation of the position on the board.


---


## Minimal Viable Product (MVP)


All six use cases are part of the MVP. Each team member leads at least one: they write most of its interactor and interfaces, its controller or presenter, and the parts of the interface that trigger it and show its result, and they coordinate with the owners of the shared classes it uses.


| Team Member | Leads | Shared responsibility |
|-------------|-------|-----------------------|
| Caleb Chang | Use Case 1: Load user archives | Data persistence |
| Levi He | Use Case 2: Load monthly games | |
| Enoch Wang | Use Case 3: Load a game; Use Case 4: Load player information | Overall GUI layout (View) |
| Samuele Bonardi | Use Case 5: Navigate a game | Main (wiring the app together) |
| Ryan Chan | Use Case 6: Evaluate a position | ChessAPI, StockfishAPI, entities |


---


## Entities


### ChessGame


### ComputerEval


---


## API Usage


**API Name:** Chess.com Published-Data API


**Documentation:** [Link](https://www.chess.com/news/view/published-data-api)


**How it is used in the program:**


**Successfully called:**


**API Name:** Stockfish Online API


**Documentation:** [Link](https://stockfish.online/)


**How it is used in the program:**


**Successfully called:**


---


## Design Diagrams


### UML Class Diagram


To be added.


### Sequence Diagrams


To be added.


---


## How to Run


To be added.





