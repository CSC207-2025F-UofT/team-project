# Project Name
Free Food Reporter

## Team 10:


### Team Members
- Lucy Wang
- Anna Wang
- Cynthia Ji
- Yuchen Han

---

## Project Description

### Domain

Campus Life / Food Sharing

Free Food Tracker is a campus-focused application designed to help university students discover and share free food 
opportunities. Free food is often available at various campus activities, but information about these opportunities can 
be scattered across different platforms, making them difficult to find.

Our application provides a centralized platform where students can post free food alerts, browse available 
opportunities, and search or filter events based on their preferences. Students can also report inaccurate or 
unavailable listings, helping keep the information relevant and up to date.

By making free food opportunities easier to discover and share, Free Food Tracker aims to reduce food waste and help 
students make better use of resources available on campus. It also encourages students to join the events through the 
benefit of free food.

---

## User Stories

### User Story 1
As a UofT student, I want to browse available free food events and search or filter them based on my preferences, 
such as food type, location, and registration requirements, so that I can quickly find free food opportunities according
to my preferences.

### User Story 2
As a UofT student, I want to set my notification preferences in advance, receive an in-app notification about matching free food event, and manage my notifications so that I do not miss relevant free food opportunities.

### User Story 3
As a UofT student, I want to post some free food events on campus, so that other students can discover and participate in these 
events and enjoy free food.

### User Story 4
As a UofT student, I want to report a Food Alert when I notice inaccurate information or changes in food availability, and view reports submitted by other students, so that I can stay informed about its current availability. I also want expired Food Alerts to be automatically removed from active listings, so that I do not see outdated food offers. Food Alerts expire after two hours by default unless a custom expiration time is specified.


---


## MVP Scope

The minimum viable product includes the following core features:

- Browse available free food events and filter them by keyword,
  food type, building, related subject, registration requirements,
  and walking distance.
- Create and publish free food events with customizable expiration times.
- Save notification preferences and receive in-app notifications
  for matching food events.
- Delete or mark as read the notifications. 
- Submit and view reports about inaccurate or unavailable food events.
- Automatically remove expired food events from active listings.
- Persist application data locally across sessions.

### Future Extensions

- Automatic discovery of free food events from campus websites.
- Interactive campus map displaying food event locations.
- User accounts and centralized data storage.
- Real-time synchronization across multiple users.


## Use Cases

### Use Case 1: Browse Food Event
Main Success Scenario:

1. The student opens the free food event search page.

2. The system displays all available free food events.

3. The student optionally enters a search keyword or selects filters.

4. The student submits the search.

5. The system finds available events that match the specified search criteria.

6. The system displays the matching events, including relevant event details.

Alternative Flows:

1. No search criteria: The system displays all available free food events.

2. No matching events: The system displays a message that no events match the selected criteria.

3. No available events: The system displays a message that there are currently no available free food events.


### Use Case 2: Set Preference and Generate Notification 
1. The student opens the notification page.

2. The system shows the available options and the student’s current preferences (if any).
   
3. The student selects their preference.

4. The student asks to save the preferences.
  
5. The system saves the preferences and confirms to the student that they are saved.

6. Later, a new free food event is published. The system checks the event against the saved preferences of the student.

7. The system adds an unread notification with the event’s information to the notification the student.

8. The student sees the new notification in their notifications list.


Alternative Flows:

4a. The user leaves without saving the preferences.
The system keeps the previous preferences unchanged.
New events are still checked against the previous preferences, and the use case continues at step 6.


6a. The user has no saved preferences.
The system does not match the event with the user, so no notification is added.
The user’s notification list stays empty, and the use case ends.


### Use Case 3
Main Success Scenario:

1. The student opens the Create Food Event page.

2. The student enters the event title, description, location, food types, related subjects, and registration requirement.
   The student may optionally specify a custom expiration time.

4. The student submits the form.

5. The system validates the input information.

6. The system generates a unique event ID and records the creation time.

7. The system creates and saves the FoodEvent.

8. The system displays a success message.

Alternative Flows:

1. Invalid input: The system displays message that title cannot be empty or location is required, and does not create the event.

2. Invalid expiration time: The system displays message that expiration time must be in the future and not create the event.

3. No expiration time specified: The system sets the expiration time to two hours after the event is created.

4. Invalid expiration time format: The system displays an error message and asks the student to enter a valid expiration time.


### Use Case 4: Report a Food Alert
Primary Actor: Uoft Students
Preconditions:
The Food Alert exists in the system.
The Food Alert is currently visible to the user.
Trigger:
The user notices an issue with a Food Alert and decides to report it.
Main Success Scenario:

1. The user opens a Food Alert.

2. The user selects the "Report" option.

3. The system displays three report reasons: Incorrect food information, No longer available, Other

4. The user selects a report reason.

5. If the user selects "Other", the system allows the user to enter a custom reason.

6. The user submits the report.

7. The system validates the submitted report.

8. The system creates and saves a Report associated with the Food Alert.

9. The system updates the Food Alert status to REPORTED.

10. The system displays a confirmation message.

11. The Food Alert remains visible to other users.
Extensions:
4a. The user selects "Other" but does not provide a reason, then submitted it.
   4a1. The system displays an error message and asks the user to enter a reason.
Postconditions:
A Report record is stored and associated with the Food Alert.

The Food Alert status is updated to REPORTED.

The original Food Alert information remains unchanged.

The Food Alert remains visible to other users.

### Use Case 5: Automatically Expire a Food Alert
Primary Actor: System
Preconditions:

The Food Alert has been successfully published.

The Food Alert has a recorded publication time.

The Food Alert is currently in the active listings.
Trigger:
Two hours have passed since the Food Alert was published.

Main Success Scenario:
The system checks the publication time of active Food Alerts.

The system compares each Food Alert's publication time with the current time.

The system identifies Food Alerts that have been published for two hours or longer.

The system removes the identified Food Alerts from the active listings.

Extensions:

3a. Less than two hours have passed since the Food Alert was published.

   3a1. The Food Alert remains in the active listings.

3b. The Food Alert has already been removed from the active listings.

   3b1. The system skips the Food Alert.
Postconditions:
The Food Alert is no longer displayed in active listings.


### Use Case 6: Manage Notifications
Main Success Scenario:

1. The student opens the notification page.

2. The system displays the student's available notifications.

3. The student selects a notification.

4. The student chooses to mark the selected notification as read.

5. The system updates the notification's read status and refreshes the notification list.

6. The student chooses to delete a notification.

7. The system removes the selected notification from the notification list.

Alternative Flows:

2a. The student has no notifications.
The system displays an empty notification list. The use case ends.

4a. The selected notification is already read.
The system already disabled the "Mark as Read" button for the selected notification. The system keeps its read status unchanged.

6a. The student selects "No" in the delete confirmation panel.
The system closes the confirmation panel and keeps the selected notification unchanged. The notification list remains unchanged.

---

## Minimal Viable Product (MVP) 

| Use case lead | MVP Use Case |
|-------------|--------------|
| Lucy | Filter and search for events |
| Yuchen | Receive & Manage Personalized notification |
| Cynthia | Create and publish an event |
| Anna | Report and Expire food event |


---

## Entities
A detailed UML diagram for all the entities is shown in the following section.

### Entity 1: FoodEvent
The entity includes relevant features of an event, 
including the given title, its location, the food types, and time that it's added.

### Entity 2: Location
The entity includes information about the location, including the descriptions and 
the latitude and longitude coordinates. 

### Entity 3: Building

The entity represents a campus building with a unique identifier,
a building name, and geographic coordinates. Building information is used to identify event locations
and calculate walking distances between campus buildings
through the OpenRouteService API.

### Entity 4: Report
The Report entity represents a report submitted by a student regarding inaccurate food information or 
changes in food availability. Each report is associated with a specific Food Alert through its event ID.

### Entity 5: Notification
The entity includes information about notification, including notification's id, the food event,
the time that food event is created, and whether the food event is read. 

### Entity 6:Notification Preference
The entity includes information about the user's notification preference, including food type,
related subject, building name and whether the registration is required. 

---

## API Usage

**API Name:** HeiGIT OpenRouteService (ORS)

**Documentation:** [OpenRouteService API Documentation](https://playground.heigit.org/)

**How it is used in the program:**
- The API calculates walking distances between the user's selected starting building and the locations of free food events using their latitude and longitude coordinates.
- The returned distances are used in the Browse Food use case to filter events within the user's specified maximum walking distance, instead of using straight-line distances.
- Other filtering criteria are cheaper to check so are evaluated before distance filtering to minimize unnecessary API calls.
- The API implementation is separated from the core business logic through the `DistanceCalculator` interface, so it can follow Clean Architecture and the DIP.
- The API key is stored in an environment variable (`ORS_API_KEY`) rather than being hardcoded into the source code to make the uasge more secure.

**Implementation Status:**

The API is integrated into the Browse Food use case.
An integration test is provided in `OpenRouteServiceDistanceCalculatorTest.java`.

---
## Data Persistence

### Food Events and Reports

The application uses JSON-based data persistence to preserve food events and reports across application sessions.

**Storage Implementation:**

- Food events and reports are stored locally in `food_data.json`.
- The `JsonFoodEventRepository` uses the Gson library to serialize and deserialize data.
- A custom `LocalDateTimeAdapter` handles the serialization and deserialization of date and time values.

**Saving and Loading:**

- Data is saved whenever a food event is created, a report is submitted, or an expired food event is removed.
- Previously saved food events and reports are loaded when the repository is initialized.
- Removed food events do not reappear after restarting the application.

**Data Reliability:**

The repository writes data to a temporary file before atomically replacing the original JSON file. This reduces the risk of file corruption caused by interrupted write operations.

**Architecture:**

The Repository Pattern separates data persistence from business logic. Use cases interact with the shared repository through their respective data access interfaces, supporting Clean Architecture and the Dependency Inversion Principle.

---

## Design Diagrams

### UML Class Diagram

UML Class Diagram of all entities in the project:

![Entity Class Diagram](diagrams/entity-diagram.png)

UML of the Browse Food use case:
![browse-food-uml.png](diagrams/browse-food-uml.png)

UML of the Set Preferences and Receive Notifications use case:

![Notification Generation UML](diagrams/notification-generation.png)

UML of the Manage Notifications use case:

![Manage Notifications UML](diagrams/manage-notifications.png)

UML of the Report Food Alert and View Reports use cases:

![Report Food UML](diagrams/report-food-uml.svg)

UML of the Report Food Alert use case:

![Report Food UML](diagrams/report-food-uml.svg)

UML of the View Reports use case:

![View Reports UML](diagrams/view-reports-uml.svg)

### Sequence Diagrams
Browse Food use case:
![browse_food_sequence.png](diagrams/browse_food_sequence.png)

Set Preferences and Receive Notifications use case:

![Notification Generation Sequence Diagram](diagrams/notification-generation-sequence.png)

Manage Notifications use case:

![Manage Notifications Sequence Diagram](diagrams/manage-notifications-sequence.png)

Report Food Alert and View Reports use cases:

![Report Food Sequence Diagram](diagrams/report-food-sequence.svg)

Expire Food Alert use case:

![Expire Food Sequence Diagram](diagrams/expire-food-sequence.svg)

---

## How to Run

To run the program, to have correct access to the HeiGIT API, refer to the API section for obtaining an API key.
Configure the `ORS_API_KEY` environment variable in the IntelliJ run configuration.
Make sure you have the required tools listed in [pom.xml](pom.xml). 
Then, navigate to [MainViewPreview.java](src/main/java/view/MainViewPreview.java). The program could be run from right clicking and selecting run from this file.

---
