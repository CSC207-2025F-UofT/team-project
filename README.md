# CSC207: Internship Finder and Tracker
## [TUT0301] Group 40 - BA3185
[Run the app](#how-to-run) · [Use cases](#use-cases) · [MVP responsibilities](#minimal-viable-product-mvp) · [Architecture and diagrams](#design-diagrams)

### Team Members
- Emily Kim
- Jerry Zhou
- Austin Wu
- Yuheng Liu
- Lingnan Meng
---
## Project Description
### Domain

This Java Swing application helps students find internships, compare openings against their skills and preferences, shortlist jobs, and keep PDF résumé versions for later use. A student can search before creating a profile. Saving a local profile enables personalized recommendations, a persistent shortlist and a résumé collection. Applications are submitted on the employer’s website.

---
## User Stories

Stories 1 and 5–7 are available in the desktop app. Story 2 includes a working résumé collection. Linking a version to a submitted application is future work. Story 3’s shortlist is available through Stories 6–7. Application status, priority and deadline tracking (Story 3) and the progress dashboard (Story 4) remain planned.

### User Story 1
As a user, I want to search for internship opportunities that match my search keywords so that I can find relevant positions and spend less time browsing company websites.

### User Story 2
As a user, I want to create or upload multiple resume versions and associate them with my saved internship 
applications so that I can keep track of which resume I submitted to each employer.

### User Story 3
As a user, I want to save internship opportunities, update their application statuses, and organize them by priority 
or deadline so that I can manage my applications in one place.

### User Story 4
As a user, I want to have a hub where I can receive a visual summary of my internship application progress, including 
the number of applications submitted over time and the number that have progressed beyond the first interview, 
so that I can evaluate my application progress.

### User Story 5
As a user, I want to create a profile with all my qualifications so that I would be recommended internships without 
having to search

### User Story 6
As a user, I want to save internship postings that I may apply to into a shortlist so that I can easily find them and 
work on them later.

### User Story 7
As a user, I want to remove internship postings from my shortlist so that I can keep my shortlist updated and focus on 
opportunities I am still interested in.

---
## Use Cases

The nine use cases below use the README’s current numbering. The [MVP table](#minimal-viable-product-mvp) maps earlier PR and diagram numbers to the same workflows.

### Use Case 1: Import Resume

**Lead** Emily Kim · **MVP** Yes · **Actor** Student with a saved profile

**Trigger and outcome.** The student opens **Resumes → Resume Builder → Import PDF** to add an existing résumé to their collection.

1. Optionally enter a résumé name and choose **Import PDF**.
2. Select the PDF. If the name field is empty, the app uses the filename without its extension.
3. On a successful import, the app stores a separate version for the current profile and displays **Resume Completed**. Select **View PDF** to open it or **Save Resume** to return to the updated list.

**Alternatives.** Canceling the file chooser leaves the collection unchanged. An unreadable file or a file without a PDF header produces an error. From **Saved Resumes**, the student can select a version to open it or choose **Delete** and confirm removal.

### Use Case 2: Create a resume in the system

**Lead** Emily Kim · **MVP** No · **Actor** Student with a saved profile

**Trigger and outcome.** The student opens **Resumes → Resume Builder** to create a PDF version from a form.

1. Enter a résumé name and fill in experience, education and skills.
2. Select **Generate Resume**. The app renders the PDF, stores it under the saved profile and displays the completed version.
3. Select **View PDF** to inspect it or **Save Resume** to return to the list. The version is already stored when the completed screen appears.

**Alternative.** A blank name leaves the student on the form with a message requesting a name.

### Use Case 3: Search Internship Opportunities
Owner: Yuheng Liu

MVP: Yes

Implementation: [Finder architecture and verification](docs/design/finder.md).
Shared integration contract: [Job posting and source boundaries](docs/design/shared-job-contract.md).

Primary actor: A user looking for internship opportunities.

**Supporting actors.** Greenhouse Job Board API and Jooble Canada REST API.

**Preconditions.** Finder is open. Live searches need an internet connection. **Company boards** works without credentials. **Jooble Canada** requires a Canada-issued `JOOBLE_API_KEY`.

**Trigger.** The student presses **Search** or Enter after entering search criteria.

**Success outcome.** The student can review matching internships and open a listing.

**Main success scenario**

1. Choose **Company boards** or **Jooble Canada**.
2. Enter keywords, a company, a location, or any combination of the three. On **Company boards**, select a directory entry to search that employer’s internships.
3. Finder retrieves postings from the selected source and keeps titles containing an internship indicator such as `intern`, `internship`, or `co-op`. Matching ignores case and respects word boundaries, so `Software Engineering Intern` qualifies and `Internal Tools Engineer` does not.
4. Finder shows the number of matches displayed, with each posting’s title, company, and location. A missing location appears as **Not specified**. Jooble shows up to 10 matching internships on the first search. **Load more** appends up to 10 more.
5. Select a row to see its copyable URL. **Open application page** opens that listing in the browser. Applying takes place on the external site. On the Jooble tab, the **Source** link opens Jooble Canada’s homepage.

**Extensions**

- **Empty search.** Both tabs ask for at least one of keywords, company, or location before requesting postings.
- **No matches.** A successful search can return zero matching internships. Matches indicate keyword relevance. Students review the posting for eligibility.
- **Greenhouse directory search.** Finder shows matches and the number of boards checked while the search runs. Changing keywords or location can reuse recently fetched postings.
- **Greenhouse board unavailable.** If some requested boards fail, Finder displays matches from the others and identifies the unavailable boards. If all fail, it displays an error.
- **Jooble request fails.** An initial failure displays an error. If a later page fails, Finder keeps the rows already found and shows a warning. **Load more** retries that page.
- **Browser fails to open.** The selected listing URL remains available to copy.

**Failure guarantee.** A failed search preserves saved postings and résumés.

### Use Case 4: Create a Qualification Profile

Lead: Lingnan Meng

MVP: Yes

Primary actor: Student

Preconditions: The application is available, and the student does not have a saved profile.

Trigger: The student requests to create a profile.

Success outcome: The student's qualifications and preferences are saved, are available in later sessions, and can be used for personalized recommendations.

Main success scenario
1. The student requests to create a profile.
2. The system requests their program, optional expected graduation year, skills, and optional internship preferences.
3. The student supplies the information and submits it.
4. The system checks the required information and the format of any graduation year entered. Repeated skill entries are treated as one skill.
5. The system saves the profile and shows the saved information.
6. The system offers personalized suggestions through UC6 without requiring a separate search query.

Extensions
- 3a. The student cancels before submission: No profile is created.
- 4a. The program or skills are missing, or the graduation year is invalid: The system identifies the affected information and preserves the entered values. The student corrects them and returns to step 3.
- 5a. Saving fails: The system explains that the profile was not saved and retains the entered values for another attempt.
- 6a. Recommendations are unavailable: The created profile remains saved. UC6 handles the recommendation failure.

### Use Case 5: Update a Qualification Profile

Lead: Lingnan Meng

MVP: Yes

Primary actor: Student

Preconditions: The student has a saved profile.

Trigger: The student requests to update their qualifications or preferences.

Success outcome: The revised profile is saved, is visible to the student, and is used for later recommendations.

Main success scenario
1. The student requests to update their profile.
2. The system displays the currently saved qualifications and preferences.
3. The student changes their information and submits the changes.
4. The system checks the same profile rules used during creation.
5. The system saves and displays the updated profile.
6. The student can view recommendations through UC6 using the updated information.

Extensions
- 2a. The saved profile cannot be loaded: The system explains the problem and offers another attempt; it does not present an empty profile as the saved one.
- 3a. The student cancels: The previously saved profile remains unchanged.
- 4a. Updated information is invalid: The system explains what needs correction and retains the edits. The previous saved version remains unchanged until valid changes are successfully saved.
- 5a. Saving fails: The system reports the failure, retains the edits for retrying, and preserves the previous saved profile.

### Use Case 6: View Personalized Internship Recommendations

Lead: Lingnan Meng

MVP: Yes; main use case for this feature

Primary actor: Student

Supporting actor: Greenhouse job-posting service

Preconditions: The student has a saved profile that meets the profile requirements.

Trigger: The student opens personalized recommendations, including when continuing from profile creation.

Success outcome: The student sees suggestions based on the latest saved profile, with matching reasons and application links, without entering a manual search query.

Main success scenario
1. The student requests to view personalized recommendations.
2. The system obtains the latest saved profile.
3. The system obtains job postings from the supported company boards.
4. The system identifies internship postings and applies the student's saved role, location, and work-arrangement preferences.
5. The system identifies distinct profile skills mentioned in the remaining postings and orders postings with at least one skill match by the number of matched skills.
6. The table shows the title, company, location and skill match for each posting. Selecting a row shows the work arrangement, the skills found in the student’s profile, any detected skills missing from it and the application link. A confirmed work-mode match is labelled **matches your preference**.
7. Skill match is the number of distinct matched skills divided by the total matched and missing skills detected for that posting. Profile entries can include custom skills. The app uses a built-in vocabulary to identify possible gaps.

Extensions
- 2a. The profile cannot be loaded: The system explains the problem and offers a retry. It does not label generic results as personalized recommendations.
- 3a. All job sources fail: The system explains that recommendations are unavailable and allows a retry. It does not treat a retrieval failure as proof that there are no suitable jobs.
- 3b. Only some company boards fail: The system continues with available postings and identifies that the results are incomplete.
- 4a. When the work arrangement is unclear, the posting remains eligible under a work-mode preference. Its details say **Not specified. Check the job posting.**
- 5a. No postings match: The system explains that no matches were found and offers the option to update the profile or preferences.

Limits: Suggestions indicate keyword relevance, not verified eligibility. Unspecified requirements stay unknown. An empty result is a valid result. The MVP does not automatically submit applications.

### Use Case 7: Add an Internship Posting to the Shortlist

Owner: Rui Zhou

MVP: Yes

Primary actor: User

Preconditions:
- The application is running.
- The user has a saved profile and has selected a posting in Finder or Recommendations.

Trigger: The user clicks the “Save to Shortlist” button for the currently displayed internship posting.

Success outcome: 
- The selected internship posting is saved to the user's shortlist and remains available for retrieval in future 
sessions.

Main Success Scenario: 
1. The user requests to add the currently displayed internship posting to the shortlist.
2. The system identifies the currently displayed internship posting.
3. The system checks whether the internship posting is already in the user's shortlist.
4. The system adds the internship posting to the user's shortlist.
5. The system saves the updated shortlist.
6. The system confirms that the internship posting was successfully added.
7. The user can later view the saved internship posting from the Shortlist tab.

Extensions:

3a. The internship posting is already in the shortlist.
- The system does not add a duplicate internship posting.
- The system informs the user that the internship posting has already been saved.

4a. The internship posting can no longer be saved or does not exist.
- The system does not modify the shortlist.
- The system informs the user that the posting could not be added.

5a. The shortlist cannot be saved because of a system or data-storage error.
- The system informs the user that the internship posting could not be saved.
- The user's existing shortlist remains unchanged.

### Use Case 8: View Shortlist

Owner: Rui Zhou

MVP: Yes, supporting functionality for UC7 (add to shortlist)

Primary actor: User

Preconditions:
- The application is running. 
- The user has a saved profile.

Trigger: The user opens the Shortlist tab.

Success outcome:
- The system displays the internship postings saved to the user's shortlist, including postings saved in previous
sessions.

Main Success Scenario:
1. The user selects the Shortlist tab to view their saved internship postings.
2. The system identifies the user through their saved profile. 
3. The system retrieves the internship postings saved to the user's shortlist. 
4. The system displays the saved postings, including their titles, companies, locations, and application links. 
5. The user can select a saved posting to review its information and open its application page.

Extensions:

2a. The user does not have a saved profile. 
- The system informs the user that a profile must be created before accessing the shortlist.

3a. The shortlist cannot be retrieved because of a system or data-storage error. 
- The system informs the user that the shortlist could not be loaded. 
- The system does not incorrectly display the shortlist as empty.

4a. The user's shortlist is empty. 
- The system displays a message indicating that no internship postings have been saved. 
- The user can return to Finder to search for internships to save.

5a. The application page cannot be opened. 
- The system informs the user that the application page could not be opened. 
- The saved posting remains in the shortlist.

### Use Case 9: Remove an Internship Posting from the Shortlist

Owner: Rui Zhou

MVP: No

Primary actor: User

Preconditions:
- The application is running. 
- The user has a saved profile. 
- The user is viewing their shortlist.

Trigger: The user selects an internship posting in the Shortlist tab and clicks the "Remove from Shortlist" button.

Success outcome:
- The selected internship posting is removed from the user's shortlist. 
- The removal is saved persistently, so the posting does not reappear in future sessions. 
- The Shortlist tab reflects the updated shortlist.

Main Success Scenario:
1. The user selects an internship posting from their shortlist. 
2. The user requests to remove the selected posting. 
3. The system identifies the user and the selected internship posting. 
4. The system checks whether the posting exists in the user's shortlist. 
5. The system removes the posting from the user's shortlist. 
6. The system saves the updated shortlist. 
7. The system confirms that the posting was successfully removed. 
8. The system updates the Shortlist tab to display the remaining saved postings.

Extensions:

2a. No internship posting is selected.
- The "Remove from Shortlist" button remains disabled.
- The shortlist remains unchanged.

3a. The user does not have a saved profile. 
- The system informs the user that a profile is required. 
- No shortlist is modified.

4a. The selected posting is no longer in the shortlist.
- The system informs the user that the posting could not be found. 
- The shortlist remains unchanged.

6a. The shortlist cannot be updated because of a system or data-storage error.
- The system informs the user that the posting could not be removed. 
- The previously saved shortlist remains unchanged.

---
## Minimal Viable Product (MVP)

| Team member | MVP responsibility | Earlier IDs in PRs and diagrams |
| --- | --- | --- |
| Emily Kim | UC1 Import Resume. UC2 Create Resume is an implemented extension. | Import UC2, Create UC3 |
| Yuheng Liu | UC3 Search Internship Opportunities | Search UC4 |
| Lingnan Meng | UC6 View Personalized Internship Recommendations, supported by UC4 Create Profile and UC5 Update Profile | Recommendations UC7, Create UC5, Update UC6 |
| Jerry (Rui) Zhou | UC7 Add to Shortlist and UC8 View Shortlist. UC9 Remove from Shortlist is an implemented extension. | Add UC8, View UC11, Remove UC12 |
| Austin Wu | MVP use-case lead still to be confirmed by the team. | — |

## Entities

| Entity | Data it owns | Operations used by the app |
| --- | --- | --- |
| [JobPosting](src/main/java/entity/JobPosting.java) | Source, board token, external ID, job title, company, location, description, work arrangement and application URL | `getStableId()` identifies a posting across search, recommendations and the shortlist. `getApplicationUrl()` supplies the employer link. |
| [User](src/main/java/entity/User.java) | User ID, name and email | `getUserId()` associates a local profile with its saved postings and résumés. |
| [QualificationProfile](src/main/java/entity/QualificationProfile.java) | Owner, program, optional graduation year, skills, preferred roles, locations and work arrangement | Construction validates the profile and deduplicates entries. The matcher reads `getSkills()` and the preference getters. |
| [Resume](src/main/java/entity/Resume.java) | Version ID, owner, name, creation or import date and PDF bytes | `getId()` identifies the saved version. `getPdf()` returns a copy for viewing or storage. |
| [Shortlist](src/main/java/entity/Shortlist.java) | Owner ID and saved posting snapshots | `containsPosting()` checks the stable posting ID. `addPosting()` and `removePosting()` update the collection. |

Saving a posting to the shortlist records the student's interest. Application status, priority and deadlines are planned features (Story 3).

## API Usage
| Finder tab | Where listings come from | How the search works |
| --- | --- | --- |
| **Company boards** | The public Greenhouse boards selected by the student | Finder checks every keyword against the title and description. One- and two-character alphanumeric keywords match whole words. Searching for `AI` also finds `GenAI` and `artificial intelligence`. The optional location matches part of the displayed location. Both searches ignore case. |
| **Jooble Canada** | Employers indexed by Jooble in Canada | Jooble searches by job keywords, employer name, or location. Finder checks the employer name on returned listings when a company is specified. |

### Greenhouse Job Board API

Finder loads its [directory of 500 employers](src/main/resources/boards.properties) and asks Greenhouse for current openings. Selecting a company requests one board. Searching by keywords or location with the Company field empty checks up to four boards concurrently. Successful responses are cached for 15 minutes and shared with Recommendations. Failed boards can be retried on a later search. Profile recommendations also check all configured boards. Setting the location to Canada filters the returned postings by their location text.

The directory prioritizes employers with evidence of Canadian internships, or both Canadian hiring and internship hiring. Additional international employers had an internship or co-op title on their public board when checked on November 30, 2026. Openings and locations change over time.

Candidates came from [Simplify internships](https://github.com/SimplifyJobs/Summer2027-Internships), [Simplify early-career listings](https://github.com/SimplifyJobs/New-Grad-Positions), [Canadian internship listings](https://github.com/Francklin9999/canada-internship), [Deriverge’s Canadian employers](https://deriverge.com/tools/companies-using-greenhouse/canada/), the [StoreSignal ATS job boards directory](https://github.com/storesignalhq/ats-job-boards) ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), and [Headcount Labs’ internship snapshot](https://huggingface.co/datasets/HeadcountLabs/internships) ([ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/)). Board identifiers were selected, checked against Greenhouse, deduplicated and mapped to employer display names.

Finder requests `GET https://boards-api.greenhouse.io/v1/boards/{board_token}/jobs?content=true`. The response includes the full description in `content` and the original posting URL in `absolute_url`. [Greenhouse Job Board API](https://docs.greenhouse.io/job-board.html#list-jobs)

For work mode, Greenhouse first checks the location label. When it contains no standalone arrangement, the app examines the title, location and, if necessary, description. Jooble uses the title, location and snippet.

If an employer lists only a work arrangement such as `In-Office`, Finder checks the posting's location metadata for the city. For onsite and hybrid roles it can also use the attached offices' locations. When a city is available, the result shows both, for example `London, UK (In-Office)`.

### Jooble REST API

Finder sends one POST per requested page to `https://ca.jooble.org/api/{key}`. For example, with Keywords `software`, Company `Amazon`, and Location `Toronto`, Finder sends the following first-page request.

```json
{"keywords": "software", "location": "Toronto", "companysearch": false, "page": 1}
```

When job keywords are present, Finder sends them with `companysearch: false`. In this example it then keeps internships whose employer name contains `Amazon`, ignoring case. With only a company (or a company and a location), Finder sends the company name as `keywords` with `companysearch: true`. With only a location, Finder sends an empty `keywords` string. A blank location defaults to `Canada` after input validation. Finder uses Jooble’s `snippet` for the description and `link` for the listing URL. [Jooble REST API](https://help.jooble.org/en/support/solutions/articles/60001448238-rest-api-documentation)

A live check on November 30, 2026 confirmed that Jooble Canada accepts both an employer-name search for Tenstorrent and a Toronto search with an empty keyword string.

**Search** starts at page 1, even if the fields are unchanged. Finder reads pages in order and skips duplicate posting IDs until it has 10 matching internships or runs out of results. The final batch can contain fewer than 10.

**Load more** shows matches already fetched but not yet displayed. If it can fill the batch from those matches, it makes no API request. Otherwise it continues from the next unread page, making one request per additional page. Finder disables **Load more** once it reaches the end and has shown every match. Editing Keywords, Company, or Location clears the displayed results.

---

## Design Diagrams

`app.Main` assembles the Swing views, controllers, interactors, presenters and data adapters. The use cases depend on interfaces for retrieval, storage and presentation. HTTP calls, JSON files and Swing components live outside the use-case layer.

| Design choice | Where to see it in the program |
| --- | --- |
| Dependency Inversion | [RecommendationInteractor](src/main/java/use_case/recommendation/RecommendationInteractor.java) receives its profile repository, job source, matcher and output boundary. The same use case runs against live boards or the bundled demo. |
| Strategy and Open/Closed Principle | [InternshipMatcher](src/main/java/use_case/recommendation/InternshipMatcher.java) defines how to rank postings. [KeywordInternshipMatcher](src/main/java/use_case/recommendation/KeywordInternshipMatcher.java) supplies today’s rules. A different ranking strategy can be passed to the interactor. |
| Decorator | [SearchResultPostingOutputDecorator](src/main/java/interface_adapter/add_to_shortlist/SearchResultPostingOutputDecorator.java) remembers the original postings and forwards Finder results to its presenter. This lets the shortlist save the selected posting with its full details. [Recommendations uses the same approach](src/main/java/interface_adapter/add_to_shortlist/RecommendationPostingOutputDecorator.java). |

The résumé list passes `Resume` entities through [ViewResumeOutputData](src/main/java/use_case/resume/view_resume/ViewResumeOutputData.java) into [SavedResumeView](src/main/java/view/SavedResumeView.java). This couples the Swing list to the domain representation, including its PDF bytes.

The linked UML retains the original use-case numbering. Select a diagram to see the classes and calls for that workflow.

| Workflow | Class diagrams | Sequence diagrams |
| --- | --- | --- |
| Finder | [Search boundaries](docs/design/finder-uml/finder-classes.svg) · [Job sources](docs/design/finder-uml/finder-sources.svg) | [Greenhouse search](docs/design/finder-uml/greenhouse-search.svg) · [Jooble pagination](docs/design/finder-uml/jooble-pagination.svg) · [Save a Finder result](docs/design/finder-uml/finder-shortlist.svg) |
| Create and update a profile | [Create](profile-uml/svg/03_createprofile_classes.svg) · [Update](profile-uml/svg/04_updateprofile_classes.svg) | [Create](profile-uml/svg/09_create_core.svg) · [Load](profile-uml/svg/10_update_load.svg) · [Save edits](profile-uml/svg/11_update_save.svg) |
| Recommendations | [Matcher and boundaries](profile-uml/svg/05_recommendation_classes.svg) | [Request and display recommendations](profile-uml/svg/12_recommendation_core.svg) |

For résumé import, the student chooses a PDF in the builder. The completion screen appears after the file-backed repository saves the new version.

```mermaid
sequenceDiagram
    participant V as ResumeBuilderView
    participant C as ImportResumeController
    participant I as ImportResumeInteractor
    participant D as FileResumeDataAccess
    participant P as ImportResumePresenter
    V->>C: Import name and PDF
    C->>I: Submit input data
    alt Valid name and PDF header
        I->>D: Save version for owner
        I->>P: Present saved version
    else Invalid input
        I->>P: Present validation error
    end
```

## How to Run
Use **JDK 11** and Maven. Build and launch the app from the directory containing `pom.xml`. The main window has five tabs in this order — **Finder**, **Profile**, **Recommendations**, **Shortlist** and **Resumes**. In live mode, open **Finder** to choose **Company boards** or **Jooble Canada**.

```bash
mvn verify
java -jar target/TeamProject-1.0-SNAPSHOT.jar
```

In IntelliJ, import `pom.xml`, select JDK 11 for the project SDK and Maven runner, and run `app.Main`. On macOS with multiple JDKs, run `export JAVA_HOME="$(/usr/libexec/java_home -v 11)"` in the terminal before building. Check the selected JDK with `mvn -version`.

- **Try a company board.** Open **Company boards**, type `tens` under **Company**, leave **Keywords** empty, and press **Search** to see Tenstorrent’s internships. Add `software` to narrow the results. Choose from the matching names when several companies match. For an unlisted company, **Search on Jooble** carries the keywords, company and location into a new Jooble search. Without a key, **Jooble setup** opens the configuration instructions.
- **Try Jooble Canada.** Set `JOOBLE_API_KEY` in the local environment of the `app.Main` run configuration (or the launching shell), then restart Finder. Jooble opens by default when configured. Try `Tenstorrent` under **Company** with both other fields empty, or try `Toronto` under **Location** alone. Press **Search**. Without a key, the Jooble tab displays setup instructions and **Company boards** remains available.

To try Finder offline, launch it with its bundled fictional listings.

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --demo
```

Try `python` for two sample matches, `java` for one, or `unmatched` for zero.

**Try the saved-data workflow in demo mode**

1. In **Profile**, enter a program and the skills `Java, Python`. Leave preferences empty, save, and open **View recommendations**.
2. Select **Software Engineering Intern** to see a hybrid posting with **2 of 2 (100%)**. Select **Data Science Co-op** to see **1 of 2 (50%)**, with Python matched and SQL missing.
3. Select a posting and choose **Save to Shortlist**. Open **Shortlist** to find it again.
4. In **Resumes → Resume Builder**, use **Import PDF** with a sample PDF or enter a name and choose **Generate Resume**. From the completion screen, choose **Save Resume** to return to the list.
5. Close and reopen the app with the same profile path. Check the profile, shortlist and résumé list to verify that the saved data reloads.

By default, the app stores `profile.json`, `shortlist.json` and `resumes.json` under `~/.intern-finder/`. The résumé store includes the PDF contents. To use separate demo data, launch with `java -Dinternfinder.profile=/path/to/demo/profile.json -jar target/TeamProject-1.0-SNAPSHOT.jar --demo`. The shortlist and résumé files use the same directory as the profile.

To configure company boards, create a properties file containing `boardToken=Company Name`
entries and supply its path:

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --boards /path/to/boards.properties
```

Greenhouse board connectivity can be checked separately from the UI and unit tests:

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --check-api
```

Tests use local HTTP fixtures and can run offline once dependencies are installed. `mvn validate` runs Checkstyle. `mvn verify` also runs JUnit and packages the application. The [Java checks workflow](.github/workflows/java.yml) runs verification on pushes and pull requests. See the [Finder design and verification notes](docs/design/finder.md) and [profile workflow tests](src/test/java/view/ProfileWorkflowTest.java).
