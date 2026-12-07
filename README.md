`# Project Name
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
As a UofT student, I want to set my notification preferences in advance and receive an in-app notification with the event’s
information when a newly published free food event matches my saved preferences, so that I do not miss relevant free food opportunities.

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


### Use Case 2: Generate Notification 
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
Primary Actor:UofT Student

Preconditions:
- The Food Alert exists in the system.
- The Food Alert is visible in the active listings.

Trigger: The student notices inaccurate information or changes in food availability and decides to report the Food Alert.

Main Success Scenario:

1. The student opens a Food Alert.
2. The student selects the "Report Food Alert" option.
3. The system displays three report reasons: Incorrect food information, No longer available, and Other.
4. The student selects a report reason.
5. If the student selects "Other", the system allows the student to enter a custom reason.
6. The student submits the report.
7. The system validates the submitted report.
8. The system creates and saves a Report associated with the Food Alert.
9. The system displays a confirmation message.
10. The system displays the Food Alert as reported and shows the associated reports in the event details.
11. The Food Alert remains visible in the active listings.

Alternative Flows:
- 6a. The student cancels the report. The system closes the report dialog without saving a report.
- 7a. The Food Alert no longer exists. The system displays an error message and does not save the report.
- 7b. No report reason is selected. The system displays an error message.
- 7c. The student selects "Other" without providing a custom reason. The system displays an error message asking the student to provide a reason.

Postconditions:
- A Report record is saved and associated with the Food Alert.
- The Food Alert is displayed as reported.
- The associated reports are available in the event details.
- The original Food Alert information remains unchanged.
- The Food Alert remains in the active listings until it expires.


### Use Case 5: Automatically Expire a Food Alert
Primary Actor: System

Preconditions:
- Food Alerts have been successfully published.
- Each newly published Food Alert has an expiration time, either two hours after creation by default or a custom expiration time specified by the student.

Trigger: The student browses or searches for available Food Alerts.

Main Success Scenario:
1. The system checks all active Food Alerts before displaying the search results.
2. The system compares each Food Alert's expiration time with the current time.
3. The system identifies Food Alerts whose expiration times have been reached or passed.
4. The system removes the expired Food Alerts from the active listings.
5. The system saves the updated active listings.
6. The system displays the remaining available Food Alerts that match the student's search criteria.

Alternative Flows:
- 3a. A Food Alert has not reached its expiration time. The Food Alert remains in the active listings.
- 3b. A Food Alert has no recorded expiration time. The system keeps the Food Alert in the active listings.
- 3c. No Food Alerts have expired. The active listings remain unchanged, and the system continues processing the search.

Postconditions:
- Expired Food Alerts are removed from the active listings.
- Unexpired Food Alerts remain available to students.
- The removal of expired Food Alerts is persisted across application sessions.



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

### Use Case 7: View Reports

Primary Actor: UofT Student

Preconditions:
- The Food Alert exists in the active listings.
- The student can access the Food Alert details.

Trigger: The student selects a Food Alert to view its details.

Main Success Scenario:

1. The student selects a Food Alert from the active listings.
2. The system retrieves all reports associated with the selected Food Alert.
3. The system displays the Food Alert details.
4. The system displays the Food Alert status as "Reported".
5. The system displays the associated reports, including their reasons, custom descriptions when applicable, and submission times.
6. The student reviews the reports to stay informed about the current food availability.

Alternative Flows:
- 2a. No reports are associated with the selected Food Alert. The system displays "No reports yet."

Postconditions:
- The student can view the existing reports associated with the Food Alert.
- The original Food Alert information and report records remain unchanged.

---

## Minimal Viable Product (MVP) 

| Use case lead | MVP Use Case |
|-------------|--------------|
| Lucy | Filter and search for events |
| Yuchen | Receive & Manage Personalized notification |
| Cynthia | Create and publish an event |
| Anna | Report Food Alerts, View Reports, and Automatically Expire Food Alerts |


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
The entity includes information about a report submitted by a user, including the 
report reason, an optional custom description, and the time the report is submitted.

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

## Design Diagrams

### UML Class Diagram

UML Class Diagram of all entities in the project:

![Entity Class Diagram](diagrams/entity-diagram.png)

UML of the Browse Food use case:
![browse-food-uml.png](diagrams/browse-food-uml.png)

### Sequence Diagrams
Browse Food use case:
![browse_food_sequence.png](diagrams/browse_food_sequence.png)
---

## How to Run

To run the program, to have correct access to the HeiGIT API, refer to the API section for obtaining an API key.
Configure the `ORS_API_KEY` environment variable in the IntelliJ run configuration.
Make sure you have the required tools listed in [pom.xml](pom.xml). 
Then, navigate to [MainViewPreview.java](src/main/java/view/MainViewPreview.java). The program could be run from right clicking and selecting run from this file.

---
