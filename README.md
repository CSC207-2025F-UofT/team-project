# Study Scheduler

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

Requirements: Java 11+ and Maven (IntelliJ handles both).

1. Clone the repository and open it in IntelliJ as a Maven project.
2. Run `src/main/java/Main.java`.
3. Add tasks, import a calendar, set your working hours, and press **Generate schedule**.

**Google Calendar import (optional):** place your OAuth client file at
`src/main/resources/google-calendar-credentials.json`. On first import a browser window opens to sign in;
the token is saved in `tokens/`. Both are git-ignored. Importing an `.ics` file works without any setup.

## API

[Google Calendar API](https://developers.google.com/calendar/api) (v3), through Google's Java client libraries,
is used to read the student's events for a chosen date range. See `data_access/GoogleCalendarGateway.java`.
Both import sources implement `CalendarSourceGateway`, so the use case does not depend on where events come from.

## Data persistence

Tasks, imported events and the generated schedule are saved as JSON (via Gson) to `data/storage.json`
by `data_access/FileDataAccessObject.java`, and loaded again on startup. **Clear all data** resets it.

## Project structure (Clean Architecture)

| Layer | Package | Contents |
|---|---|---|
| Entities | `entity` | `Task`, `Event`, `FocusBlock`, `TimeBlock`, `Schedule` |
| Use cases | `use_case.*` | One interactor per user story, with input/output boundaries and data-access interfaces |
| Interface adapters | `interface_adapters.*` | Controllers, presenters and view-model state for each use case |
| Frameworks & drivers | `view`, `data_access`, `Main` | Swing views, file storage, calendar gateways, wiring |

## Tests

Interactor tests are in `src/test/java` (JUnit 5). Run them with `mvn test` or from IntelliJ.

## Screenshots

<!-- add screenshots here -->