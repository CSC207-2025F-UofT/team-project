# Cast compatibility review — 2026-11-30

Only the Cast working branch was edited. Other authors' branches, pull requests,
reviews, and comments were not changed. No open pull request was merged.

After fetching origin, main remained at `cb42370fd4efeb863ef331692bfd716370262999`.
That commit was already an ancestor of cast, so no main merge was needed.

## Reviewed pull requests

| PR | Reviewed head | Integration finding |
| --- | --- | --- |
| [#11: GameRoom and RoomManager](https://github.com/Ilost333times/CSC207-Project/pull/11) | `c5c013626cc7417b860900af7e77271d17a0d068` | Keep per-connection room routing and the `getRouter`, `getGameRoom`, and `sendToPlayer` contracts. Cast now supports targeted delivery through canonical players' server-side sockets. The proposed room constructor differs from Cast's shared-Game constructor and needs a joint resolution when integrating. |
| [#12: Host/Join Game](https://github.com/Ilost333times/CSC207-Project/pull/12) | `8bdb07a69bf6957517c18aa6ec51066047716ffc` | Host/Join define use-case and data-access contracts, but their concrete network implementations are not included. Cast does not replace these use cases. Once the lobby has created the canonical Game and room code, `ServerAppBuilder.addMatch(code, game)` supplies the Cast setup. |
| [#13: Move and Play Card](https://github.com/Ilost333times/CSC207-Project/pull/13) | `294a4ce886be0659e1b003abe167108818e733fd` | Character action methods match Cast's existing implementation. Use the same Game monitor, `getHandCards`, and ordinary-play phase hook. Local Move/Play DTOs still need a network envelope carrying the room revision. |

## Changes in Cast

- The interactor acquires a shared-game critical section through its data-access
  interface. It does not import networking, Swing, or the concrete data access.
- Pending Cast state blocks ordinary Play Card until it is cleared, without
  releasing a separate phase restriction. The additions are confined to Cast's
  pending-state integration and the shared phase API.
- Match snapshot hand reads now use the same method name as PR #13.
- The room's general action registration requires a revision extractor and checks
  membership and connection readiness before calling the supplied action.
- Targeted output uses the canonical Player-to-WebSocket binding.
- A new authoritative revision invalidates the client's previous Cast selection.
  Presenter-local IDs and movement revisions are not reused as network identity.

## Verification

- Cast workspace: **46 tests passed**, including real local WebSocket clients,
  shared-lock concurrency, phase restrictions, action records, stale selection,
  revision/replay checks, and Clean Architecture import checks.
- Disposable compatibility copy: **467 tests passed**. This copy started from
  PR #13's pinned head, retained its 465 tests and actual Move/Play Card code,
  added Cast's core/data-access classes and PendingCast extension to Game, and
  added two cross-use-case tests. It used Cast's Java 21 test configuration.
- The cross-use-case tests confirm equipment identity, Move followed by Cast,
  rejection of movement after casting, ordinary-play rejection while pending,
  resumption after resolution, and action reset on the owner's next turn.

The temporary copy was not committed or merged into any branch. This verifies
core shared-game compatibility; it is not a test of a fully merged UI/lobby or
two physical devices. The tests are headless.

## Remaining joint integration

- Resolve the overlapping GameRoom/RoomManager additions with the networking
  owner, retaining server-side connection routing and shared-game serialization.
- Combine ClientAppBuilder, GameView, and BoardPanel edits deliberately. One board
  click must follow the selected action mode, rather than triggering both Move
  and Cast. The existing Cast code does not overwrite PR #13's interaction modes.
- Supply HostGameDataAccess and JoinGameDataAccess network implementations and
  transfer the resulting room code/canonical Game to the match builders.
- Bind Move/Play Card interactors to the connection's canonical Player, add a
  versioned network envelope, and publish a snapshot after each action.
- Resolve Cast remains responsible for response/effect rules before clearing the
  pending intent. End Turn calls `beginNextTurn()` at the agreed transition.
