# Package 2: world state, movement, inventory, and output

## Ownership and integration

Package 2 maintains the core construction and queries of `entity.Game` and
`entity.Room`, `Inventory`, `Collectable`, the common domain result types, and
the immutable response types in `use_case`. It supplies `GameContext`,
`MoveInputBoundary`, `MoveInteractor`, `GameOutputAssembler`, and
`GameOutputBoundary`.

`AppBuilder` injects a `MoveInteractor` with the same context, assembler, and
output boundary as the other commands. The controller calls `execute()` with
no destination ID. The application's serial command dispatcher remains the
owner of command scheduling. The presenter implements the output boundary and
is responsible for EDT view-model updates.

The interaction methods of `Game` and `Room` remain owned by Package 3.
Item-lock and Trivia commands remain owned by Package 4. Aggregate snapshots
and saved-state restoration remain owned by Package 5. This package does not
implement those other packages' unfinished features.

## Movement contract

- A game is `ACTIVE` until a successful departure from its final room sets
  `ESCAPED`. Escaped games reject further gameplay mutations.
- `canMove()` requires active status and both the current room's item door and
  independent exit question to be unlocked. Either gate can be completed first.
- `Room.nextRoomId()` is an `Optional<String>`; empty means final room. There
  is no independently stored final-room flag or caller-selected destination.
- A normal move validates the destination and all entry-visible transfers
  before mutation. It transfers the items and then publishes the new current
  room. A failed preflight leaves the room, inventory, and status unchanged.
- New-game construction enters only the starting room, before publication.
  Saved-state restoration must use its separate Package 5 path and must not
  run entry acquisition or replay obtained-item messages.

## Item ownership and query contract

Each configured item has a unique ID and exactly one physical location: one
room or the inventory. Acquisition removes and transfers the same instance;
it never constructs a copy. All requested IDs are preflighted before any
transfer. Already-held IDs are skipped. Only newly acquired names are appended
to that command's `DomainResult.resultText()`.

The private acquisition helpers are used by Package 3's atomic interaction
command. Object effects cannot transfer items themselves. Items in future
rooms stay there until entry; hidden items stay in their rooms until revealed
by a valid action. Using a held item never consumes it.

Read-only enumeration is available through `Game.rooms()`, `currentRoomId()`,
`inventoryItems()`, `itemDetails(ids)`, and the room item queries
`findCollectable(id)`, `visibleCollectables()`, and `allCollectables()`.
Returned collections are detached and unmodifiable. They contain domain
entities for collaborating domain/application code; they are not serialized
UI output. Queries never enter rooms, reveal items, or mutate locks or objects.
Item removal and inventory addition remain package-private domain operations.

## Output contract

Every command outcome, including errors and unchanged attempts, produces a
fresh `GameOutputData` through `GameOutputAssembler` and calls
`GameOutputBoundary.present(data)` exactly once. Interactors resolve the shared
context on each command, so start/load can replace a session safely.

`fromGame(game, message, activeLockId)` copies current descriptions, inventory,
available actions, required item labels, held required IDs, lock progress,
active question content, movement flags, and the current command's message.
It reads domain queries rather than snapshots containing expected answers.
`TriviaData` contains only the lock ID, prompt, and choices.

Response DTOs copy caller-owned collections and expose no mutation methods.
Older output does not change when the world changes. `fromStories()` and
`fromNoGame()` have no room or active question and set both `canMove` and
`finalRoom` to false. Ordinary refreshes, blocked moves, and escaped retries
do not replay prior obtained-item notices.

## Validation

Run `mvn test` with Java 11. Package 2 tests cover:

- Starting/new-room acquisition timing, instance identity, and unique ownership.
- Both incomplete gate cases, either completion order, and final escape.
- Rejected world construction before starting-room acquisition.
- Failed destination preflight without partial state changes. That defensive
  test deliberately corrupts a room's private index; public construction
  rejects such an invalid index.
- Exact inventory ID checks, duplicate rejection, and read-only queries.
- Missing/replaced sessions and fresh output for every movement outcome.
- Required-item labels and held IDs, detached immutable DTO collections,
  public question content, and menu movement flags.
- The authored three-room story through real start/interaction/move interactors,
  plus real Swing controls through controller, movement, output, and render.
