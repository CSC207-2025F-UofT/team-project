# Revised Use Case 4 sequence diagrams

These are proposed technical flows based on the updated root `README.md`, the Entity-layer Java code, and the architecture instructions in this chat. Other use-case diagrams and non-Entity implementations were not treated as specifications. All original files are preserved; the existing class diagram is outside this sequence-only revision.

## Reading order and scope

| Diagram | Responsibility |
| --- | --- |
| `UseCase4A-Sequence.puml` | Open from Base View through Use Case 3's input boundary, using due-date defaults. |
| `UseCase4B-Sequence.puml` | Invoke that same boundary from the open view for workload, difficulty, due date, or independent selection/ordering. |
| `UseCase3-Sequence.puml` | Shared current-user retrieval, filtering, selection, ordering, workload calculation, holidays, and automatic AI output. Starts at the input boundary. |
| `HolidayLookup-Sequence.puml` | Shared country/year cache lookup, holiday API fallback, transactional persistence, and error propagation. |
| `MonitoringOutput-Sequence.puml` | Shared Presenter/State/ViewModel/observer flow, successful opening, and state-preserving storage warnings. |
| `UseCase4A2-Sequence.puml` | Return to Base View, resetting only local Monitoring UI state. |
| `UseCase4C-Sequence.puml` | One logout confirmation with mutually exclusive confirm and cancel/close paths. |

The shared flows cover the related Story 3 and Story 5 monitoring requirements without duplicating their business logic. The `ref` frames refer to diagrams in this directory; they are documentation references, not extra runtime calls. The opening and customization controllers both use `MonitoringInputBoundary`; separate forwarding-only interactors and duplicate monitoring output pipelines are unnecessary.

## Architecture conventions

- A lifeline labelled `port : Interface (Implementation)` represents a single runtime object called through its interface. Interfaces do not execute or forward messages independently. A View and its listener implementation likewise share one lifeline.
- Main/AppBuilder assembles dependencies once through constructor injection. A single `SessionManager` instance is shared; its interface belongs in the Use Case layer and its implementation in Interface Adapters. The monitoring interactor obtains the current user ID on each execution rather than retaining a previous account's ID.
- `MonitoringInputData` carries the two `SortingStrategy` choices and an `OPEN`/`UPDATE` intent. The intent tells the Presenter whether a successful result should open the view. InputData and all intermediate results are local to the execution. The injected Markdown template is populated with all displayed rows in order, including an empty list.
- API ports (`HolidayApiBoundary` and `AiCommentApiBoundary`) are separate Use Case interfaces; their concrete HTTP/API adapters and SQL adapters belong in Frameworks and Drivers. `HolidayLookupService` is a Use Case application service that implements the reusable lookup boundary and coordinates those ports. Its result is data returned to the parent monitoring use case; it does not present a separate screen.
- Non-Entity method and DTO names describe the proposed contracts; they do not claim existing implementations are correct or already provide those methods. Self-messages containing Entity expressions show local evaluation, not new Entity APIs.
- Views register through observer interfaces during assembly and retrieve state when notified. External I/O should run outside Swing's Event Dispatch Thread; complete Presenter publication and rendering must be dispatched onto that thread. The diagrams abstract thread scheduling and assume serialized user actions, not overlapping requests.
- The monitoring input controls can synchronize draft choices into the ViewModel before execution. Failed retrievals/writes preserve the state and display present at the start of that storage attempt. A warning is a separate observer event, not a replacement State. No loading/empty result is published before a successful result is ready.
- Holiday cache reads distinguish a missing year from a successfully retrieved empty year. Newly fetched entries are staged privately and saved together in one SQL transaction. A write failure rolls back the transaction; no committed in-memory cache or view changes are published before success. The cache DTOs, completeness markers, and persistence belong outside Entities.
- Cache availability is checked only for displayed deadlines, including overdue dates. A missing year that cannot be fetched has unknown holiday status; it must not be presented as confirmed non-holiday. Its warning is shown on every monitoring request that needs unavailable data. API failure still permits tasks and AI comments; local-cache failure follows the stricter local-storage rules instead.
- These operations allocate no task/user IDs. Entity counter Mementos are therefore not needed here: the minimal Memento requirement applies to tentative counter allocations in account/task writes. Holiday writes use private candidates and SQL transactions, without adding a redundant live-cache snapshot.

## Entity assessment

The existing completion/deadline classifiers, three comparator strategies, factory, and workload utility support these flows. No Entity change is required beyond the already documented reference-date limitation, and no Entity files were changed.

`SortingBySuggestedHoursToWorkPerDayStrategy` captures `LocalDate.now()` internally. To eliminate the cross-midnight mismatch without recomputing or duplicating ranking outside Entities, it would need to accept the same reference date used for classification/workload display, exposed through the sorting factory as well. The root README explicitly defers that bug, so these diagrams retain the actual `createStrategy(strategy)` API and flag the limitation instead of inventing a date-taking overload.

`Holidays` does not track country/year retrieval completeness, including successful empty results. That does not require an Entity change: completeness is cache metadata maintained by the lookup service and repository, while `Holidays` remains a collection of dates.
