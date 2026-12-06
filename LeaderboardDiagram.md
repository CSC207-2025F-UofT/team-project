# Leaderboard Diagrams

## Sequence: Load leaderboard

```plantuml
@startuml
actor User
participant LeaderboardView as View
participant LeaderboardController as Controller
participant LeaderboardInteractor as Interactor
participant MongoLeaderboardDataAccessObject as DAO

User -> View: Choose puzzle/date and click Search
View -> Controller: execute(puzzle, date, username, page)
Controller -> Interactor: execute(inputData)
Interactor -> DAO: getSolvesForLeaderboard(puzzle, date)
DAO --> Interactor: Matching solves (possibly empty)
Interactor -> Interactor: Sort, rank, and select page
@enduml
```

## Sequence: Display results

```plantuml
@startuml
participant LeaderboardInteractor as Interactor
participant LeaderboardPresenter as Presenter
participant LeaderboardState as State
participant LeaderboardView as View
actor User

Interactor -> Presenter: present(outputData)
Presenter -> State: Store solves, rank, hasMore
View -> State: Read results
alt No matching solves
    View --> User: Show empty message
else Solves found
    View --> User: Show ranked solves
end
@enduml
```

## Class diagram

```plantuml
@startuml
!pragma layout smetana
top to bottom direction

class LeaderboardView
class LeaderboardController
interface LeaderboardInputBoundary
class LeaderboardInputData
class LeaderboardInteractor
interface LeaderboardDataAccessInterface
class MongoLeaderboardDataAccessObject
class MongoConnection
interface LeaderboardOutputBoundary
class LeaderboardOutputData
class LeaderboardPresenter
class LeaderboardState
class Solve
class Scramble
enum PuzzleType

LeaderboardView --> LeaderboardController
LeaderboardView --> LeaderboardState
LeaderboardController --> LeaderboardInputBoundary
LeaderboardController ..> LeaderboardInputData : creates
LeaderboardInteractor ..|> LeaderboardInputBoundary
LeaderboardInteractor --> LeaderboardDataAccessInterface
MongoLeaderboardDataAccessObject ..|> LeaderboardDataAccessInterface
MongoLeaderboardDataAccessObject --> MongoConnection
LeaderboardInteractor --> LeaderboardOutputBoundary
LeaderboardPresenter ..|> LeaderboardOutputBoundary
LeaderboardPresenter --> LeaderboardState
LeaderboardOutputData --> Solve : contains
Solve --> Scramble
Scramble --> PuzzleType

@enduml
```