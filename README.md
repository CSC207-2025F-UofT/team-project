# CSC207: Internship Finder and Tracker
## [TUT0301] Group 40 - BA3185
### Team Members
- Emily Kim
- Jerry Zhou
- Austin Wu
- Yuheng Liu
- Lingnan Meng
---
## Project Description
### Domain
The team is building a Java Swing desktop application for finding internships, recording the resume used for each application, and tracking progress and deadlines.

Finder (UC4) searches public Greenhouse boards and Jooble Canada. Students can also create and update a qualification profile (UC5–UC6) and get personalized recommendations from the configured Greenhouse boards (UC7).

---
## User Stories
### User Story 1
As a student, I want to search for internships by keyword, company, or location so that I can find relevant openings and go directly to the application page.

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

### User Story 8
As a user, I want to use AI to analyze my saved résumé against a shortlisted internship posting so that I can identify 
matching and missing skills and receive suggestions to tailor my résumé to the position.

---
## Use Cases
### Use Case 1: View Resume

Owner: Emily Kim

MVP: Yes

Primary actor: A user finding internships

Preconditions: User has a profile

Trigger: The user enters the resume tab

Success outcome: User can look through the resumes they have saved

Main success scenario:
1. User signs in with their profile
2. User clicks on their list of resumes
3. User can scroll through the list of resumes
4. User selects a resume and clicks View PDF, and the system opens it

Extensions:
- 3a. The user has no saved resumes, so the system shows an empty list.
- 4b. The computer can't open PDFs, so the system shows an error message.

### Use Case 2: Import Resume

Owner: Emily Kim

MVP: Yes

Primary actor: A user finding internships

Preconditions: User has a profile

Trigger: The user clicks the import resume button

Success outcome: The imported resume is saved and appears in the user's resume list

Main success scenario:  
1. User signs in with their profile
2. User clicks on their list of resumes
3. User clicks on resume builder
4. User clicks import resume button
5. User selects a PDF; the review screen previews it and suggests the file name as the resume name
6. User edits the name if needed and clicks Save Resume
7. Resume is imported and saved in the list

Extensions:
- 6a. The resume name is empty, so the system shows "Resume name cannot be empty"
- 6b. The file isn't a valid PDF, so the system shows "Invalid PDF file" and nothing is saved
- 6c. Saving fails (for example, another copy of the app is saving), so the system shows the reason and keeps the PDF on the review screen for another try
- 4a. The user cancels the file chooser, so nothing is imported

### Use Case 3: Build resume

Owner: Emily Kim

MVP: No

Primary actor: A user finding internships

Preconditions: User has a profile

Trigger: User clicks the resume builder

Success outcome: A resume is saved on the system

Main success scenario:  
1. User signs in with their profile
2. User clicks on the resume tab
3. User clicks on the resume builder 
4. Program asks for the user's contact details (full name, email, phone, city, LinkedIn or website), a summary, any number of experience entries (job title, company, time period, what they did), education entries (school, degree and major, time period), skills and certifications (name, description, time period). A live preview shows the formatted resume
5. User clicks Generate Resume; the review screen shows the PDF and asks for a resume name (for example "Software Intern - Fall 2026"). Nothing is saved yet
6. User clicks Save Resume, and the resume is saved in the list of resumes

Extensions:
- 4a. The full name is missing, so the system asks the user to fill it in
- 5a. The user clicks Back on the review screen, so they return to the builder with their draft intact and nothing is saved
- 6a. The resume name is empty, so the system shows "Resume name cannot be empty"
- 6b. Saving fails (for example, another copy of the app is saving), so the system shows the reason and keeps the draft on the review screen for another try

### Use Case 4: Search Internship Opportunities
Owner: Yuheng Liu

**MVP.** Search one employer or all 500 boards in the default Greenhouse directory. Students can start reviewing matches while the remaining boards are still being checked.

**Beyond the MVP.** Search employers outside that directory through Jooble Canada and load more matching internships without repeating the search.

Implementation: [Finder architecture and verification](docs/design/finder.md).
Shared integration contract: [Job source and Ling compatibility review](docs/design/shared-job-contract.md).

Primary actor: A user looking for internship opportunities.

#### MVP: Search configured company boards

**Supporting actor.** Greenhouse Job Board API.

**Preconditions.** Finder is open and has an internet connection. **Company boards** works without credentials.

**Trigger.** The student presses **Search** or Enter after entering search criteria.

**Success outcome.** The student can review matching internships and open a listing.

**Main success scenario**

1. Open **Company boards**. Choose an employer to search its board, or leave **Company** blank to search the whole directory by keyword or location.
2. Press **Search**. Finder keeps postings whose titles contain an internship indicator such as `intern`, `internship`, or `co-op`. Matching ignores case and respects word boundaries, so `Software Engineering Intern` qualifies and `Internal Tools Engineer` does not.
3. Review the match count and each posting’s title, company, and location. A missing location appears as **Not specified**.
4. Select a row to copy its URL or choose **Open application page** to visit the listing. To keep it for later, choose **Save to Shortlist**, which passes the selected posting to [UC8](#use-case-8-add-an-internship-posting-to-the-shortlist).

**Extensions**

- **Empty search.** Finder asks for at least one of keywords, company, or location before requesting postings.
- **No matches.** A successful search can return zero matching internships. Matches indicate keyword relevance. Students review the posting for eligibility.
- **Greenhouse directory search.** The progress indicator shows how many boards Finder has checked, including boards with no matches.
- **Greenhouse board unavailable.** If some requested boards fail, Finder displays matches from the others and identifies the unavailable boards. If all fail, it displays an error.
- **Browser fails to open.** The selected listing URL remains available to copy.

**Failure guarantee.** A failed search preserves saved jobs, resumes, and application records.

**Time to first result.** On December 3, 2026, we ran each version once from a fresh start, searching the same 500 boards for `AI`. The sequential version showed the first match after 69.645 s. With up to four boards fetched at a time and results displayed as they arrived, the first match appeared after 0.277 s and the search finished in 29.345 s. Both runs returned 1,225 matches. [Benchmark setup and results](docs/design/finder.md#greenhouse-directory-timing-2026-12-03)

#### Beyond the MVP: Search outside the company directory

Students can also find internships at employers outside the configured Greenhouse directory through **Jooble Canada**. Live searches require a Canada-issued `JOOBLE_API_KEY`.

1. Open **Jooble Canada** and enter at least one keyword, company, or location, then press **Search**. If a company is missing from **Company boards**, choose **Search on Jooble** to run the search with the same criteria. Without a key, **Jooble setup** opens the setup instructions.
2. Review up to 10 distinct matching internships. **Load more** shows up to 10 additional matches, using any already fetched before requesting another page. A posting that appears on several pages is shown once.
3. Choose **Open application page** to visit the selected listing. The **Source** link opens Jooble’s homepage.

**If a page fails to load.** An initial request failure displays an error. If a later page fails, the displayed results stay visible and **Load more** retries that page.

### Use Case 5: Create a Qualification Profile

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
6. The system offers personalized suggestions through UC7 without requiring a separate search query.

Extensions
- 3a. The student cancels before submission: No profile is created.
- 4a. The program or skills are missing, or the graduation year is invalid: The system identifies the affected information and preserves the entered values. The student corrects them and returns to step 3.
- 5a. Saving fails: The system explains that the profile was not saved and retains the entered values for another attempt.
- 6a. Recommendations are unavailable: The created profile remains saved. UC7 handles the recommendation failure.

### Use Case 6: Update a Qualification Profile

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
6. The student can view recommendations through UC7 using the updated information.

Extensions
- 2a. The saved profile cannot be loaded: The system explains the problem and offers another attempt; it does not present an empty profile as the saved one.
- 3a. The student cancels: The previously saved profile remains unchanged.
- 4a. Updated information is invalid: The system explains what needs correction and retains the edits. The previous saved version remains unchanged until valid changes are successfully saved.
- 5a. Saving fails: The system reports the failure, retains the edits for retrying, and preserves the previous saved profile.

### Use Case 7: View Personalized Internship Recommendations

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
6. The system displays each suggestion's title, company, location, work-arrangement information, matched skills, and application link.

Extensions
- 2a. The profile cannot be loaded: The system explains the problem and offers a retry. It does not label generic results as personalized recommendations.
- 3a. All job sources fail: The system explains that recommendations are unavailable and allows a retry. It does not treat a retrieval failure as proof that there are no suitable jobs.
- 3b. Only some company boards fail: The system continues with available postings and identifies that the results are incomplete.
- 4a. A work arrangement is unclear: The system marks it UNKNOWN and keeps it available for review with that label.
- 5a. No postings match: The system explains that no matches were found and offers the option to update the profile or preferences.

Limits: Suggestions indicate keyword relevance, not verified eligibility. Unspecified requirements stay unknown. An empty result is a valid result. The MVP does not automatically submit applications.

### Use Case 8: Add an Internship Posting to the Shortlist

Owner: Rui Zhou

MVP: Yes

Primary actor: User

Preconditions:
- The application is running.
- The user is viewing the job display page for a specific job.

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

### Use Case 9: Delete Resume
Owner: Emily Kim

MVP: Yes

Primary actor: A user finding internships

Preconditions: User has a profile and have a resume saved.

Trigger: The user clicks on the delete resume button

Success outcome: The saved resume is deleted completely from the system and disappears from the resume list

Main success scenario:
1. User signs in with their profile
2. User clicks on their list of resumes
3. User clicks on a resume
4. User clicks delete resume and confirms
5. Resume is deleted from the system

Extensions:
- 4a. The user clicks Cancel or No in the confirmation dialog, so the resume is not deleted

### Use Case 11: View Shortlist

Owner: Rui Zhou

MVP: Yes, supporting functionality for UC8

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

### Use Case 12: Remove an Internship Posting from the Shortlist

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

### Use Case 13: AI Resume Tailoring for a Shortlisted Internship

Owner: Rui Zhou

MVP: No, additional functionality extending UC8 and UC11

Primary actor: User

Supporting actor: OpenAI API

Preconditions:
- The application is running.
- The user has a saved profile.
- The user has at least one internship posting in their shortlist.
- The user has at least one saved resume in PDF format.
- The OpenAI API is configured and available.

Trigger: The user selects an internship posting in the Shortlist tab and clicks the "Tailor Resume" button.

Success outcome:
- The system analyzes the selected resume against the internship posting's description.
- The system displays skills from the resume that match the internship requirements.
- The system identifies relevant skills that are missing from the resume.
- The system provides suggested improvements to existing resume text, along with explanations.
- The user can copy the suggested improvements.
- The original resume PDF remains unchanged.

Main Success Scenario:
1. The user opens the Shortlist tab.
2. The user selects an internship posting from their shortlist.
3. The user clicks the "Tailor Resume" button.
4. The system retrieves the user's saved resumes and asks for consent to send resume text and the internship description to OpenAI.
5. The user provides consent and selects a saved resume.
6. The user clicks the "Analyze Resume" button.
7. The system identifies the user and verifies that the selected internship belongs to their shortlist and that the selected resume belongs to them.
8. The system extracts text from the saved PDF resume.
9. The system sends the extracted resume text and internship description to the OpenAI API for analysis.
10. The system receives the analysis and identifies matched skills, missing skills, and suggested resume improvements.
11. The system displays the analysis results, including the original text, suggested text, and explanation for each improvement.
12. The user reviews the suggestions and may copy them for use in their resume.

Extensions:

2a. No internship posting is selected.
- The "Tailor Resume" button remains disabled.
- No analysis is performed.

4a. The user has no saved resumes.
- The system informs the user that they must save or upload a resume first.
- No analysis is performed.

5a. The user declines consent.
- The tailoring window does not open.
- No resume information is transmitted to OpenAI.

7a. The selected internship or resume does not belong to the user.
- The system rejects the analysis request.
- No resume text is sent to OpenAI.

8a. The PDF cannot be processed or contains no extractable text.
- The system reports that the resume could not be analyzed.
- The original PDF remains unchanged.

9a. The OpenAI API is unavailable, incorrectly configured, or returns an error.
- The system displays an error message.
- The user may retry the analysis.
- No resume modifications are made.

10a. The AI produces no applicable suggestions.
- The system displays any available analysis results without inventing resume content.

Additional Notes:
- AI-generated suggestions are recommendations only and must be reviewed by the user.
- The system does not automatically modify or overwrite the original PDF.
- The user can copy suggested text, but applying changes is outside the scope of UC13.
- API requests are performed asynchronously to keep the Swing interface responsive.
- The implementation follows Clean Architecture, separating the Swing view, interface adapters, use-case interactor, 
and external API/data-access services.

---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
|Emily Kim| Use Case 1: View Resume; Use Case 2: Import Resume; Use case 9: Delete Resume|
|Jerry Zhou| Use Case 8: Add an Internship Posting to the Shortlist, Use Case 11: View Shortlist|
|Austin Wu|          |
|Lingnan Meng| UC7 View personalized internship recommendations, supported by UC5 Create profile and UC6 Update profile |
|Yuheng Liu| UC4: Search internships on the configured Greenhouse company boards |
---
## Entities
- **`JobPosting`** is the shared snapshot of a listing. It holds the title, employer, location, description text, and application URL. `getWorkArrangement()` returns `REMOTE`, `HYBRID`, `ONSITE`, or `UNKNOWN` (the default). `getStableId()` combines the source, board, and external posting ID so Finder can skip a posting it has already shown.
- **`User`** represents a student and has fields for their user ID, name, and email.
- **`Resume`** represents one version of a student's resume, identified by an ID and described by a name and date.
- **`QualificationProfile`** stores the student’s program, expected graduation year, skills, and internship preferences for UC5–UC7. [Profile design](docs/design/profile.md)
- **`Shortlist`** represents a user's collection of saved internship postings for UC8, UC11, and UC12. It stores the user's ID and a list of `JobPosting` objects. It supports adding, removing, checking for duplicates, and retrieving saved postings using their stable IDs.

A `JobPosting` can appear in many searches. A `Shortlist` belongs to one user and stores postings they may apply to later. Finder passes the selected posting’s stable ID to UC8 when the student chooses **Save to Shortlist**.

---
## API Usage
| Finder tab | Where listings come from | How the search works |
| --- | --- | --- |
| **Company boards** | One employer’s public Greenhouse board or the full configured directory | Each keyword must appear in the title or description. One- and two-character alphanumeric keywords match whole words. Searching for `AI` also finds `GenAI` and `artificial intelligence`. Location matches any part of the displayed location. Both filters ignore case. |
| **Jooble Canada** | Employers indexed by Jooble in Canada | Jooble searches by job keywords, employer name, or location. Finder checks the employer name on returned listings when a company is specified. |

### OpenAI API — UC13 AI Resume Tailoring

UC13 uses the OpenAI Responses API to analyze a saved PDF resume against a shortlisted internship posting.

The feature requires an OpenAI API key with available credits. Configure the `OPENAI_API_KEY` environment variable in the terminal or IntelliJ run configuration before launching the application.

To use the feature:
1. Save an internship posting to the Shortlist.
2. Upload or create a resume in the Resumes tab.
3. Open the Shortlist tab and select an internship.
4. Click "Tailor Resume" and accept the privacy notice.
5. Select a saved resume and click "Analyze Resume".
6. Review the matched skills, missing skills, and suggested improvements.

The application sends extracted resume text and the internship description to OpenAI for analysis. Suggestions can be copied, but the original PDF is not modified.

API requests run asynchronously to keep the Swing interface responsive. The application handles missing credentials, unavailable services, and invalid resume content.

### Greenhouse Job Board API

Finder uses a [default directory of 500 employers](src/main/resources/boards.properties). Selecting a company checks one board. Leaving **Company** blank checks the directory with up to four board requests at a time. Finder and Profile Recommendations share a 15-minute cache of successful board responses. A student can change search criteria or open recommendations while those boards are fresh without downloading the same postings again. An unavailable board is retried on the next search that includes it.

The directory prioritizes employers with evidence of Canadian internships, or both Canadian hiring and internship hiring. Additional international employers had an internship or co-op title on their public board when checked on November 30, 2026. Openings and locations change over time.

Candidates came from [Simplify internships](https://github.com/SimplifyJobs/Summer2027-Internships), [Simplify early-career listings](https://github.com/SimplifyJobs/New-Grad-Positions), [Canadian internship listings](https://github.com/Francklin9999/canada-internship), [Deriverge’s Canadian employers](https://deriverge.com/tools/companies-using-greenhouse/canada/), the [StoreSignal ATS job boards directory](https://github.com/storesignalhq/ats-job-boards) ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), and [Headcount Labs’ internship snapshot](https://huggingface.co/datasets/HeadcountLabs/internships) ([ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/)). Board identifiers were selected, checked against Greenhouse, deduplicated and mapped to employer display names.

Finder requests `GET https://boards-api.greenhouse.io/v1/boards/{board_token}/jobs?content=true`. The response includes the full description in `content` and the original posting URL in `absolute_url`. [Greenhouse Job Board API](https://docs.greenhouse.io/job-board.html#list-jobs)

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

### Finder — Class Diagrams

![UC4 Finder search boundaries, controller, presenter, and view model](docs/design/finder-uml/finder-classes.svg)

![UC4 Greenhouse and Jooble search sources, pagination, and the shared JobPosting entity](docs/design/finder-uml/finder-sources.svg)

### Finder — Sequence Diagrams

![UC4 MVP — Search Greenhouse company boards and display progress as boards finish](docs/design/finder-uml/greenhouse-search.svg)

![UC4 beyond the MVP — Search Jooble and load more internships from the same search](docs/design/finder-uml/jooble-pagination.svg)

![UC4 to UC8 — Display search results and pass the selected posting to the shortlist](docs/design/finder-uml/finder-shortlist.svg)

### Profile — Class Diagrams

![UC5 Create Profile class diagram](profile-uml/svg/03_createprofile_classes.svg)

![UC6 Update Profile class diagram](profile-uml/svg/04_updateprofile_classes.svg)

![UC7 Recommendations class diagram](profile-uml/svg/05_recommendation_classes.svg)

### Profile — Sequence Diagrams

![UC5 Create Profile sequence](profile-uml/svg/09_create_core.svg)

![UC6 Load Profile sequence](profile-uml/svg/10_update_load.svg)

![UC6 Save Profile Changes sequence](profile-uml/svg/11_update_save.svg)

![UC7 Recommendations sequence](profile-uml/svg/12_recommendation_core.svg)

### UML Class Diagram

[UC5 and UC6 profile persistence](docs/design/profile.md#class-diagram-for-profile-persistence)

### Sequence Diagrams

[UC7 personalized recommendations](docs/design/profile.md#sequence-diagram-for-recommendations)

### Resume — Class Diagrams

![UC2 Import Resume class diagram](resume-uml/svg/01_import_resume_classes.svg)

![UC3 Create Resume class diagram](resume-uml/svg/02_create_resume_classes.svg)

![View Saved Resumes class diagram](resume-uml/svg/03_view_resume_classes.svg)

![Delete Resume class diagram](resume-uml/svg/04_delete_resume_classes.svg)

### Resume — Sequence Diagrams

![UC2 Import Resume sequence](resume-uml/svg/05_import_resume_sequence.svg)

![UC3 Create Resume sequence](resume-uml/svg/06_create_resume_sequence.svg)

![View Saved Resumes sequence](resume-uml/svg/07_view_resume_sequence.svg)

![Delete Resume sequence](resume-uml/svg/08_delete_resume_sequence.svg)

---

## How to Run
Use **JDK 11** and Maven. Build and launch the app from the directory containing `pom.xml`.
It opens with five tabs: **Finder**, **Profile**, **Recommendations**, **Shortlist**, and **Resumes**.
To search live listings, open **Finder** and choose **Company boards** or **Jooble Canada**.

```bash
mvn verify
java -jar target/TeamProject-1.0-SNAPSHOT.jar
```

In IntelliJ, import `pom.xml`, select JDK 11 for the project SDK and Maven runner, and run `app.Main`. On macOS with multiple JDKs, run `export JAVA_HOME="$(/usr/libexec/java_home -v 11)"` in the terminal before building. Check the selected JDK with `mvn -version`.

- **Try a company board.** Open **Company boards**, type `tens` in **Company**, choose **Tenstorrent**, and press **Search** to check its current openings. To search across employers instead, clear **Company**, enter `software` in **Keywords**, and press **Search** again. The number of live matches can change.
- **Try Jooble Canada.** Set `JOOBLE_API_KEY` in the local environment of the `app.Main` run configuration (or the launching shell), then restart Finder. Jooble opens by default when configured. Try `Tenstorrent` under **Company** with both other fields empty, or try `Toronto` under **Location** alone. Press **Search**. Without a key, the Jooble tab displays setup instructions and **Company boards** remains available.

To try Finder offline, launch it with its bundled fictional listings.

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --demo
```

In **Finder**, enter `python` in **Keywords**, leave **Location** blank, and press **Search**. The sample results are **Software Engineering Intern** and **Data Science Co-op**. Replace `python` with `java` and search again. Only **Software Engineering Intern** matches, even though the **Internal Tools Engineer** listing also mentions Java. Try `unmatched` to see the empty result.

For profile-based recommendations, open **Profile**, enter a program and the skills
`Java, Python`, save, and choose **View recommendations**. The sample Software
Engineering Intern matches both skills. Change the saved skills to `SQL` to see
the Data Science Co-op instead. Profiles persist in `~/.intern-finder/profile.json`.
See the [profile demo and architecture](docs/design/profile.md) for details.

To configure company boards, create a properties file containing `boardToken=Company Name`
entries and supply its path:

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --boards /path/to/boards.properties
```

Greenhouse board connectivity can be checked separately from the UI and unit tests:

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --check-api
```

Tests use local HTTP fixtures and run without an internet connection once dependencies
are installed. `mvn validate` runs Checkstyle; `mvn verify` also tests and packages.
`mvn spotless:apply` applies the course Google formatter (run it with JDK 11).
See the [Finder design](docs/design/finder.md) for CA boundaries and acceptance coverage.
---