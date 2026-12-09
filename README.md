# Linked Out

## Table of Contents

- [Team Information](#team-information)
- [Project Description](#project-description)
- [User Stories](#user-stories)
- [Use Cases](#use-cases)
  - [Use Case 1: Profile](#use-case-1-profile)
  - [Use Case 2: Progress](#use-case-2-progress)
  - [Use Case 3: Create a Journal Entry](#use-case-3-create-a-journal-entry)
  - [Use Case 4: Find a Nearby Side Quest on the Map](#use-case-4-find-a-nearby-side-quest-on-the-map)
  - [Use Case 5: Recommendations Quests](#use-case-5-recommendations-quests)
  - [Use Case 6: Defaults/Adding Quests](#use-case-6-defaultsadding-quests)
- [Minimal Viable Product (MVP)](#minimal-viable-product-mvp)
- [Entities](#entities)
- [API Usage](#api-usage)
- [Design Diagrams](#design-diagrams)
- [How to Run](#how-to-run-complete-later-after-implementation)
- [Notes](#notes)

---

## Team Information

### Team Members

| Name | GitHub | Email | Message for Your Future Self |
|------|--------|-------|------------------------------|
| Pauline Nguyen | [papql (if you see meow has committed thats my laptop name) ](https://github.com/papql) | pauline.nguyen@mail.utoronto.ca | kinda want molly tea |
| Lucy Liu | [NOVAx1216-coder](https://github.com/NOVAx1216-coder) | lucymeichen.liu@mail.utoronto.ca | Locked in and Linked Out! |
| Joon Park | [kdaster](https://github.com/kdaster) | jooner.park@mail.utoronto.ca | |
| Serena Ganbaatar | [serena-gb](https://github.com/serena-gb) | saruul.ganbaatar@mail.utoronto.ca | This too shall pass. |
| Isaac Wan | [isaacwan-dev](https://github.com/isaacwan-dev) | isaac.wan@mail.utoronto.ca | We can do this |
| Daniel Park | [dannysauce25](https://github.com/dannysauce25) | daniell.park@mail.utoronto.ca | One quest at a time. |

[Back to top](#linked-out)

---

## Project Description

Turn everyday life into an adventure with Linked Out, a gamified productivity app that encourages users to explore new interests, step outside their comfort zones, and take on exciting side quests! From earning XP and leveling up to capturing memories and tracking accomplishments, Linked Out makes trying new things feel like a game.

### Domain

Side Quest App focused on Productivity & Entertainment

[Back to top](#linked-out)

---

## User Stories

* **User Story 1**: As a user, I want to set up my personal info (username, profile picture) and check out my current level so that I can visually personalize my account page.
* **User Story 2**: As a user, I want to start side quests, then complete, cancel, or star them right from my home page and see my finished quests in a history, earning XP when I complete one, so that I can track my progress and feel accomplished as it grows.
* **User Story 3**: As user, I want to save a written reflection and/or an optional photo for a side quest so that I can revisit what I did and remember what I learned or enjoyed at any progress level.
* **User Story 4**: As a user, I want to be able to see nearby side quests.
* **User Story 5**: As a user, I want to receive a list of recommended side quests so that I can choose side quests I am interested in.
* **User Story 6**: As a user, I want to be able to log a side quest I completed as an entry in the app so I can complete it later, as well as browse a collection of default side quests to complete.

[Back to top](#linked-out)

---

## Use Cases

### Use Case 1: Profile

**Lead:** Lucy

Accounts are saved in `src/main/resources/database/users.csv` with username, password, Exp, profilePicturePath, so a user's name, Exp, and profle picture survive even when the app is closed or restarted. Level is calculated based on the user's Exp (300 Exp per level).

#### 1.1 Sign Up

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**
1. User opens the app, which starts on the setup page. Click on the bottom link to go to the Sign up page.
2. For the first time, User should enter a username and a password in the Sign up page.
3. System checks that neither the username is blank or taken nor the password is empty.
4. System creates the account with 40 EXP and null profle picture, and saves it to users.csv.
5. System switches to the Login page with the username already flled in and shows an account created message.

**Alternative flows:**
1. Username is blank: "Please input a valid username."
2. Username already exsits: "Username already exists! Please Login."
3. Password is blank: "Please input a valid password."

</details>

#### 1.2 Log In

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**
1. User enters their username and password on the Login page and clicks the Log In button.
2. System checks that both the username and password are valid, also ensures this account exists and the password matches.
3. System remembers the user as the current user and directs to the Homepage.
4. The profile card at the top of Home loads the user's profle.

**Alternative flows:**
1. Username is blank: "Please input a valid username."
2. Password is blank: "Please input a valid password.
3. No matching username: "Username does notexists! Please Sign up."
4. Password is incorrect: "Incorrect password. Please tryagain.

</details>

#### 1.3 View Profile Page

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**
1. User logs in successfully, and the app switches to the logged-in view.
2. System loads the current user's username, profle picture, Exp, and level.
3. The profile card at the top of Homepage replaces its placeholders with the actual data (user's username, level, EXP bar, and their profle picture).

**Alternative flows:**
1. No user is logged in: "Please log in frst."
2. The user has no profle picture yet, or the saved picture file isn't jpg. or png.: shows the default picture.

</details>

#### 1.4 Set Profile Picture

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**
1. User clicks the camera icon on the profle card in the Homepage.
2. System opens a file chooser that asks for png. and jpg. images.
3. User picks an image and clicks the Open button.
4. System saves the image's file path to the user's account in users.csv
5. The new picture appears on the profle card right away, and will remain the same when the user logs in next time .

**Alternative flows:**
1. User clicks Cancel in the file chooser: keep the old profile picture.
2. No user is logged in: "Please log in!"
3. No picture was chosen: "Please choose a picture."

</details>

### Use Case 2: Progress

**Lead:** Daniel

Quest progress is saved per user in `~/.linkedout/user-quests.csv`, and stars in `~/.linkedout/starred-quests.csv`, so both survive restarting the app. A quest a user hasn't started yet has no progress record ("Not Started"); after that it is In Progress, then Completed or Cancelled.

#### 2.1 Accept Quest

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**

1. User clicks "Start Quest" on a quest: on a map pin's card, a recommended quest on the Home page, or the recommendations page.
2. System checks the quest exists and the user isn't already doing it and hasn't completed it.
3. System saves the quest as In Progress for this user, with the current time as its start time.
4. System shows "Quest started: (quest name)" and the quest appears under Current Quests on the Home page.

**Alternative flows:**

* The user is already doing this quest: system shows "You're already doing this quest."
* The user has already completed this quest: system shows "You've already completed this quest."
* The quest no longer exists: system shows "This quest no longer exists."
* A cancelled quest can be started again; the new attempt replaces the cancelled one.

</details>

#### 2.2 Complete Quest

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**

1. User clicks "Complete Quest" on one of their Current Quests on the Home page.
2. System checks the quest is in progress, at least 10 minutes have passed since it was started, and the user has completed fewer than 5 quests today.
3. System marks the quest Completed and adds its EXP to the user.
4. System shows "Quest complete! +40 EXP" (and "Level up!" if the user's level went up), and the quest moves from Current Quests to the History page.
5. System asks "Would you like to write a journal entry for this quest?"; "Yes" opens the Journal ([Use Case 3](#use-case-3-create-a-journal-entry)).

**Alternative flows:**

* Less than 10 minutes since starting: system shows "Too soon! Wait N more minutes before completing."
* 5 quests already completed today: system shows "You've hit today's limit of 5 quests. Come back tomorrow!"
* The quest is not in progress (already completed or cancelled): system shows an error.
* The quest no longer exists: system shows "This quest no longer exists."

In every alternative flow, nothing is saved and no EXP is given. The 10-minute and 5-per-day rules stop users from farming EXP.

</details>

#### 2.3 Cancel Quest

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**

1. User clicks "Cancel Quest" on one of their Current Quests on the Home page.
2. System asks "Cancel (quest name)? You won't get EXP for it." and the user clicks Yes.
3. System marks the quest Cancelled, shows "Quest cancelled. No EXP this time.", and the quest moves from Current Quests to the Cancelled list on the History page.

**Alternative flows:**

* The quest is not in progress: system shows an error.
* The user clicks No at step 2: nothing changes.

</details>

#### 2.4 View Progress

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**

1. User opens the Home page (it reloads every time it is shown and after Use Cases [2.1](#21-accept-quest) to [2.3](#23-cancel-quest)).
2. System shows the user's In Progress quests under Current Quests.
3. User opens the History tab.
4. System shows a summary ("2 quests completed · 60 EXP earned"), then the user's Completed and Cancelled quests, newest first, each with its EXP and date.

**Alternative flows:**

* The user has no quests in progress: Home shows "There are no current quests yet."
* The user has no completed or cancelled quests: History shows "Completed quests will show up here." and "No cancelled quests."
* A quest was deleted from the catalogue: its row is skipped.
* Nobody is logged in: progress is kept for a guest user.

</details>

#### 2.5 Star Quest

<details>
<summary>Main flow and alternative flows</summary>

**Main flow:**

1. User clicks the heart on a recommended quest (Home page or recommendations page).
2. System saves the star (or removes it, if the heart is turned off) for this user only.
3. The recommendations page shows each heart filled in for the quests this user has starred.

**Alternative flows:**

* The quest no longer exists: system shows "This quest no longer exists."

Stars are per user, like progress, rather than stored on the shared quest: a star on the shared quest would show up for every user.

</details>

### Use Case 3: Create a Journal Entry

**Lead:** Pauline Nguyen <br>
**Primary actor:** App user <br>
**Goal**: Save a reflection associated with a side quest and reopen it later.  
**MVP scope**: Open a quest's journal editor, write and save a text reflection, and reopen it after restarting the app.

<details>
<summary>Full use case</summary>

**Preconditions:**

1. The user is logged in.
2. At least one quest is listed in the Journal under Completed, In Progress, or Cancelled that they can journal about.

**Trigger:** The user selects **View Entry** for a quest in the Journal.

**Main success scenario**

1. The system opens the journal editor for the selected quest. It displays the quest name and loads the saved entry if one exists. Otherwise, it opens an empty editor.
2. The user writes or revises a reflection.
3. The user clicks the back arrow. The system asks whether to save the changes.
4. The user selects **Save**.
5. The system saves the entry locally using the quest ID and returns the user to the Journal list.
6. The user can select **View Entry** again to see the saved reflection, including after restarting the app.

**Alternative flows and exceptions**

- **1a. The saved entry cannot be read.** The system displays an error and keeps the user on the Journal list.
- **3a. The user made no changes.** The system returns directly to the Journal list.
- **4a. The user selects “Don't Save.”** The system discards the unsaved changes and returns to the Journal list.
- **5a. The save fails.** The system displays an error and keeps the draft open so the user can retry.

**Success postcondition** — One entry is stored locally for the selected quest. Saving a revision replaces that quest's previous entry.

**Failure postcondition** — If the entry cannot be opened or saved, no new version is committed.

**Implemented beyond the text MVP**

- **Insert Photo** lets the user choose one image from disk and preview it in the editor. A readable image is saved with the reflection. An unreadable image produces an error and leaves the draft open.
- **Spell Check** checks the draft using Canadian English and displays suggested replacements. The user can apply a suggestion or keep their wording. If the check fails, the user can still save the draft.

</details>

### Use Case 4: Find a Nearby Side Quest on the Map

**Lead:** Serena Ganbaatar <br>
**Primary actor:** App user <br>
**Goal:** See which side quests are near the user and open one of them from the map.

<details>
<summary>Full use case</summary>

**Preconditions:**

1. The user is logged in.
2. The system has a location for the user. In the MVP this is a fixed default (U of T St. George campus).

**Trigger:** The user opens the Map page.

**Main success scenario:**

1. The system reads the user's location and the current search radius (2 km the first time).
2. The system loads the side quests that have a location and keeps the ones inside the radius.
3. The system displays a map centred on the user, with a "you are here" marker and one pin for each nearby quest.
4. The user selects a pin.
5. The system shows a preview of that quest: title, theme, XP, and distance from the user.
6. The user selects "Open quest".
7. The system opens that quest's page.

**Alternative flows and exceptions:**

* 2a. Quests cannot be loaded: The system displays the map and the "you are here" marker with no pins, and shows an error with a "Retry" option.
* 3a. No quests inside the radius: The system displays the map with no pins and the message "No side quests within N km. Try a larger radius."
* 3b. Map images cannot be downloaded (for example, no internet): The marker and pins are still drawn, on a blank background, so the user can still select a pin.
* 4a. The user changes the radius instead of selecting a pin: The system repeats steps 2 and 3 with the new radius.
* 4b. The radius is outside the allowed range (0.5 km to 10 km): The system shows an error and keeps the previous radius.
* 6a. The user closes the preview: The system returns to step 3 with the same pins.
* 7a. The quest was deleted after the pins were drawn: The system shows "This quest no longer exists." and reloads the pins.

**Success postcondition:** The selected quest's page is displayed. Nothing is saved or changed, because this use case only reads data. <br>
**Failure postcondition:** The user stays on the Map page and no data is changed.

**Features that can be added later:**

1. Real user location in place of the fixed default: the user types an address that a geocoding API converts to coordinates, or the location is looked up from the IP address.
2. Filtering pins by theme.
3. Choosing a quest's location by dropping a pin on the map when adding a quest (with [Use Case 6](#use-case-6-defaultsadding-quests)).
4. Different pin colours for pending and completed quests (with [Use Case 2](#use-case-2-progress)).

</details>

### Use Case 5: Recommend Quests
 
**Lead:** Joon P. <br>
**Primary actor:** App user <br>
**Goal:** Get a ranked list of side quests that fit the user's interests, preferred activity type, available time, and budget, and start one of them.
 
<details>
<summary>Full use case</summary>
 
**Preconditions:**
 
1. The user is logged in.
2. The quest catalogue has loaded from `add-side-quest.csv`.
 
**Trigger:** The user clicks the grey arrow at the bottom of the Home page.
 
**Main success scenario:**
 
1. The system checks whether the user already has recommendations. It has none yet, so it opens the Questionnaire page.
2. The user chooses indoor, outdoor or either, how much time they have (under 10 minutes up to over 60 minutes), a budget (free up to over $50), and up to 10 interests from the tags used by the quests in the catalogue.
3. The user clicks "Get Recommendations".
4. The system keeps the quests whose time and cost are no bigger than the user's limits. It scores each one: up to 5 points for the share of the user's interests the quest matches, plus 2 points if the activity type matches. It sorts the quests from best to worst.
5. The system opens the Recommended page, which lists each quest's name, time, budget, and EXP. The Home page's "Recommended for you" row shows the first 6 quests.
6. The user clicks "Start Quest" on a quest.
7. The system starts the quest as in [Use Case 2.1](#21-accept-quest). The quest's card disappears from both lists and the quest appears under Current Quests on the Home page.
 
**Alternative flows and exceptions:**
 
* 1a. The user already has recommendations: The grey arrow opens the Recommended page instead. The user can click "Retake questionnaire" to go back to step 2 and get a new list.
* 3a. The user has not chosen an activity type, a time, and a budget: The system shows "Please answer all questions." and the user stays on the Questionnaire page.
* 3b. The user chooses more than 10 interests: The questionnaire stops accepting more interests at 10, and the system rejects a longer list with "Please choose at most 10 interests."
* 3c. The user chooses no interests: The system still ranks the quests that fit, using the activity type only.
* 4a. No quest fits the user's time and budget: The system shows "No quests match. Try a bigger budget or more time." and the user stays on the Questionnaire page.
* 5a. The user clicks the grey back arrow: The system returns to the Home page. Until the questionnaire has produced a list, the Home row shows "Click the grey arrow to start a Questionnaire!" instead of quest cards.
* 7a. The quest cannot be started (for example, it no longer exists): The system shows the message from Use Case 2.1 and the list does not change.
* 7b. The user later cancels the quest ([Use Case 2.3](#23-cancel-quest)): The quest returns to both lists in its original position.
 
Quests the user has in progress or has completed are never recommended, so they cannot be started twice. Cancelled quests can be recommended again.
 
**Success postcondition:** The ranked list is shown, and the chosen quest is saved as In Progress. Recommending itself saves nothing. <br>
**Failure postcondition:** The user stays on the Questionnaire page and no data is changed.
 
</details>



### Use Case 6: Defaults/Adding Quests
**Lead:** Isaac Wan <br>
**Primary actor:** App user <br>
**Goal:** Allow the user to add Side Quests they have completed to the system, along with the Side Quests' corresponding information such as quest name, description, estimated completion time, xp earned etc. Moreover, users should be allowed to view a catalogue of default side quests to complete.

<details>
<summary>Full use case</summary>

**Preconditions:**

1. The user is logged in.

**Trigger:** The user opens the Add Quest tab.

**Main success scenario:**

1. The user clicks on the Add Quest page in the app.
2. The user fills in all mandatory text field forms, such as description, activity type (indoor, outdoor or either), budget (in CAD), expected time (in minutes), location details (picked on the map) and interests (up to 5)
3. The user clicks the "Add Quest" button at the bottom.
4. The budget and expected time are sorted into their categories, and the quest is added to the App's system as a custom quest worth 20 XP

**Alternative flows and exceptions:**

* 2a. The user can click on other pages, in which the data filled in will be held temporarily in the Add Quest Page, and will be there when they return
* 3a. The user clicks on "Add Quest" without filling out all relevant fields, resulting in the application prompting the user to fill in all fields, returning the user to step 2.
* 3b. The user enters an invalid input in any of the fields, leading to a prompt of which field was passed in incorrectly (e.g. a negative budget, an expected time of 0 minutes or less, or more than 5 interests).
* 4a. The quest couldn't be saved, leading to the prompt "Your Side Quest couldn't be saved. Please try again."

**Success postcondition:** The notification "Added "(quest description)"! It's worth 20 XP." shows up on the user's UI. The user's Side Quest entity is saved into the system, as that is the main goal of this use case. <br>
**Failure postcondition:** The user stays on the Add Quest tab, and no data is changed.

**Features that can be added later:**

1. The option to invite other users to complete a quest together when adding a quest.

*Done:* quests are now dynamic instead of static (they can be cancelled halfway through) and progress can be viewed, both through [Use Case 2](#use-case-2-progress).

</details>

[Back to top](#linked-out)

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Pauline | [Create a Text Journal Entry](#pauline) |
| Lucy | [Set Profile Picture](#lucy) |
| Joon | [Recommend Quests](#joon) |
| Serena | [Find a Nearby Side Quest on the Map](#serena) |
| Isaac | [Create Side Quests](#isaac) |
| Daniel | [Use Case 2.1: Accept Quest, Use Case 2.2: Complete Quest, Use Case 2.3: Cancel Quest, Use Case 2.4: View Progress, Use Case 2.5: Star Quest](#daniel) |

### Pauline

<details>
<summary><strong>Create a Text Journal Entry</strong></summary>

**Lead** — Pauline Nguyen  
**Primary actor** — App user  
**Goal** — Save a written reflection for a side quest and reopen it later.

**Preconditions**

- The user has opened the Journal.
- At least one quest is listed under Completed, In Progress, or Cancelled.

**Trigger**

The user selects **View Entry** for a quest in the Journal.

**Main success scenario**

1. The system opens the journal editor and displays the selected quest's name. If a reflection already exists, the system loads it. Otherwise, the editor opens with an empty text field.
2. The user writes or revises a reflection.
3. The user clicks the back arrow. The system asks whether to save the changes.
4. The user selects **Save**.
5. The system saves the reflection locally using the quest ID and returns the user to the Journal list.
6. The user can reopen the quest's entry to read the saved reflection, including after restarting the app.

**Alternative flows and exceptions**

- **1a. The saved entry cannot be read.** The system displays an error and keeps the user on the Journal list.
- **3a. The user made no changes.** The system returns directly to the Journal list.
- **4a. The user selects “Don't Save.”** The system discards the unsaved changes and returns the user to the Journal list.
- **5a. The save fails.** The system displays an error and keeps the draft open so the user can retry.

**Success postcondition** — One entry is stored locally for the selected quest. Saving a revision replaces its previous entry.

**Failure postcondition** — Any previously saved entry remains intact.

**Implementation and integration**

- `JournalEntryInteractor` loads and saves entries through the journal input and data-access interfaces.
- `JournalEntryStorage` saves entries locally by quest ID. Accounts using the same local app data share the journal entry for a given quest.
- `JournalEntryController` connects the editor to the use case. `JournalView` provides the **View Entry** action, `JournalEntryView` handles editing and the save prompt, and `JournalPanel` handles screen changes and error messages.
- The Journal uses Isaac's quest catalogue for quest IDs and names and Daniel's quest-progress data to group quests by status.

</details>

### Lucy
<details>
<summary><strong>Set Profile Picture</strong></summary>

**Lead** — Lucy  
**Primary actor** — App user  
**Goal** — Users are able to update their profile picture. (Use case 4 describes the full functionality.)

**Preconditions**

- The user has successfully logged in.
- The user have at least one png. or jpg. picture in their device.

**Trigger**

The user click the camera icon under the profile picture.

**Main success scenario**

1. User clicks the camera icon on the profle card in the Homepage.
2. System opens a file chooser that asks for png. and jpg. images.
3. User picks an image and clicks the Open button.
4. System saves the image's file path to the user's account in users.csv
5. The new picture appears on the profle card right away, and will remain the same when the user logs in next time .

**Alternative flows and exceptions:**

- 1. User clicks Cancel in the file chooser: keep the old profile picture.
- 2. No user is logged in: "Please log in!"
- 3. No picture was chosen: "Please choose a picture."

**Success postcondition** — The user's profile picture's path is successfully stored in users.csv. Next time the user logs in it will still be the new one.

**Failure postcondition** — The user sees an error message and the old picture remains unchanged.

**Implementation and integration**

- `SetProfilePictureInteractor` does the safety checks (username, password are not empty), and sets the path on User, and saves it through `SetProfilePictureUserDataAccessInterface`.
- `FileUserDataAccessObject` implements that interface, saves updates the user in memory, and rewrites users.csv.
- `SetProfilePictureController` and `SetProfilePicturePresenter` connects the use case to `SetProfilePictureViewModel`.
- `ProfileCardBinder` is an adapter that listens to ViewProfile and SetProfilePicture, calls the setAvatar() method in HomePageView, so replaces all placerholder data with real ones.
- AppBuilder.connectProfileCard() creates and wires these classes.

</details>

### Joon
 
<details>
<summary><strong>Recommend Quests</strong></summary>
 
**Lead** — Joon P.  
**Primary actor** — App user  
**Goal** — Answer a short questionnaire and get a ranked list of side quests to start. See [Use Case 5](#use-case-5-recommend-quests) for the full use case.
 
**MVP limits**
 
1. The answers and the resulting list are kept only while the app is open. After restarting, the user fills in the questionnaire again.
2. An interest matches a quest only if it is exactly the same tag, and the list of tags is read from the quest catalogue when the app starts.
3. Quests are ranked by interests and activity type only. The quest's location and the user's distance are not used.
4. Quests with the same score appear in random order.
 
**Preconditions**
 
- The user is logged in.
- The quest catalogue has loaded from `add-side-quest.csv`.
 
**Trigger**
 
The user clicks the grey arrow at the bottom of the Home page.
 
**Main success scenario**
 
1. The system opens the Questionnaire page, because the user has no recommendations yet.
2. The user chooses indoor, outdoor or either, the time they have, a budget, and up to 10 interests, then clicks **Get Recommendations**.
3. The system keeps the quests that fit the chosen time and budget, scores them against the answers, and sorts them from best to worst.
4. The system opens the Recommended page and fills the Home page's "Recommended for you" row with the first 6 quests.
5. The user clicks **Start Quest** on a quest.
6. The system starts the quest (Use Case 2.1) and removes its card from both lists.
 
**Alternative flows and exceptions**
 
- **1a. The user already has recommendations.** The grey arrow opens the Recommended page, where **Retake questionnaire** goes back to the questionnaire.
- **2a. A question is unanswered.** The system shows "Please answer all questions." and stays on the Questionnaire page.
- **3a. No quest fits.** The system shows "No quests match. Try a bigger budget or more time." and stays on the Questionnaire page.
- **6a. The user later cancels the quest.** The quest returns to the lists in its original position.
 
**Success postcondition** — The ranked list is shown, and the quest the user started is In Progress. Recommending saves nothing.
 
**Failure postcondition** — The user stays on the Questionnaire page and no data is changed.
 
</details>

### Serena

<details>
<summary><b>Use Case 4: Find a Nearby Side Quest on the Map</b></summary>

**Lead:** Serena Ganbaatar <br>
**Primary actor:** App user

**Goal:** See the side quests within a chosen radius of a fixed location and open one from its pin.

**MVP limits:**

1. The user's location is a fixed default (U of T St. George campus). The app does not detect or ask for a real location.
2. The radius is picked from preset values: 0.5, 1, 2, 5, or 10 km. The default is 2 km.
3. The map shows a "you are here" marker and quest pins. There is no filtering by theme and no pin colour coding.

**Preconditions:**

1. The user is logged in.

**Trigger:** The user opens the Map page.

**Main success scenario:**

1. The system reads the default location and the current radius.
2. The system loads the quests that have a location and keeps the ones inside the radius.
3. The system displays a map centred on the default location, with a "you are here" marker and one pin per nearby quest.
4. The user selects a pin.
5. The system shows a preview with the quest's title, theme, XP, and distance.
6. The user selects "Open quest".
7. The system opens that quest's page.

**Alternative flows and exceptions:**

1. Quests cannot be loaded: The system displays the map and marker with no pins, and shows an error with a "Retry" option.
2. No quests inside the radius: The system displays "No side quests within N km. Try a larger radius."
3. Map images cannot be downloaded: The marker and pins are still drawn on a blank background.
4. User changes the radius: The system reloads the pins for the new radius.
5. User closes the preview: The system returns to the map with the same pins.

**Success postcondition:** The selected quest's page is displayed. No data is changed.

**Failure postcondition:** The user stays on the Map page and no data is changed.

</details>

### Daniel

<details>
<summary><b>Use Case 2.1: Accept Quest</b></summary>

**Lead:** Daniel Park <br>
**Primary actor:** App user

**Goal:** Start a quest so it shows up under Current Quests on the Home page.

**Preconditions:**

1. The quest exists in the side quest catalogue.
2. The user can see the quest on the map, on the Home page's recommendations, or on the recommendations page.

**Trigger:** The user clicks "Start Quest".

**Main success scenario:**

1. The system checks that the quest exists and is not already in progress or completed for this user.
2. The system saves the quest as In Progress with the current time as its start time.
3. The system shows "Quest started: (quest name)".
4. The quest appears under Current Quests on the Home page.

**Alternative flows and exceptions:**

1. Already in progress: the system shows "You're already doing this quest."
2. Already completed: the system shows "You've already completed this quest."
3. Quest no longer exists: the system shows "This quest no longer exists."

**Success postcondition:** The quest is saved as In Progress with its start time and is still there after restarting the app.

**Failure postcondition:** Nothing is saved.

</details>

<details>
<summary><b>Use Case 2.2: Complete Quest</b></summary>

**Lead:** Daniel Park <br>
**Primary actor:** App user

**Goal:** Mark a quest in progress as completed and earn its EXP.

**Preconditions:**

1. The user has started the quest and it is still in progress.
2. The user is on the Home page.

**Trigger:** The user clicks "Complete Quest" on one of their Current Quests.

**Main success scenario:**

1. The system checks that the quest is in progress.
2. The system checks that the user has completed fewer than 5 quests today.
3. The system checks that at least 10 minutes have passed since the quest was started.
4. The system marks the quest Completed with the current time.
5. The system adds the quest's EXP to the user and saves both.
6. The system shows "Quest complete! +40 EXP", plus "Level up!" if the user's level went up.
7. The system asks whether to write a journal entry, and opens the Journal if the user clicks Yes.

**Alternative flows and exceptions:**

1. Too soon: the system shows "Too soon! Wait N more minutes before completing."
2. Daily limit reached: the system shows "You've hit today's limit of 5 quests. Come back tomorrow!"
3. Quest not in progress: the system shows "This quest is already completed." (or cancelled).
4. Quest deleted: the system shows "This quest no longer exists."
5. User declines to journal: the system stays on Home. The completion is still saved.

**Success postcondition:** The quest is saved as Completed with its completion time, the user's EXP goes up, and both are still there after restarting the app.

**Failure postcondition:** The quest stays in progress and no EXP is given.

</details>

<details>
<summary><b>Use Case 2.3: Cancel Quest</b></summary>

**Lead:** Daniel Park <br>
**Primary actor:** App user

**Goal:** Give up on a quest in progress.

**Preconditions:**

1. The quest is in progress for this user.
2. The user is on the Home page.

**Trigger:** The user clicks "Cancel Quest" on one of their Current Quests.

**Main success scenario:**

1. The system asks "Cancel (quest name)? You won't get EXP for it."
2. The user clicks Yes.
3. The system checks that the quest is in progress.
4. The system marks the quest Cancelled with the current time and saves it.
5. The system shows "Quest cancelled. No EXP this time." and the quest moves to the History page.

**Alternative flows and exceptions:**

1. Quest not in progress: the system shows an error.
2. The user clicks No: nothing changes.

**Success postcondition:** The quest is saved as Cancelled and no EXP is given.

**Failure postcondition:** The quest's status is unchanged.

</details>

<details>
<summary><b>Use Case 2.4: View Progress</b></summary>

**Lead:** Daniel Park <br>
**Primary actor:** App user

**Goal:** See the quests in progress on Home, and completed and cancelled quests on the History page.

**Preconditions:**

1. None (a guest's progress is shown if nobody has logged in).

**Trigger:** The user opens the Home page or the History tab, or Use Case 2.1, 2.2 or 2.3 finishes.

**Main success scenario:**

1. The system loads the user's quests.
2. Home shows the quests in progress under Current Quests, each with Complete Quest and Cancel Quest buttons.
3. History shows a summary of quests completed and EXP earned.
4. History lists Completed and Cancelled quests, newest first, each with its EXP and date.

**Alternative flows and exceptions:**

1. No quests in progress: Home shows "There are no current quests yet."
2. No completed or cancelled quests: History shows a short empty message for each list.
3. A quest was deleted from the catalogue: the system skips that row.

**Success postcondition:** Home and History show the user's saved quest progress.

**Failure postcondition:** An error is shown and no data is changed.

</details>

<details>
<summary><b>Use Case 2.5: Star Quest</b></summary>

**Lead:** Daniel Park <br>
**Primary actor:** App user

**Goal:** Mark a quest as a favourite.

**Preconditions:**

1. The quest exists in the side quest catalogue.
2. The user can see the quest's heart on the Home page or the recommendations page.

**Trigger:** The user clicks a quest's heart.

**Main success scenario:**

1. The system checks that the quest exists.
2. The system saves the star (or removes it when the heart is turned off) for this user only.
3. The recommendations page shows the heart filled in for quests this user has starred.

**Alternative flows and exceptions:**

1. Quest no longer exists: the system shows "This quest no longer exists."

**Success postcondition:** The star is saved for this user and is still there after restarting the app.

**Failure postcondition:** Nothing is saved.

</details>

### Isaac

<details>
<summary><strong>Create Side Quests</strong></summary>

**Lead** — Isaac Wan  
**Primary actor** — App user  
**Goal** — Add a custom side quest to the quest catalogue. See [Use Case 6](#use-case-6-defaultsadding-quests) for the full use case.

**Preconditions**

- The user is logged in.
- The quest catalogue has loaded from `add-side-quest.csv`.

**Trigger**

The user opens the **Add Quest** tab.

**Main success scenario**

1. The user enters a description and picks an activity type (indoor or outdoor), a budget in CAD, an expected time in minutes, a location on the map, and up to 5 interests.
2. The user clicks **Add Quest**.
3. The system sorts the budget and expected time into their categories (for example, `less_than_twenty` or `under_30_minutes`).
4. The system saves the quest as a custom quest worth 20 XP and shows "Added "*quest description*"! It's worth 20 XP."

**Alternative flows and exceptions**

- **2a. A field is missing or invalid** (no description, a negative budget, an expected time of 0 minutes or less, no location, no interests, or more than 5 interests). The system shows a message naming the problem and nothing is saved.
- **4a. The save fails.** The system shows "Your Side Quest couldn't be saved. Please try again."

**Success postcondition** — The new side quest is stored in the quest catalogue with the next available ID. It starts as **not started** and is not starred.

**Failure postcondition** — The user stays on the Add Quest tab, sees the error message, and no data is changed.

**Implementation and integration**

- `AddSideQuestInteractor` validates the input, sorts the budget and time into categories, and saves the quest through `AddSideQuestDataAccessInterface`.
- `SideQuestDataAccessObject` stores all side quests, both default and custom, in `add-side-quest.csv` and gives each new quest the next available ID.
- `AddSideQuestController` and `AddSideQuestPresenter` connect `AddSideQuestView` to the use case. `LocationPicker` lets the user choose the quest's location on the map.
- The quest catalogue is shared with the rest of the app: the Journal uses it for quest IDs and names, and Progress, Map and Recommendations read quests from it.

</details>

[Back to top](#linked-out)

---

## Entities

### Entity 1: SideQuest Entity
<details>
<summary>Entity details</summary>

**SideQuest** (Isaac): represents a side quest that can be created by a user or provided as a default quest.

**Instance variables:** name: String, id: String, isIndoor: String, budget: String, expectedTime: String, exp: int, progressLevel: String, location: Location, interests: List<String>, isStarred: boolean, questType: String

**Constants:** CUSTOM_QUEST = "custom quest" (entered by a user), DEFAULT_QUEST = "default quest" (ships with the app)

**Methods:** getters for all instance variables, including getName(), getId(), getIsIndoor(), getBudget(), getExpectedTime(), getExp(), getProgressLevel(), getLocation(), getInterests(), isStarred(), and getQuestType().

**Business rules:**

* isIndoor is a String as there is a possibility of the activity being both indoors and outdoors (indoor, outdoor, either).
* budget is split into four categories: free, less_than_twenty, less_than_fifty, over_fifty.
* expectedTime is split into four categories: under_10_minutes, under_30_minutes, under_60_minutes, over_60_minutes.
* exp is worked out from the quest rather than passed in: custom quests are always worth 20, and default quests are worth 20, 40, 60 or 100 depending on their expectedTime.
* progressLevel has only 4 statuses: Not Started, In Progress, Completed, Cancelled.
* A side quest cannot have more than 5 interests.
* questType must be either CUSTOM_QUEST or DEFAULT_QUEST.

**Location**: represents the location associated with a side quest. The location is selected through the map functionality and stored using the application's own `Location` entity rather than a map-API-specific object.

The `SideQuest` entity is used by the Add Side Quest use case. User-provided values are passed through `AddSideQuestInputData`, validated and processed by the use case interactor, and then used to create a `SideQuest` object.

</details>


### Entity 2: User
<details>
<summary>Entity details</summary>

**User** (Lucy): a user of LinkedOut.

**Instance variables:** username: String, profilePicturePath: String, exp: int, password: String

**Constant:** EXP_PER_LEVEL = 300

**Methods:** getUsername(), getProfilePicturePath(), getExp(), getPassword(), addExp(int expPerQuest), getLevel(), getExpToNextLevel(), setProfilePicturePath(String path)

**Business rules:**
* User must have a valid username (not blank).
* User must have a valid password (not blank).
* Exp must be postive.
* Exp increases only after completing a quest.
* Level is calculated by Exp:
    * EXP_PER_LEVEL = 300;
    * getLevel() = exp / 300 + 1;
    * getExpToNextLevel() = 300 − exp % 300.

</details>


### Entity 3: UserQuest and QuestStatus

<details>
<summary>Entity details</summary>

**UserQuest** (Daniel): one user's progress on one quest. Progress lives here instead of on SideQuest because SideQuest is the shared catalogue; status stored there would change the quest for every user.

**Instance variables:** username: String, questId: String, status: QuestStatus, startedAt: LocalDateTime, completedAt: LocalDateTime (null unless completed), cancelledAt: LocalDateTime (null unless cancelled)

**Constant:** MIN_MINUTES_BEFORE_COMPLETE = 10

**Methods:** getters, isInProgress(), getLastUpdated(), meetsMinimumTime(now), minutesUntilCompletable(now), complete(now), cancel(now). complete and cancel throw IllegalStateException if the quest isn't in progress.

**QuestStatus** (Daniel): enum IN_PROGRESS, COMPLETED, CANCELLED. "Not Started" means no UserQuest exists yet. Status only moves IN_PROGRESS → COMPLETED or IN_PROGRESS → CANCELLED.

</details>

### Entity 4: Location

One point on the Earth. It is the only class that knows how coordinates are checked and how distance is measured.

<details>
<summary>Entity details</summary>

**Instance variables:** latitude: double, longitude: double (both final, so a Location never changes after it is created)

**Methods:** getters, distanceTo(other: Location): double, equals, hashCode. The constructor throws IllegalArgumentException if latitude is outside -90 to 90 or longitude is outside -180 to 180. distanceTo returns the distance in kilometres along the Earth's surface (haversine formula).

**Reason to change:** the way a position is represented or the way distance is calculated.

</details>

### Entity 5: SearchArea

A circle on the map: a centre and a radius. It holds the rule for what counts as "nearby".

<details>
<summary>Entity details</summary>

**Instance variables:** centre: Location, radiusKm: double

**Constants:** MIN_RADIUS_KM = 0.5, MAX_RADIUS_KM = 10, DEFAULT_RADIUS_KM = 2

**Methods:** getters, distanceFromCentre(point: Location): double, contains(point: Location): boolean. The constructor throws IllegalArgumentException if the centre is null or the radius is outside MIN_RADIUS_KM to MAX_RADIUS_KM. contains returns true when centre.distanceTo(point) is at most radiusKm.

**Reason to change:** the rule for which quests count as nearby (for example, new radius limits).

</details>

### Entity 6: JournalEntry
<details>
<summary>Entity details</summary>
  
`JournalEntry` represents a saved reflection and optional photo associated with a side quest.

| Instance variable | Type | Purpose |
| --- | --- | --- |
| `questId` | `String` | Identifies the associated `SideQuest` and serves as the storage key. |
| `entry` | `String` | Stores the user's written reflection. |
| `photo` | `byte[]` | Stores one optional image as PNG bytes. The value is `null` when the entry has no photo. |

**Relevant methods**

- `JournalEntry(String questId, String entry, byte[] photo)` creates an entry and copies the photo bytes when present.
- `getQuestId()` returns the associated quest ID.
- `getEntry()` returns the reflection.
- `getPhoto()` returns a copy of the photo bytes, or `null` if there is no photo.

</details>

### Entity 7: UserPreferences
<details>
<summary>Entity details</summary>
 
**UserPreferences** (Joon): the answers a user gave in the questionnaire, used to rank recommended quests.
 
**Instance variables:** interests: List<String>, activityType: String, availableTime: String, budget: String
 
**Methods:** getActivityType(), getAvailableTime(), getBudget(), getInterests(), setActivityType(String), setAvailableTime(String), setBudget(String), setInterests(List<String>). setInterests throws IllegalArgumentException if more than MAX_INTERESTS interests are given.

**Business rules:**
 
* A user can choose at most 10 interests. The entity stores its own copy of the list, and getInterests() returns a copy that cannot be changed.
* activityType is indoor, outdoor or either, like SideQuest's isIndoor. A preference of either, or a quest that is either, always matches.
* availableTime and budget use exactly the same codes as SideQuest's expectedTime and budget, so a quest's value and the user's limit can be compared directly.
* TIME_OPTIONS and BUDGET_OPTIONS are ordered from smallest to largest. RecommendationEngine compares positions in these lists, so a quest fits when its time and budget are at or below the user's limits.
* A new UserPreferences is built from the questionnaire answers each time the use case runs. It is not saved to a file.
 
**Reason to change:** the questions the questionnaire asks, or the options offered for time and budget.
 
</details>

[Back to top](#linked-out)

---

## API Usage

**Map (Use Case 4)**

* **API Name:** OpenStreetMap tile server (web API), drawn with the JXMapViewer2 library
* **Documentation:** [OSM tile usage policy](https://operations.osmfoundation.org/policies/tiles/), [JXMapViewer2](https://github.com/msteiger/jxmapviewer2)
* **How it is used in the program:** The Map page downloads 256x256 map images from `https://tile.openstreetmap.org/{zoom}/{x}/{y}.png` for the area around the user. JXMapViewer2 (a Swing library, not a web API) requests those tiles, caches them on disk, and draws them. Only the `view` layer uses the library; the rest of the app works with its own `Location` entity. If tiles cannot be downloaded, the map shows a blank background and the "you are here" marker and pins are still drawn.

**Journal spell-checking (Use Case 3)**

- **API Name:** LanguageTool embedded Java API
- **Documentation:** [LanguageTool Java API](https://dev.languagetool.org/java-api)
- **How it is used in the program:** When the user selects **Spell Check**, `LanguageToolJournalSpellingGateway` calls `JLanguageTool.check(...)` with Canadian English rules. The Journal uses the returned text positions and suggested replacements to offer spelling corrections. Reflections are checked locally on the device. `LanguageToolJournalSpellingGatewayTest` verifies that the checker finds `speling` at the correct position in a multiline reflection and suggests `spelling`.

[Back to top](#linked-out)

---

## How to Run 
### Requirements
- Java Development Kit (JDK) 11
- IntelliJ IDEA
- An internet connection for downloading Maven dependencies and OpenStreetMap tiles

### Run in IntelliJ IDEA
1. Clone or download the repository.
2. In IntelliJ IDEA, open the project folder containing `pom.xml` and let IntelliJ import the Maven dependencies.
3. Go to **File → Project Structure → Project** and select **JDK 11** as the Project SDK.
4. Open `src/main/java/app/Main.java` and click the green **Run** arrow next to `main`.
5. When the app opens, select **Sign Up** to create an account with a unique username, then sign in to reach the home screen.

If the app cannot find its data files, go to **Run → Edit Configurations** and set the working directory to the project folder containing `pom.xml`.

[Back to top](#linked-out)

---
