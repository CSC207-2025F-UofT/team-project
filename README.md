# Sweater Weather

## Team Members
- Ginni Arun Kumar
- Sofiia Maksyuta
- Zahraa Badran
- Rie Campbell
- Carmen Teng

## Project Description
Sweater Weather is a desktop app that helps you decide what to wear. You keep a digital copy of your closet, and the app checks today's weather where you live and picks an outfit from your own clothes that suits the temperature. You can let it choose at random, or tell it the colours, style and layering you're in the mood for.

### Domain
Personal Productivity & Lifestyle / Fashion Technology

### System Overview
Each user creates an account with their name, a password, and their postal/zip code and country. The home page shows today's weather for that location.

Users build their closet by adding clothing items (tops and bottoms) with a name, type, colour, style, whether it is a layering piece, the range of weather it suits, and a picture. They can browse their closet as a grid, filtered by category.

To get dressed, a user can ask for a **random outfit** that fits today's weather, or a **personalized outfit** by answering a short questionnaire (top colour, bottom colour, style, and whether they want layers). If nothing in the closet fits, the app explains why it couldn't build an outfit. A random outfit can be regenerated if the user doesn't like it.

Accounts and closets are saved between sessions, so everything is still there the next time the user opens the app.

## User Stories
### User Story 1 (Wardrobe Management)
As a user, I want to add clothing items with a picture, colour, style and the weather they suit, so that I can keep a digital inventory of my closet.

### User Story 2 (Weather-Driven Random Outfit)
As a user, I want Sweater Weather to check my local weather and pick an outfit for me, so that I dress appropriately for today's temperature without having to think about it.

### User Story 3 (Personalized Outfit)
As a user, I want to choose the colours, style and layering I'm in the mood for, so that the recommended outfit matches my taste as well as the weather.

### User Story 4 (Account & Profile)
As a user, I want to sign up, log in, and update my name and location, so that my closet is private to me and the weather is always for where I live.

### User Story 5 (Closet Inventory Visualizer)
As a user, I want to view a grid of all the items in my closet, filtered by category (tops, bottoms), so that I can see what I have at a glance.

## Use Cases
### Use Case 1: Add Clothing Item
**Primary Actor:** User
**Preconditions:** The user is logged in and on the home page or in their closet.
**Trigger:** The user selects the "Add Item" button.
**Main Success Scenario:**
1. The system displays the form for adding a clothing item.
2. The user enters a name and chooses a category (Top or Bottom), type, colour and style.
3. The user says whether the item is a layering piece and selects the range of weather it suits.
4. The user chooses a picture of the item.
5. The user selects "Save".
6. The system saves the item to the user's closet and confirms it was added.

**Extensions:**
- **5a.** If the user selects "Cancel" or "Home", the system returns to the home page without adding the item. The use case ends.
- **6a.** If a required field is missing or invalid, the system shows an error and lets the user fix the form and save again.
- **6b.** If the picture can't be saved, the system asks the user to choose it again.

**Success Outcome:** The new item is saved in the user's closet and appears under its category.

### Use Case 2: Generate Random Outfit
**Primary Actor:** User
**Preconditions:** The user is logged in and on the home page.
**Trigger:** The user selects the "Random Outfit" button.
**Main Success Scenario:**
1. The system gets today's weather for the user's location.
2. The system finds the outfits in the user's closet that suit today's weather.
3. The system picks one of them at random.
4. The system displays the outfit along with today's weather.

**Extensions:**
- **1a.** If the weather can't be retrieved, the system shows an error and lets the user try again.
- **2a.** If the closet is empty, or no outfit suits today's weather, the system explains why it couldn't build an outfit. The use case ends.
- **4a.** If the user selects "Regenerate", the system picks a different random outfit for the same weather.

**Success Outcome:** The user sees a weather-appropriate outfit from their own closet.

### Use Case 3: Generate Personalized Outfit
**Primary Actor:** User
**Preconditions:** The user is logged in and on the home page.
**Trigger:** The user selects the "Personalized Outfit" button.
**Main Success Scenario:**
1. The system displays the outfit questionnaire. The colour and style options come from the items in the user's closet.
2. The user chooses a colour for the top and a colour for the bottom.
3. The user chooses a style.
4. The user chooses "Yes", "No", or "Choose for me" for layering.
5. The user submits the questionnaire.
6. The system uses today's weather and the user's answers to build an outfit from their closet.
7. The system displays the outfit.

**Extensions:**
- **5a.** If any question is unanswered, the system asks the user to answer every question before submitting.
- **6a.** If the weather can't be retrieved, the system shows an error and lets the user try again.
- **6b.** If no outfit matches the answers and today's weather, the system explains that it couldn't style the user with those choices and lets them change their answers.

**Success Outcome:** The user sees a weather-appropriate outfit that matches the choices they made.

### Use Case 4: Sign Up, Log In and Edit Profile
**Primary Actor:** User
**Preconditions:** The app is open.
**Trigger:** The user selects "Sign Up" or "Log In".
**Main Success Scenario:**
1. To sign up, the user enters their name, a username, a password (twice), and their postal/zip code and country.
2. The system checks that the location is real and creates the account.
3. The user logs in with their username and password.
4. The system opens the home page with today's weather for their location.
5. From "My Profile", the user can change their name or location, or log out.

**Extensions:**
- **2a.** If the username is taken, the passwords don't match, or the location isn't recognized, the system explains the problem and lets the user correct it.
- **3a.** If the username or password is wrong, the system shows an error and lets the user try again.

**Success Outcome:** The user is logged in to their own account, and the weather shown is for their location.

### Use Case 5: View Closet Inventory
**Primary Actor:** User
**Preconditions:** The user is logged in and on the home page.
**Trigger:** The user selects the "My Closet" button.
**Main Success Scenario:**
1. The system displays all the items in the user's closet as a grid of pictures.
2. The user selects a category: All, Tops, or Bottoms.
3. The system displays the items in that category.

**Extensions:**
- **1a.** If the closet is empty, the system says there are no items yet. The use case ends.
- **3a.** If the selected category is empty, the system says so, and the user can pick another category.

**Success Outcome:** The user sees the clothing in their closet, filtered by the category they chose.

## Minimum Viable Product (MVP)
Users can create an account, add and browse clothing in their digital closet, and get outfits suited to today's local weather.

| Use case | Owner |
|---|---|
| Add Clothing Item (+ home page) | Ginni Arun Kumar |
| Generate Random Outfit (+ questionnaire, weather API) | Zahraa Badran |
| Generate Personalized Outfit (outfit algorithm) | Sofiia Maksyuta |
| Sign Up, Log In and Edit Profile | Carmen Teng |
| View Closet Inventory (+ outfit display) | Rie Campbell |

## CLEAN ARCHITECTURE

<img width="1223" height="551" alt="Screenshot 2026-12-06 at 11 17 12 PM" src="https://github.com/user-attachments/assets/a9bae0c8-bfd1-42a2-a28e-7c92eb1c89c8" />

## UML DIAGRAM
<img width="1085" height="632" alt="Screenshot 2026-12-06 at 11 16 37 PM" src="https://github.com/user-attachments/assets/a6c0e431-e874-4c98-8e1b-6aa358127911" />




## Future Use Cases
- **Save Outfit** – save a generated outfit to a favourites list to wear another day.
- **Regenerate Personalized Outfit** – regenerate using the same questionnaire answers (regenerate currently works for random outfits).
- More categories (shoes, outerwear, accessories).

## API Usage
**API:** OpenWeatherMap ([Current Weather](https://openweathermap.org/current), [Geocoding](https://openweathermap.org/api/geocoding-api))

**How we use it:**
1. When a user signs up, the Geocoding API checks that their postal/zip code and country are real.
2. To get today's weather, the Geocoding API turns the user's postal/zip code into latitude and longitude, and the Current Weather API returns the temperature (°C) and condition (e.g. Clear, Rain, Snow) for that point.
3. The temperature is converted to a **warmth level** from −10 to 10 (one step per 2 °C, covering −10 °C to 30 °C; anything colder or warmer is capped). Each clothing item stores the warmth levels it suits, so the outfit generator can match clothes to the day.
4. Weather results are cached for 5 minutes per location (`CachingWeatherData`, a caching proxy), so moving between screens doesn't call the API again.

## Data Persistence
Data is saved locally as JSON in a `data/` folder (created on first run, not committed to git):
- `data/users.json` – accounts (passwords are stored hashed, never in plain text)
- `data/closet.json` – every user's clothing items
- `data/images/<username>/` – a copy of each clothing picture

## Running the App
**Requirements:** Java 11+, Maven, and a free [OpenWeatherMap API key](https://home.openweathermap.org/api_keys).

1. Set the API key as an environment variable named `OPENWEATHER_API_KEY`.
    - macOS/Linux: `export OPENWEATHER_API_KEY=your_key_here`
    - Windows (PowerShell): `$env:OPENWEATHER_API_KEY="your_key_here"`
    - IntelliJ: Run → Edit Configurations → Environment variables
2. Run `app.Main`.

**Tests:** `mvn test`

## Architecture
The project follows Clean Architecture. Source code is split into layers under `src/main/java`, and inner layers never import outer ones:

- `entity` – core objects (`ClothingItem`, `Outfit`, `WeatherData`, `User`)
- `use_case` – one package per use case (interactor, input/output boundaries and data, data-access interfaces)
- `interface_adapter` – controllers, presenters, states and view models
- `view` – Swing screens
- `data_access` – JSON storage, image storage, password hashing, and the OpenWeatherMap client
- `app` – `AppBuilder` wires everything together; `Main` starts the app

**Design pattern:** `CachingWeatherData` is a caching proxy around the weather API. It implements the same interface as `OpenWeatherData`, so the rest of the app doesn't know whether weather came from the cache or a live call. A new weather source could be added the same way, without changing any use case.
 
