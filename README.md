# Team Project
--------------------------------
# Project Name: Flicksy
## Team Information
### Team Members
- Mehal Patel 
- Grace Manurung
- Syaikha Faiza Arifin
- Yuxuan Lin
- Boao Li
- Zhanyuan Su
---
## Project Description
Our group is making a project where we create a movie finder application for people so that they could get an insight about a movie that they wanted to watch. It is 
also a platform where they can make their own watchlist as well as create a favourites list.
### Domain
entertainment
---
## User Stories
### User Story 1:
#### As a user of the movie finder I want to be able to search movies by their title so that I can look at its description, rating and other relevant information.  
### User Story 2:
#### As a user of the movie finder, I want to see the details regarding the searched movie so that I can review its synopsis, rating, release year, and cast to decide if I want to watch it.
### User Story 3:
#### As a user of the movie finder I want to have a watchlist so that I can save movies I plan to watch later.
### User Story 4:
#### As a user of the movie finder I want to add favourites so that I can easily find and keep track of the movies I like.
### User Story 5:
#### As a user of the movie finder, I want to views movie posters so that I can visually identify films.
### User Story 6:
#### As a user of the movie finder I want to see past comments or movie ratings so that I can look at other's opinion about the movie and also the overall rating of a movie.
### User Story 7:
#### As a user of the movie finder I want to have a watchlist page so that I can views my watchlist later.
### User Story 9:
#### As a user [type of user] I want to be able to log in/log out so that I can [some benefit]

---
## Use Cases
### Use Case 1
Use Case: Search a movie 

Primary actor: User entering the title and searching the movie 

Preconditions:

The user is logged in.
The user has typed the name of the movie in the text field.

Trigger: The user asks the system to search for the movie detail

Success outcome: The title has been found and the details regarding movies with the same title appears.

Main success scenario:

1. The user enters the movie title.
2. The system checks that the movie title exists.
3. The system displays a list of movies with the same/similar name along with their details.

Extensions:

1a. The user enters a blank title.
i. The system explains that a blank title is not allowed.
ii. The system does not display any movie details. 

2a. The movie is not found in the system.
i. The system explains that the movie is not found.
ii. The system does not display any movie details.

### Use Case 2
Use Case:View movie details

Primary actor:User who wants to views the details of a searched movie

Preconditions:

The user is logged in. 
The user has searched for a movie and is viewing the search results.
Trigger:The user clicks on a specific movie item.


Success outcome:The system displays the detailed information of the movie.

Main success scenario:

The user clicks on a movie item.
The system retrieves the movie details.
The system displays the synopsis, rating, year, and cast.

Extensions:

2a. The movie details cannot be retrieved.
The system displays an error message.

### Use Case 3
Use Case: Manage watchlist

Primary actor: User who wants to save a movie to watch later

Preconditions:

The user is logged in.
The user has searched for a movie and is viewing its details page.
Trigger: The user clicks the "Add to Watchlist" button.


Success outcome: The movie is saved to the user's watchlist and remains there after the user logs out and logs back in.

Main success scenario:

The user clicks the "Add to Watchlist" button on the movie details page.
The system checks that the movie is not already in the user's watchlist.
The system adds the movie to the user's watchlist and saves it.
The system displays a confirmation message that the movie was added.

Extensions:

2a. The movie is already in the user's watchlist.
The system explains that the movie is already in the watchlist.
The system does not add the movie again.

### Use Case 4
Use Case: Add a movie to favourites

Primary actor: User who wants to save a movie as one of their favourite movies.

Preconditions:
The user is logged in.
The user has searched for a movie and is viewing its details page.

Trigger: The user clicks the "Add to Favourites" button.

Success outcome: The movie is successfully added to the user's favourites list and remains there after the user logs out and logs back in.

Main success scenario:
The user clicks the "Add to Favourites" button on the movie details page.
The system checks whether the movie is already in the user's favourites list.
The system adds the movie to the user's favourites list and saves the changes.
The system displays a confirmation message that the movie has been added to favourites.

Extensions:

2a. The movie is already in the user's favourites list.
The system informs the user that the movie is already in their favourites.
The system does not add the movie again.

### Use Case 5
Use Case: View movie posters

Primary actor: User viewing search results or movie details

Preconditions:
The user is logged in.
The user has searched for a movie or selected a movie to views.

Trigger: The system loads the search results or the user opens a movie's details page.

Success outcome: The movie poster is retrieved and displayed clearly alongside the movie information.

Main success scenario:

The user searches for a movie or selects a movie from the list.
The system requests the movie poster image from the database/API.
The system displays the movie poster to the user.

Extensions:

2a. The movie poster is unavailable or fails to load.
The system displays a default placeholder image instead.

### Use Case 6
Use Case: View past comments and individual reviewer ratings

Primary actor: User who wants to read movie reviews and individual reviewer ratings

Precondition: 
The user is logged in
The user has searched for a movie and can views its poster

Trigger: User clicks on the movie poster

Success Outcome: The user can views the available comments and individual rating of the selected movie.

Main success scenario:
User clicks on the movie poster
The system retrieves the comments and ratings associated with the selected movie
The system displays the available comments and individual movie rating

Extensions:
2a. No comments or ratings are available for the selected movie
the system displays a message indicating that no comments or ratings are available
the system does not display any comments or ratings

3a. A reviewer has not provided an individual rating
The system displays the review without a rating or shows "Not rated"

### Use Case 7
Use Case: View watchlist

Primary actor: User who wants to see the movies they saved to watch later

Preconditions:

The user is logged in.
Trigger: The user clicks the "My Watchlist" button.


Success outcome: The system displays every movie in the user's watchlist with its poster and title, including movies saved before the user last logged out.

Main success scenario:

The user clicks the "My Watchlist" button.
The system retrieves the movies saved in the user's watchlist.
The system displays the poster and title of each movie.

Extensions:

2a. The user's watchlist is empty.
The system displays a message that the watchlist is empty.

3a. A movie poster is unavailable or fails to load.
The system displays "No poster" in place of the image and still shows the title.

(Add additional use cases as needed.)
---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case                                                       |
|-------------|--------------------------------------------------------------------|
| Mehal Patel | Use Case #1: Search a movie                                        |
| Grace Manurung | Use Case #6: Comments and Ratings                                  |
| Syaikha Faiza Arifin | Use Case #3 and #7: Manage a movie to watchlist and View Watchlist |
| Yuxuan Lin | Use Case #4: Add a movie to favourites                             |
| Frank Li | Use Case #2: View movie details                                    |
| Zhanyuan Su | Use Case#5：View movie posters                                      |
---
## Entities
### Entity 1: Movie
### Entity 2: User 
### Entity 3: Watchlist Movie

---
## API Usage
**API Name: TMDB API
**Documentation:** https://developer.themoviedb.org/reference/getting-started
**How it is used in the program:**
Our program heavily depends on the API, and it essentially serves as the foundation of our program. When a user searches 
a movie title, any information about the movie (title, release year, description, review, etc) is retrieved form the API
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

