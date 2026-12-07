# Finder design: UC4 implementation

Owner: Yuheng Liu

Implementation reference for the UML diagrams: the `feature/finder` branch.
The scope is manual internship search. Profile, resumes, saved applications and
analytics remain separate team features.

See [the shared job contract and Ling review](shared-job-contract.md) for the
canonical entity, API signatures, failure semantics and remaining integration work.

## Architecture and source dependencies

### Search boundaries and presentation

`FinderView` submits criteria through the controller and observes the view model.
`SearchJobsInteractor` implements the input boundary and depends on the output
boundary and job search port. Each live Finder tab has its own controller, view model and posting lookup.
The output decorator stores the complete results before forwarding them to the
presenter. Green boxes in the class diagrams denote interfaces.

![Finder class diagram showing the view, search boundaries, presenter, output decorator and view model](finder-uml/finder-classes.svg)

[Edit the class diagram in PlantUML](finder-uml/finder-classes.puml)

### Job sources and pagination

Both providers produce `JobPosting` objects. Greenhouse uses `BoardKeywordSearch`
to search the retrieved postings. Jooble supports numbered pages, so its
interactor keeps at most one active `PagedInternshipSearch`.

![Retrieval class diagram showing the Greenhouse and Jooble contracts, implementations and shared entity](finder-uml/finder-sources.svg)

[Edit the retrieval diagram in PlantUML](finder-uml/finder-sources.puml)

Input Boundary, Output Boundary, input/output data and the job-source contract
belong to `use_case`. The Interactor imports only entities, use-case types and
standard Java utility classes. HTTP, JSON, HTML parsing and Swing remain outside.

| Package | Types and responsibilities |
| --- | --- |
| `entity` | Immutable `JobPosting` and `WorkArrangement`; no storage or UI dependency. |
| `use_case.port` | `JobSource`, `CompanyBoardSource`, `JobSearchSource`, `PagedJobSearchSource`, `JobFetchResult`, `JobSourceException`, `SourceFailure`. |
| `use_case.common` | Pure shared `InternshipClassifier`. |
| `use_case.search_jobs` | Input Boundary/Data, Interactor, Output Boundary/Data. |
| `interface_adapter.search_jobs` | Controller, Presenter, observable ViewModel and immutable State/Row. |
| `data_access` | `JoobleJobSearch`, `GreenhouseJobSource`, JSON/HTML mapper, company-board configuration value, explicit offline `DemoJobSource`. |
| `view` | Swing `FinderView` and the browser-opening adapter. |
| `app` | Configuration loading, `FinderApplication` composition root and `Main`. |

## Runtime sequence

### Greenhouse search

Selecting one employer retrieves that board. Selecting **All companies** retrieves
up to four boards concurrently. Each successful board, including an empty one,
can be reused by Finder and Recommendations for 15 minutes in the same process.
The first matching board appears immediately. Later progress updates include
the number of boards checked. The final list follows directory order and
preserves the selected posting when rows move. Failed boards are reported and
retried on the next search.

![Greenhouse sequence from user input through board retrieval, local filtering and output](finder-uml/greenhouse-search.svg)

[Edit the Greenhouse sequence in PlantUML](finder-uml/greenhouse-search.puml)

### Jooble search and Load more

A new search starts at page 1. **Load more** resumes the same session and reveals
up to ten additional matches. The session requests another page only when it
needs more qualifying jobs. A failed later page remains eligible for retry.

![Jooble sequence showing the session shared by Search and Load more](finder-uml/jooble-pagination.svg)

[Edit the Jooble sequence in PlantUML](finder-uml/jooble-pagination.puml)

### Display results and save a selection

After either search succeeds, the decorator indexes the original postings and the
presenter updates the visible rows. When the user clicks **Save to Shortlist**,
the selected row's stable ID identifies the original posting, even after sorting.
The saved profile supplies the user ID for the handoff to UC8.

![Sequence from successful search output to screen update and the UC8 shortlist handoff](finder-uml/finder-shortlist.svg)

[Edit the results and shortlist sequence in PlantUML](finder-uml/finder-shortlist.puml)

The controller disables duplicate searches while one is running. Blocking HTTP
never runs on the event-dispatch thread. The presenter uses an injected UI
executor; production supplies `SwingUtilities::invokeLater`. The composition root
closes the worker when the window closes.

## Search behaviour

- Both tabs accept a keyword, company, location, or work arrangement on its own or in combination. Greenhouse uses the selected board as the company criterion. Jooble defaults the location to Canada after validation.
- The Company selector defaults to all configured boards. Each search captures the current board
  on the UI thread. `CompanyBoardSource.fetchCompany` retrieves a selected token or the board
  identified by a hosted URL. Shared callers continue to use `JobSource.fetch()` for all configured boards.
- Company boards use whitespace-separated query terms and case folding with `Locale.ROOT`.
  Every term must match the title or plain description. One- or two-character alphanumeric terms
  match whole words. `AI` also matches `GenAI` and `artificial intelligence`. Other terms use
  literal substring matching. Different terms can match different fields.
- If the Greenhouse location contains only a work arrangement, Finder shows any explicit
  job posting locations alongside it. For onsite and hybrid jobs, the posting's office
  locations provide a fallback. An ordinary location is displayed as supplied.
- Jooble sends one POST per page. Supplied job keywords search titles and descriptions.
  A company without job keywords uses employer-name search; a location alone sends empty keywords.
  A blank location searches Canada. If the optional company field is filled, Finder checks
  the employer name for that text (case-insensitive substring) before counting a match.
- Remote, hybrid and on-site filters use the arrangements offered by the posting. A listing that explicitly offers alternatives matches each one. **Any** also includes unspecified arrangements.
- Each Jooble search keeps its original criteria, next page, seen IDs, and qualifying jobs.
  Finder displays up to 10 at a time in provider order. **Load more** first uses any undisplayed
  matches from the previous page, then fetches more pages as needed. When filtering by arrangement, one action fetches up to three new pages. A failed page can be retried
  without losing existing rows. An empty page or reaching the reported total ends retrieval.
- Titles must contain an explicit intern/internship/co-op indicator with word
  boundaries. "Internal", "International" and "Internet" do not qualify.
- A successful empty retrieval or no matching postings is a valid zero result.
- Partial failures retain available matches and display failed-board warnings,
  including when there are zero matches.
- Total retrieval failure is an error with retry available.
- Results display title, company, location and work arrangement. Selecting a row exposes its
  copyable application URL and enables the browser button. Table sorting preserves
  the association between the displayed row and its original URL.
- Opening a link only asks the browser to open an HTTP(S) URL. It does not save,
  upload or submit an application or modify any profile, resume or application.

## Design principles and patterns

- SRP: matching rules, HTTP/JSON mapping and display formatting have separate
  reasons to change.
- DIP: the Interactor depends on `JobSearchSource` and the output boundary; real and
  fake sources are interchangeable.
- OCP: another search provider can implement `JobSearchSource` without changing the search
  orchestration.
- Observer: `PropertyChangeSupport` notifies the View of ViewModel changes.
- Builder: `JobPosting.Builder` supports readable construction of immutable
  snapshots with optional fields, rather than a long positional constructor.
  This is newly implemented code, not merely a pattern label on a diagram.

These demonstrate course patterns. They do not by themselves satisfy the rubric's
Exceptional requirement for an appropriate pattern not presented in class.

## Verification

Run `mvn verify` with JDK 11. Tests include:

- Input normalization, AND matching, internship word boundaries and locale handling.
- Empty, partial and failed retrieval; read-only collection ownership.
- A local HTTP server exercising the real Java client, mapping, timeouts,
  unsuccessful status codes, invalid records and interruption.
- Presenter scheduling and warnings; controller busy-state, retry and executor failure.
- The real composition root and Swing controls on the EDT, including sorting,
  URL selection and a slow background source.
- An import guard for Entities/Use Cases. This guards ordinary import dependencies;
  it supplements rather than replaces review of architecture and runtime behaviour.

Checkstyle uses the course Google configuration with pinned engine 10.26.1.
The only package-name exception preserves existing CSC207 underscore packages.
Untouched teammate entity/placeholder files have explicit baseline exclusions.
All Finder production and test files are checked.

A deterministic UI preview can be rendered without a display:
`mvn -Dtest=FinderViewTest -Dfinder.preview.path=target/finder-preview.png test`.
Tests assert behaviour rather than pixel equality.

`Main --check-api` is a separate, explicit live-service smoke check. Normal tests
do not call the internet. `--demo` uses fictional listings and labels them as such.

### Greenhouse directory timing, 2026-12-03

One live run per version used JDK 11, the same 500 configured boards, and a
headless Swing Finder wired to the controller, presenter and real HTTP client.
The first-row time ends when the table model receives a matching row. The
completion time ends at the final UI state. Request counts come from the Java
HTTP client log. Each cold run started in a fresh JVM.

| Scenario | First row | Completion | HTTP requests | Matching rows |
| --- | ---: | ---: | ---: | ---: |
| Previous sequential search, `AI` (dc3176e) | 69.645 s | 69.645 s | 500 | 1,225 |
| Concurrent search, `AI` | 0.277 s | 29.345 s | 500 | 1,225 |
| Same session, new keyword `software` | 0.006 s | 0.524 s | 0 | 1,230 |
| Same session, recommendation retrieval and ranking | — | 0.066 s | 0 | 80 |

Both cold runs received 500 successful HTTP responses. The recommendation
measurement covers the shared job source and the real matcher with the skill
`Java` and preferred role `software`. It excludes profile loading and screen
rendering. Live network conditions and postings can change between runs.

### Verified on 2026-11-16

- JDK 11 `mvn verify`: successful executable JAR build; 49 tests passed, no failures.
- Checkstyle: 0 violations under the documented configuration and baseline exclusions.
- `jdeps -verbose:class -filter:none target/classes`: inspected Entity/Use Case
  dependencies; no Swing, transport, JSON, file IO or outer application dependencies.
- Packaged `--check-api`: Cloudflare and Figma both succeeded, returning 610 postings,
  including 17 matching the internship title rule. Counts are a live snapshot.
- Swing component integration tests and the rendered preview passed. A desktop JVM
  was launched successfully; native-window automation could not select the Java app,
  so no claim is made that native browser interaction was automated.
- Trial merge with Ling's reviewed UML branch: no Git conflicts. There is still no
  Profile/Recommendation implementation against which to run cross-feature tests.
