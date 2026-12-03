# Technical sequence diagrams

The specifications for this revision are the current root `README.md`, executable Java code in `src/main/java/entity`, and the architecture conventions supplied in this chat. Other diagram folders and non-Entity implementations are not authoritative. Non-Entity class, method, and DTO names below describe proposed contracts, not claims about existing Java implementations.

Only this directory is changed. All diagram references resolve within this directory; no external diagram is required to interpret a flow.

## Reading order and coverage

| Diagram | Responsibility and README coverage |
| --- | --- |
| [Navigation-Sequence.puml](Navigation-Sequence.puml) | Welcome to Login/Sign Up; Base to Create Task. Together with the operation-specific navigation below, covers 5K. |
| [UseCase1A-Sequence.puml](UseCase1A-Sequence.puml) | Create with defaults or supplied progress, validate all fields, allocate an owner-specific ID, save transactionally, roll back failed allocations, confirm creation, cancel/discard. Stories 1A, 5E, 5F, 5G, 5J. |
| [UseCase1B-Sequence.puml](UseCase1B-Sequence.puml) | Authenticate, restore country/tasks/counters without allocating IDs, update the shared session, publish Base, or cancel. Stories 1B, 5G, 5I, 5K. |
| [UseCase2A-Sequence.puml](UseCase2A-Sequence.puml) | Open the current account's management list, select/edit all fields, mark completed, persist a replacement, cancel/discard. Completed tasks remain manageable. Stories 2A, 5E, 5F, 5G, 5I, 5J, 5K. |
| [UseCase2B-Sequence.puml](UseCase2B-Sequence.puml) | Delete a task selected from that same management list after one confirmation, or cancel without a call. Stories 2B, 5G, 5I, 5J. |
| [UseCase2C-Sequence.puml](UseCase2C-Sequence.puml) | Sign up with a country and unique username; persist account and both counters, roll back failures, continue to Login without authenticating. Stories 2C, 5G, 5I, 5J, 5K. |
| [UseCase4A-Sequence.puml](UseCase4A-Sequence.puml) | Open/reopen Monitoring with due-date defaults and latest data. Stories 4A, 5D, 5K. |
| [UseCase4B-Sequence.puml](UseCase4B-Sequence.puml) | Change presets or choose selection/ordering independently in the same view. Stories 4B, 5A, 5B. |
| [UseCase3-Sequence.puml](UseCase3-Sequence.puml) | One shared monitoring pipeline: completion filtering, overdue grouping, selection, ordering, workloads, holiday lookup, and automatic AI output. Stories 3, 4B, 5A–5D, 5F–5J. |
| [HolidayLookup-Sequence.puml](HolidayLookup-Sequence.puml) | Persistent country/year completeness, empty years, API fallback, transactional caching, and failure propagation. Story 5H and storage rules 5I/5J. |
| [MonitoringOutput-Sequence.puml](MonitoringOutput-Sequence.puml) | Workload text, holiday status/warning, AI text, and OPEN-only navigation, using shared state publication. Stories 3, 4B, 5C/5D/5H. |
| [UseCase4A2-Sequence.puml](UseCase4A2-Sequence.puml) | Return from Monitoring to Base through UI navigation. Story 5K. |
| [UseCase4C-Sequence.puml](UseCase4C-Sequence.puml) | One logout dialog; confirmed logout clears the shared session and account UI states; cancel/close leaves the session and Base unchanged. Story 4C and 5G/5K. |
| [ViewStatePublication-Sequence.puml](ViewStatePublication-Sequence.puml) | Presenter maps output into a new State, updates its injected ViewModel, notifies listener interfaces, and optionally navigates after success. |
| [StorageFailure-Sequence.puml](StorageFailure-Sequence.puml) | Exact READ/WRITE warning text; preserve every view and committed state, without navigation or partial success. Stories 5I/5J. |

`UseCase3-Sequence02.puml` is intentionally empty, not deleted. Its shared preparation flow is consolidated into `UseCase3-Sequence.puml`; the two entry paths remain in 4A and 4B. `NOTES02.md` points to this common index. A `ref` expands part of the enclosing interaction; it is not an additional execution or a second call to the same output method. The generic model/view lifelines in shared diagrams are roles of the caller's existing objects, not extra classes.

## Architecture and execution contracts

- Main delegates construction to AppBuilder at startup. Create the models, navigation, and one shared session; construct each Presenter with its models, then its Interactor with the output/persistence/API/session interfaces, then its Controller with the input boundary. Views receive their models/controllers/navigation and register themselves through listener interfaces. Main is absent from runtime data flow.
- Input/output and API, persistence, and session interfaces belong to Use Cases. Concrete SQL/API adapters belong to Frameworks and Drivers; the concrete SessionManager and Presenters/Controllers/ViewModels belong to Interface Adapters. Holiday and AI APIs use separate ports. HolidayLookupService is a reusable application service coordinating the holiday API and cache, without presenting a separate screen.
- InputData is transient and passed to `execute(inputData)`. Interactors retain injected dependencies only. The current user ID is read from the shared session on every authenticated execution; Views supply task IDs, never authoritative owner IDs. Only successful login updates the session; only confirmed logout clears it. Components remain reusable across accounts.
- `MonitoringController.open()` and `.update(...)` use the same MonitoringInputBoundary. Its InputData contains selection, ordering, and OPEN/UPDATE intent. Selecting a preset chooses both strategies; changing ordering alone preserves selection. No forwarding-only monitoring Interactor is needed.
- Pure navigation, form discard confirmations, and showing/canceling a logout or deletion dialog are UI operations. Only confirmed deletion/logout executes business logic. Returning from Monitoring requires no Interactor or generic StateResetter. Logout's Presenter resets its injected account/form models before showing Welcome, preventing an old account's UI state from carrying into the next session.
- Views synchronize text through Swing DocumentListeners and other fields through input listeners. Rendering suppresses those listeners to prevent recursive calls. Draft synchronization does not publish successful task results. Storage warnings use a separate observer event and do not replace State. A failure preserves the state/display present immediately before the storage attempt, including existing draft inputs.
- External I/O runs outside Swing's Event Dispatch Thread; State publication, navigation, and warning rendering run on it. Serialize application actions and factory operations, so login/logout and mutations do not overlap pending requests. The diagrams abstract scheduling rather than adding an asynchronous request framework.
- Repository reads complete privately before returning data; read/reconstruction failures do not publish partially restored accounts. A returned user graph has the saved country, owned tasks, and correct next-task counter. A repository may reuse the matching committed graph. SQL operations always scope a task by both owner ID and task ID. Updates/deletions require one affected row.
- Initialize the shared StudentUserFactory with the persisted global next-user counter before allowing account creation. A genuinely new database starts counters at 1. Failure to read an existing counter takes the READ-warning path; do not silently fall back to 1. Entity restoration uses saved counters and restoration methods, never creation methods. The Login diagram shows the actual mapping API.

## Transactions and failure handling

Create/sign-up open the actual Entity counter Memento with try-with-resources, create a private candidate, and save that candidate with the Memento's proposed counter in one SQL transaction. Ordinary factory getters still expose the committed counter while the scope is active. Commit the Memento and publish the candidate only after SQL commit. Every rejected/failed path closes the uncommitted scope before presentation.

The task/sign-up diagrams abbreviate statement sequences: COMMIT is attempted only after BEGIN and every statement succeed. Roll back only a begun transaction. Any failed write, including an insertion constraint failure, uses the WRITE warning and preserves the views and committed state. A username found by the earlier read-only duplicate check remains a business validation error. The SQL adapter also enforces uniqueness.

Editing uses `StudentTask.withUpdatedFields(...)`, leaving the original unchanged while validating and saving. After commit, remove the exact original instance and add the validated replacement under the same IDs, without observer callbacks between these serialized calls. Its ID is below the committed next-task counter, so adding it does not advance the counter. Deletion removes membership only after commit and never decreases that counter. These operations allocate no IDs and need no counter Memento. Publish output DTOs directly after success, without a fallible follow-up read.

Holiday lookup stages all successful missing-year responses and persists them together in one transaction. Country/year completeness markers belong to the cache repository, not Holidays; successful empty years remain cached. No deadlines means no cache/API calls. API failures leave affected years unknown and uncached, while task display and AI continue. Local-cache failures instead abort monitoring publication and use the storage-warning flow. Holiday warnings are raised on every request needing unavailable data.

## Monitoring rules and boundaries

Filter progress 100 first. Today/past dates are overdue; display all incomplete overdue tasks in due-date/title order above up to three upcoming tasks. Select upcoming tasks with the chosen comparator, then order only those selected tasks with the independently chosen comparator. Due date ranks earlier first, difficulty ranks Difficult/Average/Easy, and workload ranks larger first. Existing Entity comparators supply deadline and case-insensitive-title tiebreakers and exact workload ranking.

Every displayed task has a workload field in every mode: OVERDUE for today/past, URGENT for tomorrow, otherwise the Entity's finite BigDecimal display calculation in hours with exactly one decimal place and HALF_UP rounding. Rounded display values never determine ranking or tiebreakers. Never call the finite calculation for tomorrow or any workload calculation for an overdue task. Include overdue dates in holiday lookup. AI receives every displayed overdue row followed by selected rows, preserving order, even for an empty list and after holiday API failure. Populate the injected Markdown prompt template; AI failure displays exactly `Error: Could not retrieve comments from AI.`

Reopening or changing a mode retrieves current saved information. Completed tasks can still be edited/deleted, and lowering progress below 100 makes them eligible again. Midnight alone refreshes nothing in an open Monitoring View.

## Entity assessment

No Entity modification is required for the documented flows. An optional `TaskUser.replaceTask(...)` would encapsulate the serialized remove/add pair and preserve management-list position, but no requirement specifies that position. The existing APIs suffice without a new abstraction. StudentTaskFactory has stale comments permitting empty titles; executable StudentTask validation rejects them, matching the README.

The known date limitation remains deliberately deferred: SortingBySuggestedHoursToWorkPerDayStrategy captures LocalDate.now() independently of monitoring's supplied date. Eliminating a cross-midnight mismatch requires injecting that same reference date through the comparator and StudentTaskSortingStrategyFactory. The diagrams retain the real `createStrategy(strategy)` API, rather than inventing an overload or reproducing ranking outside Entities. This follows the README's explicit deferral.

## Validation

All 15 sequence diagrams and Entities.puml pass PlantUML 1.2024.8 syntax checks. All 23 Entity source files compile for Java 11, and 24 focused checks pass for one-decimal HALF_UP display, trailing zeroes, exact ranking when displayed values match, deadline/title tiebreakers, and urgent/overdue boundaries. Compilation and checks use temporary files outside the repository. This precision change covers the Entity display API and the listed design documents; UI integration remains deferred.
