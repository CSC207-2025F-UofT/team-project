# Revised technical sequence diagrams

These diagrams revise only the technical flows in `UseCase1`, `UseCase2A`, `UseCase2B`, `UseCase2C`, and `UseCase3`. Their specifications are the current root `README.md`, the actual Java Entity implementation, the trusted `UpdatedUseCaseDiagrams00` files, and the architecture instructions in this chat. Business diagrams, class diagrams, Java implementations, and all pre-existing files are unchanged.

## Reading order and coverage

| New diagram | Original technical diagram | Coverage |
| --- | --- | --- |
| [UseCase1A-Sequence.puml](UseCase1A-Sequence.puml) | `UseCase1/UseCase1AInputOutputData.puml` | Create tasks, defaults, optional initial progress, validation, owner-specific IDs, transactional persistence, counter rollback, cancellation. |
| [UseCase1B-Sequence.puml](UseCase1B-Sequence.puml) | `UseCase1/UseCase1BInputOutputData.puml` | Login, credential failures, complete account/task/counter restoration, shared session update, Base navigation, cancellation. |
| [UseCase2A-Sequence.puml](UseCase2A-Sequence.puml) | `UseCase2A/EditTaskUseCaseSequenceDiagram.puml` | Retrieve the current account's management list, select/edit all six fields, mark completed, save a replacement, handle failures, return to Base. |
| [UseCase2B-Sequence.puml](UseCase2B-Sequence.puml) | `UseCase2B/DeleteTaskUseCaseSequenceDiagram.puml` | Delete from the same management list after one confirmation; retain IDs/counters and preserve state on failure. |
| [UseCase2C-Sequence.puml](UseCase2C-Sequence.puml) | `UseCase2C/SignUpUseCaseSequenceDiagram.puml` | Register with country and unique username; persist the account and counters together; roll back failures; continue to Login. |
| [UseCase3-Sequence.puml](UseCase3-Sequence.puml) | `UseCase3/MonitoringUseCaseSequenceDiagram.puml` | Open/reopen and change modes; current-user filtering, all overdue tasks plus up to three upcoming tasks, independent algorithms, workload labels, holidays, automatic AI comments, and empty results. |
| [ViewStatePublication-Sequence.puml](ViewStatePublication-Sequence.puml) | Shared detail | Presenter maps output into a new State; ViewModel notifies interface listeners; View pulls state; optional successful navigation. |
| [StorageFailure-Sequence.puml](StorageFailure-Sequence.puml) | Shared detail | Exact READ/WRITE warning text with no state replacement, navigation, or partial publication. |

The two shared diagrams describe roles of the caller's existing objects, rather than adding generic Presenter, ViewModel, or error-handling classes to the application. A `ref` expands the indicated part of an interaction; it is not an extra runtime invocation.

The actor-to-System diagrams `UseCase1/UseCase1A.puml` and `UseCase1/UseCase1B.puml` are business-level diagrams and are outside this revision.

Story 5 requirements are grouped with their natural operations: validation and initial completion with creation; progress changes with editing; account isolation and identifier restoration with login/sign-up; monitoring modes, empty results, workload, caching, and AI with monitoring; storage failures with every applicable operation. Deletion uses the list loaded in Use Case 2A instead of introducing a second list-loading pipeline or View-to-View callbacks.

## Trusted monitoring dependencies

The new monitoring sequence retains the data-preparation flow from [the trusted Use Case 3 diagram](../UpdatedUseCaseDiagrams00/UseCase3-Sequence.puml) and adds its actor/controller entry paths. It refers explicitly to the unchanged:

- [Holiday lookup](../UpdatedUseCaseDiagrams00/HolidayLookup-Sequence.puml): persistent country/year completeness markers, successful empty years, missing-year API requests, SQL transactions, and unavailable-data status.
- [Monitoring output](../UpdatedUseCaseDiagrams00/MonitoringOutput-Sequence.puml): five-place finite workload display, `OVERDUE`/`URGENT`, observer publication, navigation only after successful preparation, and the required API/storage warnings.
- [Return to Base](../UpdatedUseCaseDiagrams00/UseCase4A2-Sequence.puml) and [logout](../UpdatedUseCaseDiagrams00/UseCase4C-Sequence.puml): their existing responsibilities remain in those diagrams.

All three selection and ordering strategies are fully represented. AI receives every displayed overdue task followed by the selected upcoming tasks, including an empty list. Holiday API failure still permits task display and AI; local holiday-cache failures follow the stricter storage-preservation rules.

## Contract and assembly details

- A lifeline labelled `port : Interface (Implementation)` is one runtime object used through an interface. Output boundaries do not forward calls to separate Presenter objects. InputData and intermediate results are local to each execution; Interactors retain injected dependencies only.
- Use Case interfaces own input/output, persistence, session, and separate API ports. SQL/API adapters belong in Frameworks and Drivers. The shared session implementation belongs in Interface Adapters. Main/AppBuilder assembles these dependencies once with constructor injection, without participating in runtime events.
- Authenticated Interactors read the current user ID from the shared session on every execution. Views supply task IDs, not authoritative owner IDs. The login Interactor updates the session only after credentials and complete restoration succeed; sign-up does not log in automatically.
- The SQL account/task adapters share committed account state. A successful `loadUser` supplies a fully restored account and its current factory, not a new factory reset to 1 for each request. Restore using saved counters and Entity restoration methods; no partially reconstructed account is published after a failed read. Task writes are scoped by the pair of owner ID and task ID.
- The shared `StudentUserFactory` is initialized with the persisted global next-user counter during assembly. Counter retrieval must succeed before registration is available; a retrieval failure uses the same READ-warning path without replacing existing views. Do not silently use 1 when an existing database cannot be read. A genuinely new empty database initializes counters to 1.
- Non-Entity method and DTO names are proposed application contracts; existing non-Entity implementations were not assumed correct. SQL persistence and in-memory publication are separate steps where needed. `publishCommittedUser` denotes a local account-store update after commit, with no additional storage operation.
- Views synchronize draft text through Swing `DocumentListener`s and other input through selection listeners. Output rendering suppresses those listeners to prevent recursive execution. IO runs outside the Event Dispatch Thread; complete State publication and UI rendering are dispatched onto it. As in the trusted diagrams, application actions and factory operations are serialized.
- Opening an input-only form, confirming/discarding a local draft, and returning to a previous screen are UI operations. Their navigation goes through the injected `ViewModelManager`: set the active-view name, notify listener interfaces, let `ViewManager` retrieve the name, and show the registered card. Local draft resets also clear the form. They do not require storing a draft in an Interactor or adding a cancellation use case. Logout retains its trusted business/session flow.

## Transactions and Entity assessment

Creation and sign-up open the actual Entity counter Mementos using try-with-resources. They persist the candidate and the Memento's **proposed** counter in one SQL transaction, then commit the Memento and publish the candidate only after SQL commit. Ordinary factory getters expose the previous committed counter while the scope is open. Every rejected/failed path closes the uncommitted scope before presenting a result. The diagrams abbreviate SQL statement sequences; COMMIT is attempted only if BEGIN and the preceding statements succeeded, and ROLLBACK applies only to a begun transaction.

Editing uses `StudentTask.withUpdatedFields(...)`, leaving the live task unchanged during validation and saving. After commit it removes the exact original instance and adds the validated replacement under the same owner/task IDs, without observer callbacks between those two serialized calls. The replacement's ID is below the existing next-task counter, so `addTask` does not advance that counter. Deletion removes membership only after SQL commit and never decreases the counter. Neither operation allocates IDs or needs a counter Memento. These operations publish DTOs directly after success, avoiding an additional fallible read after a committed write.

No Entity code change is required for these flows. An optional `TaskUser.replaceTask(...)` operation would encapsulate the existing remove/add pair and preserve list position, but no requirement currently specifies management-list position. The diagrams use only the existing methods. `StudentTaskFactory` has stale comments claiming empty titles are allowed; the actual `StudentTask` validation rejects them, in agreement with the README, and that behavior governs these diagrams.

The known workload comparator reference-date issue remains: it captures `LocalDate.now()` separately from monitoring classification. Eliminating it would require date injection through the comparator and sorting factory. The README explicitly defers that fix, so the diagrams retain the actual `createStrategy(strategy)` API and document the limitation. Holiday retrieval-completeness markers remain outside the `Holidays` Entity, as in the trusted lookup diagram.

## Validation

All eight new PlantUML diagrams pass PlantUML 1.2024.8 checking, render to SVG and PNG, and have been visually reviewed. All diagram references and Markdown links resolve. SHA-256 comparison confirms that all 171 pre-existing workspace files retain their original contents. Rendered output is kept in a temporary folder rather than beside the project sources. No Java code or application behavior was changed, so application tests are outside this diagram-only revision.
