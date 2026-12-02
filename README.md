# Project Name: Note Annotator
## Team Information
Team number : Group 42
### Team Members
- Richard X
- Leyi S
- Gloria L
- Frank H
---
## Project Description
### Domain
A Java Swing desktop application in which students import and read PDF documents and annotate them with text notes and rendered LaTeX formulas. Documents and annotations are saved locally and can be reopened in a later session. A second milestone adds automatic detection of lemmas, footnotes, and citations, with one-click lookup of what a detected reference means through an external API.

---
## User Stories

### MVP 1 — Import, read, and annotate
- **US1 — Import a PDF:** As a student, I want to import a PDF file and view its first page, so that I can read my course materials inside the app.
- **US2 — Navigate pages:** As a student, I want to move to the next/previous page or jump to a page number, so that I can read the entire document.
- **US3 — Add a text annotation:** As a student, I want to place a text note at any position on a page, so that I can comment on specific content.
- **US4 — Add a LaTeX note:** As a student, I want to insert a LaTeX formula as an annotation, so that mathematical expressions are rendered correctly in my notes.
- **US5 — Show/hide annotations:** As a student, I want to toggle annotation visibility, so that I can switch between the clean PDF and my annotated view.
- **US6 — Save and reopen:** As a student, I want to save a document together with its annotations and reopen it later, so that my work persists between sessions.
- **US7 — Dashboard of saved documents:** As a student, I want a dashboard that lists my saved documents, so that I can quickly find and reopen one.

### MVP 2 — Reference detection and lookup
- **US8 — Look up a reference:** As a student, I want to select a lemma, footnote, or citation and look up what it means through an external API, so that I can understand references without leaving the document.

### Future (after the MVPs)
- **US9 — Collaborative view:** As a student, I want to switch between "my annotations" and "all annotations", so that I can see what my teammates have annotated.
- **US10 — Log in (optional):** As a student, I want to log in, so that my annotations are associated with my account.
---
## Use Cases

### Use Case 1

**NAME:** Import PDF

**Primary actor:** Student (the user)

**Preconditions:** The application is running, and the user has a PDF file available locally.

**Trigger:** The user chooses "Import PDF" and selects a file in the file chooser.

**Success Outcome:** The PDF is loaded, its first page is rendered in the viewer, and a new `Document` is registered and ready to annotate or save.

**Main Success Scenario:**
1. The user clicks "Import PDF".
2. The system opens a file chooser.
3. The user selects a `.pdf` file and confirms.
4. The system validates and loads the file through the PDFBox adapter.
5. The system renders the first page and displays it in the PDF viewer.
6. The system registers a `Document` with its id, source path, and page count.

**Extensions:**
- 3a. The selected file is not a valid PDF: the system shows an error dialog and returns to the previous state.
- 4a. The file is corrupted or unreadable: the system shows an error and opens no document.
- 6a. Saved data already exists for this document: the system offers to restore its saved annotations (see Use Case 5).

### Use Case 2

**NAME:** Navigate Pages

**Primary actor:** Student

**Preconditions:** A document is open and has at least one page.

**Trigger:** The user clicks next/previous, or enters a page number in the page controls.

**Success Outcome:** The requested page is rendered and displayed at the current zoom, with that page's annotations shown.

**Main Success Scenario:**
1. The user requests a target page (next, previous, or jump to page N).
2. The system computes the target page index and confirms it is within range.
3. The system renders that page through the PDFBox adapter and displays it.
4. The system updates the current-page indicator and re-draws the annotations belonging to that page.

**Extensions:**
- 2a. The target page is out of range (before the first or after the last page): the system clamps to the nearest valid page and keeps the navigation controls consistent.

### Use Case 3

**NAME:** Add Annotation (text or LaTeX)

**Primary actor:** Student

**Preconditions:** A document is open and the user is viewing the page to annotate.

**Trigger:** The user clicks a position on the page and chooses to add a text note or a LaTeX note.

**Success Outcome:** A new `Annotation` is stored at the chosen position and rendered on the page, and it is included in the next save.

**Main Success Scenario:**
1. The user clicks a point on the page and selects "Add text note" or "Add LaTeX note".
2. The system opens an input panel and converts the click point into normalized (0–1) x/y coordinates.
3. The user enters content (plain text or LaTeX) and confirms.
4. The system creates an `Annotation` (id, documentId, ownerId, page, normalized x/y, kind, content, visible = true).
5. For a LaTeX note the system renders the formula through the JLaTeXMath adapter; for a text note it displays the text directly.

**Extensions:**
- 3a. The user cancels the input: no annotation is created.
- 5a. The LaTeX is invalid: the system shows an error placeholder on the note instead of crashing and lets the user edit it.

### Use Case 4

**NAME:** Toggle Annotation Visibility

**Primary actor:** Student

**Preconditions:** A document that contains one or more annotations is open.

**Trigger:** The user toggles show/hide for a single annotation or for all annotations.

**Success Outcome:** The affected annotations' visibility is updated and the page overlay is re-rendered.

**Main Success Scenario:**
1. The user chooses to hide or show an annotation (or all annotations).
2. The system flips the `visible` flag on the affected `Annotation`(s).
3. The system re-renders the page overlay to reflect the new visibility.

**Extensions:**
- The current page has no annotations: the visibility toggle is disabled.

### Use Case 5

**NAME:** Save and Restore a Document with its Annotations

**Primary actor:** Student

**Preconditions:** For saving, a document is open; for restoring, saved data for a document already exists.

**Trigger:** The user clicks "Save"; or the user reopens a document that was previously saved.

**Success Outcome:** Document metadata and annotations are persisted and later reconstructed unchanged, including their page positions.

**Main Success Scenario (save):**
1. The user clicks "Save".
2. The system serializes the `Document` and its `Annotation`s through `DataAccessInterface`.
3. The persistence adapter writes the data (local JSON or SQLite).
4. The system confirms that the save succeeded.

**Main Success Scenario (restore):**
1. The user opens a document that has saved data.
2. The system reads the stored data through `DataAccessInterface`.
3. The system reconstructs the `Document` and `Annotation`s and positions them on their pages.

**Extensions:**
- Save 2–3a. The write fails (permissions or disk error): the system shows an error and keeps the in-memory data.
- Restore 2a. No saved data exists: the system opens the document with no annotations.
- Restore: the stored data is malformed: the system skips the corrupt record and warns the user.

### Use Case 6

**NAME:** View the Saved-Documents Dashboard

**Primary actor:** Student

**Preconditions:** The application is running; zero or more documents have been saved.

**Trigger:** The user opens the dashboard (or the application starts on it).

**Success Outcome:** The dashboard lists the saved documents and the user can reopen one.

**Main Success Scenario:**
1. The system requests saved-document summaries through `DataAccessInterface`.
2. The system displays each saved document (name, and optionally date and annotation count).
3. The user selects a document.
4. The system opens it and restores its annotations (see Use Case 5, restore).

**Extensions:**
- 1a. No documents have been saved: the dashboard shows an empty state with an "Import PDF" prompt.

### Use Case 7

**NAME:** Detect Reference Markers

**Primary actor:** Student (detection is performed by the system at the user's request or on page load)

**Preconditions:** A document is open and its text can be extracted.

**Trigger:** The user requests "detect references", or detection runs automatically when a page is opened.

**Success Outcome:** Lemma, footnote, and citation markers are identified and stored as `ReferenceMarker`s with their positions.

**Main Success Scenario:**
1. The system extracts the page text through the `TextExtractor` port (PDFBox).
2. The system applies heuristics/regular expressions to find lemma, footnote, and citation patterns.
3. For each match the system creates a `ReferenceMarker` (kind, page, matched text, coordinates).
4. The system marks the detected references in the view so they can be right-clicked for lookup.

**Extensions:**
- 1a. The PDF is scanned/image-only and has no extractable text: the system reports that text is unavailable and relies on manual selection for lookup.
- 2a. No markers are found: the system shows a "no references detected" state; manual lookup remains available.

### Use Case 8

**NAME:** Resolve a Reference (external API lookup)

**Primary actor:** Student

**Preconditions:** A detected `ReferenceMarker` (or manually selected text) exists, and a `ReferenceResolver` is configured.

**Trigger:** The user right-clicks a marker or text selection and chooses "Look up".

**Success Outcome:** An explanation of the reference, returned by the external API, is displayed in a lookup panel.

**Main Success Scenario:**
1. The user right-clicks a detected marker (or selected text) and chooses "Look up".
2. The system passes the marker's text and kind through the `ReferenceResolver` port.
3. The API adapter calls the external API over HTTP using the JDK `java.net.http.HttpClient`, reading the API key from an environment variable.
4. The system displays the returned explanation in a lookup panel.

**Extensions:**
- 3a. The network/API call fails or no API key is set: the system falls back to `FakeReferenceResolver` (or shows an offline message) so the demo does not crash.
- 1a. The selection is not a recognized marker: the system still sends it as a manual lookup.

### Future Use Cases (post-MVP, to be fully specified when taken on)
- **Use Case 9 — Filter Annotations (mine/all):** supports the collaborative view by switching between the current user's annotations and everyone's, using the `Annotation.ownerId` field.
- **Use Case 10 — Log In / Authenticate:** verifies a user and loads their documents via the `User` entity.


---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Frank H | Import and view a PDF; page navigation (UC1, UC2) |
| Richard X | Add text/LaTeX annotations and toggle visibility (UC3, UC4) |
| Gloria L & Leyi S | UI: wireframe, saved-documents dashboard, PDF viewer/page controls, annotation panel (views for UC1–UC6) |
| _to assign_ | Save/restore and data persistence (UC5, UC6 backend) |
| _to assign (proposed Frank H)_ | Reference detection + external API lookup (UC7, UC8) |

---
## Entities
### Document
Represents an imported PDF: a unique id, the source file path, the page count, and the collection of `Annotation`s and `ReferenceMarker`s attached to it.
### Annotation
A single note anchored to a page at normalized (0–1) x/y coordinates, so its position survives zoom and window resizing. Fields: `id`, `documentId`, `ownerId` (kept even before login, to support the future collaborative view), `page`, `x`, `y`, `kind` (`TEXT` or `LATEX`), `content`, `visible`.
### User
Represents an account for the future login/collaboration features. Annotations already carry an `ownerId`, so login can be added without changing the stored annotation data.
### ReferenceMarker
A detected lemma, footnote, or citation: a `kind` (`LEMMA` / `FOOTNOTE` / `REFERENCE`), the page, the matched text, and its coordinates. Produced by UC7 and consumed by the UC8 lookup.

---
## API Usage
**API Name:** _To be confirmed by the team._ Default proposal: an LLM API (e.g. Claude) that can explain lemmas, footnotes, and citations in a single integration. Fallback: Crossref / Semantic Scholar (free, no API key), which resolves literature citations to title/authors/year but cannot explain lemmas or footnotes.

**Documentation:** _link to be added once the API is chosen._

**How it is used in the program:** The `ResolveReference` use case (UC8) calls a `ReferenceResolver` interface in the interface-adapters layer; a framework-level adapter performs the HTTP request with the JDK `java.net.http.HttpClient` when the user right-clicks a detected marker. The API key is read from an environment variable and is never committed to git. A `FakeReferenceResolver` returns canned results so unit tests and the demo work fully offline.

---
## Design Diagrams
### UML Class Diagram
### Sequence Diagrams
_(to be added)_
---
## How to Run
_[Instructions for running the program — to be added once the Maven build is set up.]_
---
## Notes
- Third-party libraries are isolated behind interfaces in the frameworks layer: **Apache PDFBox** (PDF rendering, text extraction, later export), **JLaTeXMath** (offline LaTeX rendering), and **FlatLaf** (modern Swing look and feel). PDFBox and JLaTeXMath are local libraries, **not** web APIs; the only external web API is the reference resolver above.
- The persistence mechanism (local JSON/Gson vs. SQLite/JDBC) is still to be confirmed. Both sit behind `DataAccessInterface`, so the choice does not affect the entity and use-case layers.
