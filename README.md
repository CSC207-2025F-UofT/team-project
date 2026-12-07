# Letterboxd Clone

> This README is still in progress and will be updated as the project develops.

A Java Swing desktop application for discovering movies, maintaining a watchlist,
recording ratings and opinions, and exploring recommendations and viewing statistics.

## Team Members 
Aarit Dua  
Bayan Abou Rekbeh  
Benjamin Kaganovitch  
Christian Cavaliere  
Shariah Mirza  

## User Stories 
### As a user I want to ..
Search movies by title and select a result  
Save movies to watch, track watched movies, and record ratings and opinions  
Discover movies based on films I rated highly  
See a movie’s poster, title, year, genres, director, cast, and my watched status and rating  
See my highest-rated genre, total minutes watched, and minutes watched per month  

## MVP

Search for a movie, view its details, save it to a watchlist or viewing history,
and use saved ratings and activity to show basic recommendations and statistics.
Each teammate owns the corresponding feature above.

## Use Cases

### Use Case 1: Explore Movies (MVP, lead: Christian)

**Actor:** User

**Main flow:**
1. The user opens the Explore page.
2. The user enters all or part of a movie title and submits the search.
3. The app searches TMDB for matching movies.
4. The app shows the matching movies and their available poster, title, and release year.
5. The user selects a movie and chooses "View details".
6. The app loads the movie's full details and opens the details view.

**Alternative flows:**
- 2a. The user submits an empty or whitespace-only search: the app asks the user to enter a search query.
- 3a. TMDB cannot be reached or the request fails: the app shows an error and the user can try again.
- 3b. The search request is interrupted: the app reports the interruption and allows the user to search again.
- 4a. TMDB returns no matching movies: the app reports that no movies were found.

### Use Case 2: Watchlist (MVP, lead: Shariah)

**Actor:** User

**Main flow:**
1. The user opens the Watchlist page or chooses to add a movie from its details page.
2. The user enters or reviews the movie's rating (0.0 to 5.0), watched date (YYYY-MM-DD), and optional review.
3. The app validates the entry and saves it to the user's diary.
4. The app shows the saved movie with its title, release year, director, rating, watched date and review.
5. The user can refresh the watchlist, edit an existing entry or remove it.
6. When editing, the user can update the rating, review and watched date, including clearing the watched date.

**Alternative flows:**
- 2a. The entry has a missing or invalid rating: the app asks for a numeric rating from 0.0 to 5.0.
- 2b. The watched date is missing or is not in YYYY-MM-DD format: the app asks the user to enter a valid date.
- 2c. The watched date is before the movie's release year: the app rejects the date and asks for a later one.
- 3a. The movie is already saved: the app reports that the movie is already in the watchlist.
- 5a. The watchlist is empty: the app shows a message that the watchlist is currently empty.
- 5b. The user cancels removal: the app leaves the entry unchanged.
- 5c. The entry no longer exists: the app reports that the movie was not found.

### Use Case 3: Get Recommendations (MVP, lead: Benjamin Kaganovitch)

**Actor:** User

**Main flow:**
1. The user opens the Recommendations page and asks for recommendations.
2. The app finds the movies the user rated 4 stars or higher (up to their 5 best rated).
3. For each of those movies, the app looks up similar movies.
4. The app leaves out movies the user has already rated and lists each movie only once.
5. The app puts first the movies recommended by two or more favourites, then fills the rest by taking one movie from each favourite in turn, best rated favourite first.
6. The app shows the top 10, each with the favourite it came from ("because you liked ...").
7. The user can select a recommendation and click "View details" to open its info page.

**Alternative flows:**
- 2a. The user has not rated any movie 4 stars or higher: the app asks them to rate some movies 4 stars or higher first.
- 3a. The movie information cannot be loaded (for example, no internet connection): the app shows an error message and the user can try again.
- 4a. Every suggested movie has already been rated: the app says there are no new recommendations and suggests rating more movies.

**Scoring example:** a movie's score is the sum of the ratings of the favourites that recommended it.
Say the user rated *Arrival* 4 stars, *Interstellar* 4 stars and *Inception* 5 stars.

| Candidate | Recommended by | Score |
|---|---|---|
| *Contact* | *Arrival* (4) and *Interstellar* (4) | 4 + 4 = **8** |
| *Tenet* | *Inception* (5) only | **5** |

*Contact* ranks above *Tenet*: two favourites agreeing on it counts for more than one favourite, even the
highest-rated one. If two such movies have the same score, the one TMDB lists as more relevant comes first.
After those, the favourites take turns (*Inception*, then *Arrival*, then *Interstellar*, then *Inception* again),
so one favourite with a long list cannot fill all 10 slots.

**Caching (Proxy pattern):** `CachedRecommendationsDataAccessObject` implements the same data access interface
as the TMDB one and sits in front of it, remembering each movie's results. Asking again in the same session does
not call TMDB again (the four TMDB lookups went from about 400 ms to 0 ms). The interactor does not know the cache
is there; `AppBuilder` is the only place that chooses it.

### Use Case 4: View Movie Details (MVP, lead: Bayan)

**Actor:** User

**Main flow:**
1. The user selects a movie from Explore or Recommendations and chooses "View details".
2. The app loads the selected movie from TMDB.
3. The app shows the poster, title, release year, genres, director, cast, overview and runtime.
4. The app shows whether the movie is in the user's watchlist, whether it has been watched, and the saved rating.
5. If the movie is not in the watchlist, the user can choose "Add to Watchlist".
6. The app opens the entry form so the user can provide a rating, watched date and optional review.

**Alternative flows:**
- 1a. No movie is selected: the app asks the user to select a movie.
- 2a. The movie details cannot be loaded: the app shows an error and asks the user to try again.
- 2b. TMDB does not contain the selected movie: the app reports that the movie was not found.
- 6a. The rating or watched date is invalid, or the date is before the movie's release year: the app shows a validation message and keeps the form open.
- 6b. The movie was added to the watchlist in the meantime: the app reports that the movie is already saved.

### Use Case 5: View Stats (MVP, lead: Aarit Dua)

**Actor:** User

**Main flow:**
1. The user opens the Stats page and asks to refresh their statistics.
2. The app looks at every movie saved in the user's diary.
3. The app shows the number of movies watched, the average rating, the highest rated genre and the total minutes watched.
4. The app shows the minutes watched in each month, oldest month first.

**Alternative flows:**
- 2a. The user has no movies saved: the app shows zero movies and minutes, no highest rated genre, and a message that there are no dated entries yet.
- 3a. Two genres have the same average rating: the one with more movies wins; if they are still tied, the first alphabetically wins.
- 4a. A movie has no date watched: it counts toward the totals but not toward any month.

## Technology and API

- **Java 11**, **Swing**, and **Maven**.
- **[TMDB API](https://developer.themoviedb.org/docs/getting-started)** 


## How to Run

### Prerequisites

- Java 11 or newer
- Maven
- A TMDB API Read Access Token

### Setup

1. Clone the repository and open a terminal in the project directory.
2. Copy `.env.example` to `.env`.
3. Open `.env` and replace the empty value with your TMDB API Read Access Token:

   ```text
   TMDB_TOKEN=your_tmdb_read_access_token
   ```

   `.env` is ignored by Git, so the token will not be committed.

4. Download dependencies and verify the project:

   ```powershell
   mvn test
   ```

### Start the application

Open the project in an IDE such as IntelliJ IDEA or VS Code, make sure the project SDK is Java 11,
and run the `main` method in [`Main.java`](src/main/java/app/Main.java).

The application stores watchlist entries and ratings locally in the `data` directory.


## Design and Progress

### Architecture

The application follows a Clean Architecture-style structure:

- **Entities:** `Movie`, `Review`, and `Watchlist`
- **Use cases:** searching, movie details, watchlist management, recommendations, and statistics
- **Interface adapters:** controllers, presenters, view models, and state objects
- **Views:** Java Swing screens for Explore, movie details, the watchlist, recommendations, and statistics
- **Data access:** JSON storage for saved reviews and TMDB API access for movie information
- **Application assembly:** `AppBuilder` and `Main` construct and connect the components

The views communicate with use cases through controllers and boundaries. This keeps UI code separate from business rules and allows data sources to be replaced or tested independently.

### Design Decisions

- **JSON storage:** saved movies, ratings, reviews, dates, and watchlist entries are stored locally in `data/movies.json`.
- **TMDB integration:** movie searches and details are retrieved through the TMDB API using `TMDB_TOKEN`.
- **Proxy pattern:** `CachedRecommendationsDataAccessObject` caches TMDB recommendation results during the session.
- **Data Access Object pattern:** each data source implements interfaces such as `WatchlistDataAccessInterface`, `StatsDataAccessInterface`, and `MovieDetailsDataAccessInterface`.
- **Swing navigation:** a `CardLayout` and shared view-manager model switch between application screens.

### Progress

The Explore, Movie Details, Watchlist, Recommendations, and Stats use cases are implemented. Unit tests cover major use-case behavior, including validation, duplicate entries, missing movies, date handling, recommendation ordering, and JSON data access.

### Team Process

Our team communicates through Instagram and aims to respond within 24 hours. Decisions are made by majority vote. We resolve disagreements by discussing the issue, reaching a compromise, and consulting a TA or instructor if necessary. Each teammate is responsible for completing their feature on time and reporting delays or concerns.


