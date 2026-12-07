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

### Use Case 1: Explore Movies (MVP)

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


## Design and Progress


