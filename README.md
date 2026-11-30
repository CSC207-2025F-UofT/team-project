# Journeye

## Team Information

### Team Members

- Andrei Berzin
- Preston Cai
- Sebastian Cooper-Giannotta
- Tymofiy Spektor

---

## Project Description

### Domain

[Project description]

---

## User Stories

### User Story 1
As a user, I want to automatically generate my travel history by uploading travel photos.

### User Story 2
As a user, I want to split and merge automatically generated trips in order to resolve inaccuracies in trip generation.

### User Story 3
As a user, I want to visualize my travels on an interactive map so that I can explore my past trips geographically.

### User Story 4
As a user, I want to view analytics regarding my travel history in order to understand my patterns and preferences.

---

## Use Cases

### Use Case 1
- **Name:** Import Photos
- **Primary actor:** User uploading their photos
- **Preconditions:**
  - One or more valid directories have been selected.
  - No exclusion location has been specified, or the given exclusion location and distance are valid.
- **Trigger:** The user clicks the start import button.
- **Success outcome:** The photos are imported and sorted into trips, and the results and changes are displayed.
- **Main success scenario:**
  1. The user selects the images and directories they want to upload.
  2. The user (optionally) inputs a location and distance around it to exclude from trip sorting and generation.
  3. The system geocodes the inputted exclusion location into coordinates, if present.
  4. The system begins copying selected and discovered images into the storage directory and reading their metadata.
  5. The system displays import progress, showing the number of digested photos out of the total number of selected and discovered photos.
  6. The system begins reverse geocoding the imported photos, skipping photos without location metadata and swallowing failures.
  7. The system displays reverse geocoding progress, showing the number of geocodings out of the total number of successfully imported photos.
  8. The system saves the photo metadata with reverse geocode information to persistent storage.
  9. The system starts categorizing the photos with valid metadata, if any, into new or existing trips.
  10. The system writes the existing trip modifications and new trips to persistent storage.
  11. The system displays the final results of the import, including the number of successful imports and failed import paths, the number of successful, skipped, or failed geocodings, and the names of the trips generated or modified.
- **Extensions:**
  - **iii.** The geocode fails or returns no results.
    1. The system explains that the given exclusion location failed or had no results.
    2. The use case ends.
  - **iv.** An error occurs with reading or traversing the selected directories.
    1. The system explains that the import failed.
    2. The use case ends.
  - **viii.** The photo metadata fails to save to persistent storage.
    1. The system notifies the user that the photo metadata failed to save.
    2. The imported image files are cleaned up.
    3. The use case ends.
  - **ix.** The existing trip fetch fails.
    1. The system displays the same final results as in **xi.**, minus the trip-related information and without trying to create or modify any trips.
    2. The use case ends.
  - **x.** The write to persistent storage fails.
    1. The system displays the same final results as in **xi.**, minus the trip-related information, as no trip changes are saved.
    2. The use case ends.

### Use Case 2
- **Name:** Edit Existing Trips
- **Primary actor:** User viewing past trips
- **Preconditions:**
  - A valid archive is open.
  - There is at least one trip.
- **Trigger:** User selects a trip (on the map or inside the trips tab) and chooses how they want to edit it .
- **Success outcome:** If "Merge" is selected, the n selected trips are merged into one. If "Split" is selected, the chosen trip gets split into n trips based off the specified cutoffs. 
- **Main success scenario:**
  1. The user selects one or multiple trips.
  2. The user selects "Split" or "Merge"
  3. If "Split" is chosen, the user enters the desired cutoff points
    1. The System splits the chosen trip using the cutoffs, and updates the map.
    2. If Merge is chosen, the system merges the selected trips into one trip, and updates the map.
- **Extensions:** None

### Use Case 3
- **Name:** Explore Travel Map
- **Primary actor:** User viewing the map
- **Preconditions:**
  - A valid archive is open.
- **Trigger:** The user clicks on the map tab.
- **Success outcome:** The user's travel history is displayed on a map.
- **Main success scenario:**
  1. The user clicks on the map tab.
  2. The system displays a map of the world with all their locations plotted.
  3. The system dynamically clusters and declusters locations as the user zooms in and out.
  4. The system displays the contained photos when the user clicks on a cluster.
- **Extensions:** None

### Use Case 4
- **Name:** Analyze Travel History
- **Primary actor:** User viewing the analytics
- **Preconditions:**
  - A valid archive is open.
- **Trigger:** The user clicks on the analytics tab.
- **Success outcome**: A tab opens up with options to analyze trips.
- **Main success scenario:**
  1. User select a trip from a dropdown menu, and it creates visualizations such as time elapsed, date ranges, all locations, famous landmarks, favourite photos
  2. User can choose analytics by country, year, etc. and see more summative information such as number of cities visited, number of trips, selected photos, etc.
- **Extensions:** None

---

## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Sebastian | Use Case 1 |
| Andrei | Use Case 2 |
| Tymofiy | Use Case 3 |
| Preston | Use Case 4 |

---

## Entities

### LocationInfo
Represents the information for a location including its city, county, state, country, and optionally a landmark (i.e. the Eiffel Tower).

### Location
Represents the specific latitude and longitude coordinates of a location, as well as its qualitative information.

### Photo
Represents a photo and its associated data such as time and location captured.

### Trip
Represents a past trip, containing a name, start date, end date, and a list of photo ids.

---

## API Usage

### OpenStreetMap
- **Documentation:** [Link](https://wiki.openstreetmap.org/wiki/API)
- **Usage:** Handles reverse-geocoding to resolve location names and information from latitude and longitude metadata in travel photos.

### Google Cloud Vision API
- **Documentation:** [Link](https://docs.cloud.google.com/vision/docs)
- **Usage:** Provides visual landmark detection for travel photos that are missing location metadata.

---

## Design Diagrams
### UML Class Diagram
### Sequence Diagrams

---

## How to Run
[Instructions for running the program.]

---

## Notes
[Any additional project information.]
