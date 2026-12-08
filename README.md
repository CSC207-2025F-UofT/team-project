# Roamly: Travel Planner & Journal

## Team Information

We are a team of four University of Toronto students building Roamly for CSC207: Software Design. Our goal is to apply Clean Architecture and SOLID to a practical, user-friendly travel planning and journaling application.

### Team Members

- Miki Wakabayashi Zheng
- Weiqi (Tommy) Shen
- Andrew Shen
- Jeff Tian

## Project Domain

**Travel planning and journaling.**

Roamly is a Java Swing desktop application that helps travellers organize their trips and record their experiences in one place. It supports users through each stage of a journey:

- **Before the trip:** create trips with destinations and dates, build a packing checklist and mark items as packed, schedule daily activities, discover recommended places to visit, check the weather forecast, and convert Canadian dollars into the local currency.
- **During the trip:** keep a journal for each trip. Write an entry for each day, attach up to 3 photos, and tag where it happened on a map.
- **After the trip:** revisit past trips and their journal entries, and export a trip's journal as a web page to keep or share.

Every user has their own account. Trips, packing lists, activities, and journal entries belong to the signed-in user, and users can only see and change their own data.

## User stories

| User story | Lead |
| --- | --- |
| **Write Daily Journal:** As a traveller, I want to write a journal entry for each day of my trip and attach up to 3 photos, so I can remember what I did. | Jeff Tian |
| **Journal Location Map:** As a traveller, I want to tag a journal entry with the place I visited and see it on a map, so I can remember where each memory happened. | Jeff Tian |
| **Export Trip Journal:** As a traveller, I want to export my trip's journal with its photos to a file, so I can keep it or share it outside the app. | Jeff Tian |
| **Weather Forecast:** As a traveller, I want to check the weather forecast for my destination, so that I can prepare for expected weather conditions. | Miki Wakabayashi Zheng |
| **Currency Conversion:** As a traveller, I want to convert Canadian dollars into my destination's local currency, so that I can estimate expenses during my trip. | Miki Wakabayashi Zheng |
| **Saved Trips and Memories:** As a traveller, I want to revisit previously saved trips and journal entries, so that I can look back on my travel experiences. | Miki Wakabayashi Zheng |
| **Packing Progress:** As a traveller, I want to mark checklist items as packed or unpacked, so that I can easily see what I have already prepared. | Miki Wakabayashi Zheng |
| **Trip Creation and Management:** As a traveller, I want to create and manage trips with destinations and travel dates, so that I can organize my travel plans in one place. | Weiqi Shen |
| **Packing Checklist Management:** As a traveller, I want to add and remove items from a packing checklist for each trip, so that I can keep track of everything I need to bring. | Weiqi Shen |
| **Activity Scheduling:** As a traveller, I want to schedule daily activities with locations and start and end times, so that I can organize my itinerary efficiently. | Weiqi Shen |
| **Activity Recommendations:** As a traveller, I want to see recommended places to visit at my destination and add them to my itinerary, so that I can discover things to do without researching on my own. | Weiqi Shen |
| **Account Registration:** As a traveller, I want to create a personal account using a username and password, so that I can save and manage my travel information. | Andrew Shen |
| **Account Login:** As a traveller, I want to log into my existing account, so that I can securely access my personalized travel information. | Andrew Shen |
| **Personalized Dashboard:** As a traveller, I want to access a dashboard after logging in, so that I can navigate between the different travel planning and journaling features. | Andrew Shen |

## Use cases

Every use case below is implemented and has unit tests for its interactor.

| # | Use case | Lead | MVP |
| --- | --- | --- | --- |
| 1 | Write Daily Journal Entry | Jeff Tian | MVP |
| 2 | Tag a Journal Entry with a Location | Jeff Tian | Later |
| 3 | Export a Trip's Journal | Jeff Tian | Later |
| 4 | View Weather Forecast | Miki Wakabayashi Zheng | |
| 5 | Convert Currency | Miki Wakabayashi Zheng | |
| 6 | View Saved Trips and Memories | Miki Wakabayashi Zheng | |
| 7 | Update Packing Progress | Miki Wakabayashi Zheng | |
| 8 | Create and Manage Trips | Weiqi Shen | |
| 9 | Manage Packing Checklist | Weiqi Shen | |
| 10 | Schedule Travel Activities | Weiqi Shen | |
| 11 | Account Registration | Andrew Shen | MVP |
| 12 | Account Login | Andrew Shen | MVP |
| 13 | Access Personalized Dashboard | Andrew Shen | MVP |
| 14 | Get Activity Recommendations | Weiqi Shen | Later |

### Use Case 1: Write Daily Journal Entry (MVP)

**Lead:** Jeff Tian

**Related User Story:** Write Daily Journal

- **Actor:** Traveller
- **Precondition:** The user is logged in and has created a trip.
- **Main flow:**
  1. The user opens a trip's journal, either from the dashboard's Travel Journal or with the **Journal** button on a trip in My Trips.
  2. The user picks a date during the trip, writes the entry, and optionally attaches up to 3 photos (jpg, jpeg, png, gif).
  3. The user clicks Save Entry.
  4. The system copies the photos into app storage, saves the entry for that trip and date, and confirms with "Saved your entry for <date>."
- **Alternative flows:**
  - The date is outside the trip: show "Pick a date between <start> and <end>."
  - The text is empty: show "Write something before saving."
  - The user picks a 4th photo: the Add photo button is disabled; the interactor also rejects more than 3.
  - A file is not a supported image: show "<file> is not a supported image (jpg, jpeg, png, gif)."
  - A photo cannot be copied: show "Could not save photo <file>."
  - The trip belongs to another user: show "You cannot write in another user's journal."
  - The date already has an entry: replace it and show "Updated your entry for <date>."
- **Postcondition:** The entry and its photos are saved under the trip and are still there after restarting the app.
- **Status:** Implemented.
- **Tests:** `WriteJournalEntryInteractorTest` (every flow above), `JournalEntryTest`, `FileJournalDataAccessObjectTest`, `FilePhotoStorageTest`.

### Use Case 2: Tag a Journal Entry with a Location (later)

**Lead:** Jeff Tian

**Related User Story:** Journal Location Map

- **Actor:** Traveller
- **Precondition:** The user has opened a trip's journal (Use Case 1).
- **Main flow:**
  1. The user types a place name (for example "CN Tower, Toronto") into the Location field and clicks Find.
  2. The system looks up the place with the Geoapify Geocoding API and gets its full name and coordinates.
  3. The system shows the full place name and a map preview with a marker, using the Geoapify Static Maps API.
  4. The user clicks Save Entry.
  5. The system saves the location with the entry and confirms with "Saved your entry for <date>."
- **Alternative flows:**
  - The Location field is empty when the user clicks Find: show "Type a place to search for."
  - The place cannot be found: show "Could not find <place>." The entry's location does not change.
  - The map service cannot be reached: show "Could not reach the map service." The entry can still be saved without a location.
  - The place is found but its map cannot be drawn: tag the entry anyway and show "Map preview unavailable."
  - No Geoapify API key is set: show "Location search is unavailable: no Geoapify API key is set." The rest of the journal still works.
  - A search fails after a place was already found: show the error and keep the earlier place.
  - The entry already has a location: the new one replaces it. The user can also click Remove location to clear it.
- **Postcondition:** The entry stores the place name and coordinates, even after restarting the app, and the place appears in the exported journal (Use Case 3) with a link to OpenStreetMap.
- **Status:** Implemented.
- **Tests:** `SearchLocationInteractorTest`, `GeoapifyMapGatewayTest` (uses a local HTTP fixture), and `LocationTest`. The optional `GeoapifyMapGatewayIT` calls the live API.

### Use Case 3: Export a Trip's Journal (later)

**Lead:** Jeff Tian

**Related User Story:** Export Trip Journal

- **Actor:** Traveller
- **Precondition:** The user has opened a trip's journal (Use Case 1).
- **Main flow:**
  1. The user clicks Export Journal.
  2. The user picks where to save the file.
  3. The system writes an HTML file with every entry for the trip in date order, including each entry's text, location and photos. The photos are copied into a folder next to the file.
  4. The system confirms with "Exported <n> entries to <file>."
- **Alternative flows:**
  - The trip has no journal entries: show "This trip has no journal entries to export."
  - The chosen file already exists: ask the user whether to replace it.
  - A photo file is missing from app storage: leave that photo out and export the rest.
  - The file cannot be written: show "Could not export the journal."
- **Postcondition:** An HTML file titled with the trip's destination and dates, plus a photos folder, exist at the chosen location and open in a web browser. The saved journal in the app is unchanged.
- **Design note:** The interactor depends on a `JournalExporter` interface, and the HTML exporter is one implementation, so another format (such as PDF) can be added later without changing the interactor.
- **Status:** Implemented. Each entry's location (Use Case 2) is included with a link to OpenStreetMap.
- **Tests:** `ExportJournalInteractorTest` (every flow above, with a fake exporter), `HtmlJournalExporterTest`.

**Journal design:** the three journal use cases share one `JournalGateway` (stored in `data/journal.json`) and one `JournalViewModel`, and check trips through the team's `TripGateway`, the same way the packing checklist and activity scheduling use cases do.

### Use Case 4: View Weather Forecast

**Lead:** Miki Wakabayashi Zheng

**Related User Story:** Weather Forecast

- **Actor:** Traveller
- **Precondition:** The user is logged in.
- **Main flow:**
  1. The user opens Weather from the dashboard.
  2. The user types a city (or picks one of the suggested cities) and clicks Get Weather.
  3. The system finds the city's coordinates and retrieves a 7-day forecast from the Open-Meteo API.
  4. The system shows today's weather and the daily high and low temperatures, conditions, and chance of precipitation.
- **Alternative flows:**
  - The city field is empty: show "Please enter a city."
  - The city cannot be found or the service cannot be reached: show "Unable to retrieve the weather forecast."
  - The service returns no forecast: show "Weather information is unavailable."
- **Status:** Implemented.
- **Tests:** `WeatherForecastInteractorTest`, `OpenMeteoWeatherGatewayTest` (local HTTP fixture). The optional `OpenMeteoWeatherGatewayIT` calls the live API.

### Use Case 5: Convert Currency

**Lead:** Miki Wakabayashi Zheng

**Related User Story:** Currency Conversion

- **Actor:** Traveller
- **Precondition:** The user is logged in.
- **Main flow:**
  1. The user opens the Currency Converter from the dashboard.
  2. The user enters an amount in CAD and selects a target currency.
  3. The system retrieves the exchange rate from the Frankfurter API.
  4. The system shows the converted amount and the exchange rate.
- **Alternative flows:**
  - The amount is not a valid number: show "Please enter a valid amount."
  - The exchange rate cannot be retrieved: show "Unable to retrieve the exchange rate."
  - The result is too large to show: show "Converted amount is too large."
- **Status:** Implemented.
- **Tests:** `CurrencyConversionInteractorTest`, `FrankfurterCurrencyGatewayTest` (local HTTP fixture). The optional `FrankfurterCurrencyGatewayIT` calls the live API.

### Use Case 6: View Saved Trips and Memories

**Lead:** Miki Wakabayashi Zheng

**Related User Story:** Saved Trips and Memories

- **Actor:** Traveller
- **Precondition:** The user is logged in.
- **Main flow:**
  1. The user opens My Trips and selects the **History & Memories** tab.
  2. The system shows the user's trips, split into Upcoming and Past Trips.
  3. The user clicks Trip Overview (upcoming) or View Memories (past) on a trip.
  4. The system shows the trip's details and its journal entries, with their text and photos.
- **Alternative flows:**
  - The user has no trips in the selected list: show "No past trips yet." or "No upcoming trips yet."
  - The selected trip has no journal entries: show the trip details with an empty journal section.
  - The trips cannot be loaded: show "Unable to load saved trips."
- **Status:** Implemented.
- **Tests:** `ViewSavedTripsInteractorTest`, `ViewTripMemoriesInteractorTest`.

### Use Case 7: Update Packing Progress

**Lead:** Miki Wakabayashi Zheng

**Related User Story:** Packing Progress

- **Actor:** Traveller
- **Precondition:** The user has created a trip.
- **Main flow:**
  1. The user opens a trip's packing list from My Trips.
  2. The system shows each item and whether it is packed.
  3. The user marks an item as packed or unpacked.
  4. The system saves the item's status and updates the checklist and progress.
- **Alternative flows:**
  - The checklist is empty: show a message that no items have been added yet.
  - The item no longer exists: show "Packing item not found."
  - The trip belongs to another user: show "You cannot modify another user's trip."
- **Status:** Implemented.
- **Tests:** `TogglePackingStatusInteractorTest`.

### Use Case 8: Create and Manage Trips

**Lead:** Weiqi Shen

**Related User Story:** Trip Creation and Management

- **Actor:** Traveller
- **Precondition:** The user is logged in.
- **Main flow:**
  1. The user clicks **New trip** on the dashboard.
  2. The user enters a destination, start date, and end date, and clicks Create Trip.
  3. The system validates the information, saves the trip under the user's account, and opens My Trips.
  4. From My Trips, the user can edit a trip's destination and dates, or delete the trip.
- **Alternative flows:**
  - The destination is missing, or the end date is before the start date: show an error and do not save.
  - The user has no trips: show an empty list.
  - Deleting a trip also deletes its packing items and activities.
- **Status:** Implemented.
- **Tests:** `CreateTripInteractorTest`, `GetTripsInteractorTest`, `UpdateTripInteractorTest`, `DeleteTripInteractorTest`, `TripTest`, `FileTripDataAccessObjectTest`.

### Use Case 9: Manage Packing Checklist

**Lead:** Weiqi Shen

**Related User Story:** Packing Checklist Management

- **Actor:** Traveller
- **Precondition:** The user has created a trip.
- **Main flow:**
  1. The user opens a trip's packing list from My Trips.
  2. The system shows the trip's packing items.
  3. The user enters an item name and quantity and clicks Add Item.
  4. The system saves the item to the trip's checklist and shows it.
  5. The user can edit or delete an existing item.
- **Alternative flows:**
  - The item name is empty: show an error and do not save.
  - The checklist has no items: show an empty checklist.
  - The trip belongs to another user: show "You cannot modify another user's trip."
- **Status:** Implemented.
- **Tests:** `CreatePackingItemInteractorTest`, `GetPackingItemsInteractorTest`, `UpdatePackingItemInteractorTest`, `DeletePackingItemInteractorTest`, `PackingItemTest`, `FilePackingDataAccessObjectTest`.

### Use Case 10: Schedule Travel Activities

**Lead:** Weiqi Shen

**Related User Story:** Activity Scheduling

- **Actor:** Traveller
- **Precondition:** The user has created a trip.
- **Main flow:**
  1. The user opens a trip's activities from My Trips.
  2. The user clicks **+ Add Activity** and enters a name, date, start time, end time, location, and description. The date starts on today if it is during the trip, otherwise on the trip's first day.
  3. The system validates the activity and checks that it falls within the trip dates.
  4. The system saves the activity and shows the itinerary in chronological order.
  5. The user can edit or delete an activity.
- **Alternative flows:**
  - The name is empty, or the end time is not after the start time: show an error and do not save.
  - The date is outside the trip: show "Activity date must be within the trip dates."
  - The trip belongs to another user: show "You cannot modify another user's trip."
- **Status:** Implemented.
- **Tests:** `CreateActivityInteractorTest`, `GetActivitiesInteractorTest`, `UpdateActivityInteractorTest`, `DeleteActivityInteractorTest`, `ActivityTest`, `FileActivityDataAccessObjectTest`.

### Use Case 11: Account Registration (MVP)

**Lead:** Andrew Shen

**Related User Story:** Account Registration

- **Actor:** Traveller
- **Precondition:** The user is not logged in.
- **Main flow:**
  1. The user clicks Create Account on the login screen.
  2. The user enters a username, password, and password confirmation.
  3. The system validates the information and checks that the username is not taken.
  4. The system creates the account, storing a hash of the password rather than the password itself.
  5. The system confirms with "Account created successfully!" and returns to the login screen.
- **Alternative flows:**
  - A required field is empty: ask the user to complete it.
  - The username already exists: ask for a different username.
  - The passwords do not match: show an error.
  - The account cannot be saved: show an error.
- **Postcondition:** A new account exists and can be used to log in.
- **Status:** Implemented.
- **Tests:** `RegisterInteractorTest`, `FileUserDataAccessObjectTest`, `PasswordHasherTest`.

### Use Case 12: Account Login (MVP)

**Lead:** Andrew Shen

**Related User Story:** Account Login

- **Actor:** Traveller
- **Precondition:** The user has a registered account.
- **Main flow:**
  1. The user enters their username and password and clicks Sign in.
  2. The system looks up the account and checks the password against the stored hash.
  3. The system starts a session for the user and opens their dashboard.
- **Alternative flows:**
  - The username or password is empty: ask the user to complete it.
  - The username or password is incorrect: show an error.
  - The account information cannot be read: show an error.
- **Postcondition:** The user is signed in and can access their own travel information.
- **Status:** Implemented.
- **Tests:** `LoginInteractorTest`, `SessionManagerTest`.

### Use Case 13: Access Personalized Dashboard (MVP)

**Lead:** Andrew Shen

**Related User Story:** Personalized Dashboard

- **Actor:** Traveller
- **Precondition:** The user has logged in.
- **Main flow:**
  1. The system shows a dashboard that welcomes the user by name.
  2. The dashboard links to My Trips, Travel Journal, Weather, Currency Converter, and New trip.
  3. The user picks a feature and the system opens it for the signed-in user.
- **Alternative flows:**
  - The user clicks Sign out: the system ends the session, clears every screen's user data, and returns to the login screen.
  - A screen is opened without a signed-in user: the system returns to the login screen.
- **Postcondition:** The user can move between features, and only sees their own data.
- **Status:** Implemented.
- **Tests:** `AppBuilderTest` (every screen is added, and signing out clears every feature).

### Use Case 14: Get Activity Recommendations (later)

**Lead:** Weiqi Shen

**Related User Story:** Activity Recommendations

- **Actor:** Traveller
- **Precondition:** The user has opened a trip's activities (Use Case 10).
- **Main flow:**
  1. The user clicks **Discover Activities**.
  2. The user picks a category (For You, Top Rated, Restaurants, Art & Museums, Nature & Parks, Culture & Landmarks) or types their own search.
  3. The system searches the Google Places API for matching places at the trip's destination.
  4. The system shows up to 10 places, best first by rating and number of reviews, with a photo, category, address, and rating.
  5. The user clicks **Add to Trip** on a place. The system opens the activity form filled in with the place's name and address.
  6. The user confirms the date and times. The system saves it through Use Case 10's create-activity interactor and returns to the itinerary.
- **Alternative flows:**
  - The trip is not found or belongs to another user: show an error and do not search.
  - No Google Places API key is set: show "Unable to load activity recommendations: no Google Places API key is set." The rest of the app still works.
  - The service cannot be reached or returns no data: show "Unable to load activity recommendations."
  - The activity form is invalid or the date is outside the trip: show the same errors as Use Case 10.
- **Design note:** adding a place reuses Activity Scheduling's existing `CreateActivityController` rather than writing a second way to save activities.
- **Status:** Implemented.
- **Tests:** `GetRecommendationsInteractorTest`.

## Entities

- **User:** `userId`, `username`, `passwordHash`. Methods: `getUserId`, `getUsername`, `getPasswordHash`.
- **Trip:** `tripId`, `userId`, `destination`, `startDate`, `endDate` (cannot be before `startDate`). Methods: getters, `isWithinTripDates(date)`, `dateDuringTrip(date)` (returns the date if it is during the trip, otherwise the first day).
- **PackingItem:** `itemId`, `tripId`, `name`, `quantity`, `packed`. Methods: getters, `isPacked`, `setPacked`.
- **Activity:** `activityId`, `tripId`, `name`, `date`, `startTime`, `endTime` (must be after `startTime`), `location`, `description`. Methods: getters.
- **RecommendedActivity:** `placeId`, `name`, `address`, `category`, `description`, `rating`, `reviewCount`, photo details. Methods: getters, `hasPhoto`, `getRecommendationScore` (used to rank places).
- **JournalEntry:** `tripId`, `date`, `text` (cannot be blank), `photoPaths` (at most 3), `location` (optional). Methods: `addPhotoPath`, `getPhotoPaths`, `setLocation`.
- **Location:** `name`, `latitude`, `longitude`. Methods: `getName`, `getLatitude`, `getLongitude`.

## Design

The code follows Clean Architecture, with one package per layer:

- `entity`: the business objects above. They depend on nothing else.
- `use_case`: one interactor per use case, with its input and output data, its input and output boundaries, and the gateway interfaces it needs (such as `TripGateway`). Interactors never touch Swing, files, or HTTP.
- `interface_adapter`: a controller, presenter, and view model for each use case.
- `view`: the Swing screens. A view calls its controller and redraws when its view model changes.
- `data_access`: the gateway implementations, which use JSON files and the external APIs.
- `app`: `Main` and `AppBuilder`, the only place that knows about every layer.

`AppBuilder` creates each feature and connects the screens. It has one method per feature (`addTripManagement`, `addJournal`, and so on), and each method sets up that feature's interactors, presenters, controllers, and views, its navigation, and what to clear when the user signs out. `Main` lists the features in order:

```java
new AppBuilder(Paths.get("data"))
        .addLoginAndRegister()
        .addTripManagement()
        .addPackingChecklist()
        // ...
        .addDashboard()
        .build()
        .setVisible(true);
```

Design patterns used:

- **Builder:** `AppBuilder` puts the application together one feature at a time.
- **Observer:** views listen to their view models through `PropertyChangeListener`.
- **Strategy and dependency inversion:** interactors depend on interfaces such as `JournalExporter`, `MapGateway`, and `PlacesGateway`. Tests swap in fakes, and another export format could be added without changing the interactor.

## API Usage

Roamly uses four external APIs. Each one is called from a class in `data_access` behind an interface in `use_case`, so interactors can be tested without the internet.

### 1. Geoapify Geocoding and Static Maps APIs

**Documentation:** https://apidocs.geoapify.com/docs/geocoding/ (Geocoding) and https://apidocs.geoapify.com/docs/maps/static/ (Static Maps)

**How it is used (Use Case 2):**
- The Geocoding API turns a place the user types into a journal entry (for example "CN Tower, Toronto") into its full name and coordinates.
- The Static Maps API draws a small map of that place with a marker, shown in the journal screen.
- Both calls are in `GeoapifyMapGateway`, behind the `MapGateway` interface.

**Status:** Called successfully. Requires a free API key (see Running the Project).

### 2. Open-Meteo Weather and Geocoding APIs

**Documentation:** https://open-meteo.com/en/docs

**How it is used (Use Case 4):**
- The Open-Meteo geocoding API finds the coordinates of the city the user types.
- The forecast API returns a 7-day forecast for those coordinates: daily high and low temperatures, weather conditions, and chance of precipitation.
- Both calls are in `OpenMeteoWeatherGateway`, behind the `WeatherForecastGateway` interface.

**Status:** Called successfully. No API key needed. Automated tests cover city lookup, forecast parsing, and service errors with a local HTTP fixture.

### 3. Frankfurter Currency Exchange API

**Documentation:** https://frankfurter.dev/

**How it is used (Use Case 5):**
- Gets the current exchange rate from CAD to the currency the user selects, which the interactor uses to calculate the converted amount.
- The call is in `FrankfurterCurrencyGateway`, behind the `CurrencyConversionGateway` interface.

**Status:** Called successfully. No API key needed. Automated tests cover currency-pair requests, rate parsing, and service errors with a local HTTP fixture.

### 4. Google Places API (New)

**Documentation:** https://developers.google.com/maps/documentation/places/web-service/text-search

**How it is used (Use Case 14):**
- Text Search finds places matching a category or search term at the trip's destination, with their name, address, category, rating, number of reviews, and photos.
- Place Photos downloads a photo for each result.
- The search is in `GooglePlacesDataAccessObject`, behind the `PlacesGateway` interface. Photos are loaded by `GooglePlacePhotoService`.

**Status:** Called successfully. Requires an API key (see Running the Project).

## Persistence

Roamly saves data as JSON files in the `data/` folder, which is created when the app runs and is not committed to Git.

| Data | File |
| --- | --- |
| User accounts (unique user ID, username, and hashed password) | `data/users.json` |
| Trips | `data/trips.json` |
| Packing items and whether each is packed | `data/packing.json` |
| Scheduled activities | `data/activities.json` |
| Journal entries | `data/journal.json` |
| Journal photos (copied in when attached) | `data/photos/` |

Every trip stores its owner's user ID. Each interactor checks that the signed-in user owns the trip before reading or changing it. While the app runs, `SessionManager` holds the signed-in user's ID, and signing out clears it.

## Running the Project

### Prerequisites

- Java Development Kit (JDK) 11 or newer
- Apache Maven 3.9.0 or newer

### API keys

Two features need a free API key. Never commit a key to the repository. Set each key as an environment variable, then restart your editor or terminal. On Windows PowerShell:

```powershell
setx GEOAPIFY_API_KEY "your-geoapify-key"
setx GOOGLE_PLACES_API_KEY "your-google-places-key"
```

- `GEOAPIFY_API_KEY` turns on journal location search (Use Case 2). Get one at https://myprojects.geoapify.com.
- `GOOGLE_PLACES_API_KEY` turns on activity recommendations (Use Case 14). Create one in the Google Cloud console with the Places API (New) enabled.

Without a key the app still runs; only that feature shows a message saying it is unavailable.

### Running the application

```bash
mvn compile exec:java
```

### Running the tests

```bash
mvn test
```

The standard tests use local HTTP fixtures instead of the real APIs, so they run without internet access or keys. GitHub Actions runs `mvn clean verify` on every push and pull request.

To also check the live APIs (needs internet; set `GEOAPIFY_API_KEY` to include the map check):

```bash
mvn "-Dtest=*GatewayIT" test
```

## Screenshots

| | |
| --- | --- |
| ![Login](docs/screenshots/login.png) Sign in | ![Dashboard](docs/screenshots/dashboard.png) Dashboard |
| ![My Trips](docs/screenshots/my-trips.png) My Trips | ![Packing list](docs/screenshots/packing.png) Packing list |
| ![Activities](docs/screenshots/activities.png) Activity scheduling | ![Journal](docs/screenshots/journal.png) Travel journal |
| ![Trip memories](docs/screenshots/trip-memories.png) Trip overview and memories | ![Weather](docs/screenshots/weather.png) Weather forecast |
| ![Currency](docs/screenshots/currency.png) Currency converter | |

## Future work

- Warn when a new activity overlaps one already scheduled on the same day.
- Export the journal in other formats, such as PDF, by adding another `JournalExporter`.
- Show the destination's weather and currency straight from a trip, instead of typing the city and choosing the currency again.
- Store data in a shared online database so a user's trips are available on more than one computer.
