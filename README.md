# Clean Merge

A Java Swing app that turns a student's to-do list and existing calendar into a realistic study schedule.
The student enters tasks with time estimates, imports their classes and events (an .ics file or Google Calendar),
and the app places focus blocks into the free time, with no conflicts and with breaks between blocks.
The generated week can then be viewed and adjusted by clicking on a block.

## User stories

| # | Owner | User story |
|---|---|---|
| 1 | Matthew | As a student, I want to enter and edit my to-do list with estimated times for each task, so the software can later turn it into a realistic study schedule. |
| 2 | YouWu | As a student, I want to upload my current schedule (for example from Google Calendar) so the software can avoid time conflicts between my focus blocks and classes/events. |
| 3 | Jack | As a student, I want the software to generate a suggested schedule based on my current schedule and to-do list, so that my study blocks are realistic (no conflicts, reasonable breaks) and cover all my tasks. |
| 4 | Andrew | As a student, I want to view and interactively adjust the generated schedule (for example, by moving focus blocks) so I can customize it to my needs. |

## How to run

**Requirements:** Java 11+ and Maven (IntelliJ handles both).

1. Clone the repository and open it in IntelliJ as a Maven project.
2. Run `src/main/java/Main.java`.
3. Add tasks, import a calendar, set your working hours, and press **Generate schedule**.

## Importing a calendar

Click **Import calendar...** in the top bar. Imported events are saved automatically, and when importing into a non-empty list you can choose to replace or keep existing events.

| Source | Setup required | How to import |
|---|---|---|
| **`.ics` file** | None | **Import Calendar → Import .ics File**, then choose any `.ics` file |
| **Google Calendar** | OAuth credentials file (see below) | **Import Calendar → Import Google Calendar**, choose an optional date range, and sign in |

### Google Calendar setup

Place an OAuth desktop client file at `src/main/resources/google-calendar-credentials.json`. This file is excluded from Git to avoid exposing OAuth client secrets (provided separately on MarkUs for grading).

- **First-time sign-in:** A browser window opens to authorize read-only calendar access. If Google shows an "unverified app" warning, click **Advanced → Go to Clean Merge** to continue.
- **Saved login:** The token is stored locally in `tokens/` (also git-ignored) and can be cleared anytime via **Sign Out**.

<details>
<summary>How to create your own Google OAuth credentials</summary>

1. Open [Google Cloud Console](https://console.cloud.google.com/), create or select a project, and enable the **Google Calendar API**.
2. Go to **APIs & Services → Credentials → Create Credentials → OAuth client ID**, choose **Desktop app**, and download the JSON file (see Google's [Calendar API Java Quickstart](https://developers.google.com/calendar/api/quickstart/java)).
3. Rename the file to `google-calendar-credentials.json` and place it in `src/main/resources/`.

</details>

## API

[Google Calendar API](https://developers.google.com/calendar/api) (v3), through Google's Java client libraries,
is used to read the student's events for a chosen date range. See `dataaccess/GoogleCalendarGateway.java`.
Both import gateways (`GoogleCalendarGateway` and `IcsCalendarGateway`) extend `dataaccess/AbstractCalendarGateway.java`
(applying the Template Method pattern) and implement `CalendarSourceGateway`, so the use case does not depend on where events come from.

## Data persistence

Tasks, imported events, the generated schedule, and scheduler settings are saved as JSON (via Gson) to `data/storage.json`
by `dataaccess/FileDataAccessObject.java`, and loaded again on startup. **Clear all data** resets it.

## Project structure (Clean Architecture)

| Layer | Package | Contents |
|---|---|---|
| Entities | `entity` | `Task`, `Event`, `FocusBlock`, `TimeBlock`, `Schedule` |
| Use cases | `usecase.*` | Interactors for each user story (plus scheduler settings), with input/output boundaries and data-access interfaces |
| Interface adapters | `interfaceadapters.*` | Controllers, presenters and view-model state for each use case |
| Frameworks & drivers | `view`, `dataaccess`, `Main` | Swing views, file storage, calendar gateways, wiring |

## Tests

Interactor tests are in `src/test/java` (JUnit 5). Run them with `mvn test` or from IntelliJ.

## Screenshots

### Main workspace
![Main workspace](docs/screenshots/main-window.png)

### Calendar import dialog
![Calendar import dialog](docs/screenshots/import-window.png)
