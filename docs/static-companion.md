# Static Companion — implementation and presentation notes

The artwork, stages, thresholds and dialogue are temporary values for team review. The character is always named Luna. The optional user name is a local single-user preference and is restored from the save. The standalone demo remains available. The shared window now sends successfully saved focus-session IDs to the same companion controller and has separate weather controls.

## Classes

- `entity.Companion` holds an optional user name, progress and processed session IDs. It validates user names and makes updated snapshots.
- `use_case.companion.CompanionStorage` defines loading and saving. `CompletedSessionInput` defines the completion notification.
- `CompanionService` implements user-name updates, interaction, unlocks and idempotent rewards. Its injected selector makes dialogue selection testable.
- `data_access.CompanionFileStore` stores one complete snapshot using a temporary file and atomic replacement. Corrupt saves cause an error instead of being overwritten.
- `CompanionController` runs operations on a single worker. `CompanionPresenter` sends snapshots to the EDT. `CompanionViewModel` contains display data.
- `CompanionPanel` displays the static character, scene, progress and controls. Its `setSceneBackground(Image)` method accepts an image on the EDT, scales it to the scene bounds, and restores the drawn default room when passed null. `CompanionDemo` loads the store off the EDT and assembles the standalone window.

## Request flows

A user-name change goes from panel to controller, service and entity. The service saves the new snapshot before replacing its active state. The presenter then sends the result to the view on the EDT.

A completion notification goes to `CompanionController.completedSession(String sessionId)`, then to `CompanionService.completedSession`. A new ID and its point are stored in the same snapshot before the active state changes. The controller presents encouragement after a successful save. A repeated ID gives no point. This interface trusts the caller to report a genuinely completed session.

```text
Swing panel -> controller -> service -> Companion entity
                  |             |
              presenter    storage interface <- file store
                  |
              view model -> Swing panel
```

SRP is visible in the separation of file storage and business rules. DIP is visible in `CompanionService`, which depends on `CompanionStorage`, while `CompanionFileStore` implements that interface.

## Tests

- Set the user name to Alice and reject empty or whitespace names, preserving Alice. This prevents invalid changes damaging the previous state.
- Select the last available line at progress 0, 3 and 6. This checks the unlock thresholds and that interaction does not increase progress.
- Notify the same ID twice, reload, and notify it again. Progress remains one and user name and ID survive restart, preventing duplicate rewards.
- Load without a file to check that the user name is unset. A restart restores a saved user name, while a version 1 save keeps progress and IDs without interpreting the former companion name as a user name. Personalized and generic lines are tested.
- Load a corrupt file and check that it is unchanged. This prevents silent overwrite.
- Simulate a failed save for a user-name change and reward. The previous in-memory snapshot remains active.
- Queue repeated and distinct IDs with a user-name change, then close the controller. The saved state retains both distinct IDs and the user name, and duplicate feedback appears on the EDT. A separate queued failure test checks that the displayed progress and state remain unchanged.
- Present a companion with a saved user name with progress one. The view model carries the user name, stage, progress and message on the EDT.

## Save migration

Version 1 stored a companion name in the name field. Loading it preserves progress and processed session IDs while leaving the user name unset. The next successful save writes version 2 with an optional userName field. Loading alone does not overwrite the old file.

## Running

Use Java 11 and Maven. Run `mvn test`. If Maven's local cache is not writable, add `-Dmaven.repo.local=/tmp/csc207-maven-repository`. Run the demo after `mvn compile` with `java -cp target/classes app.CompanionDemo`. The demo saves under `~/.lofi-companion/companion.properties`. Preserve an existing save when testing.

Run `mvn checkstyle:check` to check the 10 companion production classes and two companion test classes with `config/companion-checkstyle.xml`. The rules check tabs, final newlines, imports, empty statements, statement layout, braces and other basic correctness conventions. On the latest Java 11 run, Checkstyle inspected 12 files and reported 0 violations. Other team modules are outside this check's scope.

The latest clean Java 11 run executed 21 JUnit tests, including 12 companion tests, with 0 failures, errors or skipped tests. The command used was `mvn -Djava.awt.headless=true clean test checkstyle:check`.

The controller queues user-name changes, interaction and completion operations on one worker. Accepted actions run sequentially, and a successful save precedes the next action. Closing the window calls `shutdown()`, which permits already queued operations to finish without blocking the EDT. Shutdown does not guarantee completion after a process crash or forced termination, and a failure after the window closes cannot be seen in the disposed window. The UI does not wait for saves before closing. The store requires atomic replacement; if it is unsupported, saving fails without deliberately replacing the original file.

GUI acceptance is pending. The scene uses a locally drawn default room and the existing placeholder character image. The progress bar fills at six points, the final temporary stage threshold, while the text shows the actual total. A launch attempt from the automated execution environment exited with code 134 before a window appeared. On a normal desktop, run the demo, set your name, attempt an all-blank user name, interact, close and reopen, then check name restoration, picture, layout and process exit. Use a disposable home directory for a test save if needed.

## Focus integration agreement

A should call `CompanionController.completedSession(session.getId())` once the timer has actually completed and created the corresponding `FocusSession`. Duplicate notifications are safe, including after restart. Do not call this method when reading history, observing a completed state, pausing, resetting or cancelling. The ID alone does not prove completion. The callback is asynchronous and errors are displayed by the companion presenter. A completion event and its delivery reliability still need agreement with A.

## 60–90 second English presentation

Our Static Companion gives the student a simple character in the study window. The character has the fixed name Luna. The student can save their own name locally and press Interact to see a prewritten line that may use their name. Before a name is set, Luna uses generic lines. The available lines depend on companion progress. We currently use temporary stages at zero, three and six points.

The focus module will notify our controller when a real focus session finishes, passing the session's unique ID. The companion service checks whether it has processed that ID. For a new ID, it creates a new state containing both the additional point and the ID, and saves that state before showing encouragement. If the same notification arrives again, even after a restart, it does not award another point.

The service depends on a storage interface, and the file store implements it. This keeps the business rules independent of the file format. The controller runs storage work off the Swing event thread, and the presenter returns display updates to that thread. We test validation, dialogue unlocks, duplicate notifications, persistence and error handling. The shared timer now sends the ID after saving the completed session; a duplicate loaded after restart does not earn a point.

中文说明：依次介绍用户互动、完成事件和去重、保存顺序、依赖方向、界面线程及测试。阈值和台词属于临时方案，真实计时器接线仍待完成。

## Possible TA questions

1. **Why save the ID?** The persisted ID set allows duplicate notifications to be recognized after restarting.
2. **Can an ID prove completion?** No. The focus module must call the boundary only for a real completion.
3. **What if saving fails?** The service reports an error and retains the previous in-memory snapshot.
4. **What if the save is corrupt?** Loading fails visibly, and the demo does not overwrite the file.
5. **How is randomness tested?** The service receives a selector. Tests select the last available line deterministically.
6. **Why use a storage interface?** The service uses the interface instead of the concrete file store, allowing a failing test substitute and other storage implementations.

## Historical standalone-module PR draft (before focus integration)

Title: Implement static companion module

The standalone companion supports a local user name, local dialogue, staged progress, and idempotent rewards for completed-session notifications. Companion state and processed IDs are saved together with atomic replacement. The Swing demo provides a temporary image and keeps storage operations off the EDT.

Validation: 21 JUnit tests passed, including 12 companion tests. Checkstyle reported zero violations across 12 companion files. GUI acceptance is pending. The scene uses a locally drawn default room and the existing placeholder character image. The progress bar fills at six points, the final temporary stage threshold, while the text shows the actual total. The focus timer completion callback still requires integration.
