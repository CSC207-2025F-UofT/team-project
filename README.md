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
#### As a user of the movie finder, I want to view movie posters so that I can visually identify films.
### User Story 6:
#### As a user of the movie finder I want to read individual feedbacks for a movie so that I know others opinions before deciding whether to watch it.
### User Story 7:
#### As a user of the movie finder I want to have a watchlist page so that I can view my watchlist later.
### User Story 8:
#### As a new user of the movie finder, I want to create an account so that I can access personalized features in movie finder.
### User Story 9:
#### As a user of the movie finder I want to be able to log in/log out so I can securely access my personal watchlist and favorites.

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

Primary actor:User who wants to view the details of a searched movie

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
The user has searched for a movie or selected a movie to view.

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
Use Case: View past comments and individual reviewer ratings.

Primary actor: User who wants to read movie reviews and individual reviewer ratings.

Precondition: 

The user is logged in.
The user has searched for a movie and is viewing the search results.

Trigger: User clicks "Reviews" button for a movie in the search results.

Success Outcome: The system displays the available reviews, including each reviewer's name, comment, and individual rating 
(if provided), in a popup window.

Main success scenario:

User clicks the "Reviews" button for a selected movie.
The system retrieves the comments and ratings associated with that movie from the TMDB API.
The system processes the retrieved reviews, including reviewer's name, comment, and rating, if available.
The system displays reviewer's name, comment, and individual rating, if available, in a popup window.

Extensions:

2a. No comments or ratings are available for the selected movie.
The system displays "No reviews" in the popup window.

2b. The reviews can't be retrieved from the TMDB API
The system displays an error message indicating that the reviews could not be retrieved.
The system doesn't display any reviews for the selected movie.

3a. A reviewer has not provided an individual rating.
The system displays the review without a rating or shows "Not rated".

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

### Use Case 8
Use Case: Sign up

Primary actor: New user who wants to create a Flicksy account.

Preconditions:

User is not logged in.
User is on Sign Up page.

Trigger: The user clicks "Sign Up" button after entering their account information.

Success outcome: A new user account is created successfully, and the user is redirected to the Login page.

Main success scenario:

User enters a username, password, and password confirmation.
User clicks "Sign Up" button
System checks whether the username is available, the fields are not empty, and the passwords match.
System creates a new account and saves the user's credentials.
System redirects the user to the Login page with their username pre-filled.

Extensions:

3a. The username already exists.
The system displays an error message indicating that the username is already taken
The user can enter a different username.

3b. The password and confirmation password do not match.
System displays an error message indicating that the passwords don't match.
The user can re-enter their passwords.

3c. The password is empty.
The system displays an error message indicating that the password cannot be empty.
The user can enter a valid password.

3d. The username is empty.
The system displays an error message indicating that the username cannot be empty.
The user can enter a valid username.

1a. The user decides not to create an account.
The user clicks the "Back to Login" button.
The system redirects the user to the Login page without creating an account.

### Use Case 9
Use case: Login and Logout

Primary actor: Registered user who wants to login or logout of Flicksy account.

Preconditions:
For login, the user has an existing account and is not currently logged in.
For logout, the user is currently logged in.

Trigger: The user clicks the "Login" button after entering their credentials or clicks the "Log out" button to end 
their session.

Success outcome: The user successfully logs in and is redirected to the Search page, or successfully logs out and is 
redirected to the Login page.

Main Success Scenario:

Login scenario:
The user enters their username and password.
The user clicks the "Login" button.
The system checks whether the username exists and the password is correct.
The system logs the user in and updates the current user session.
The system redirects the user to the Search page.

Logout scenario:
The user clicks the "Log out" button.
The system clears the current user session.
The system redirects the user to the Login page with their previous username pre-filled.

Extensions:

3a. The username does not exist.
The system displays an error message indicating that the account does not exist.
The user can enter a different username or create a new account.

3b. The password is incorrect.
The system displays an error message indicating that the password is incorrect.
The user can re-enter their password and try again.

1a. The user does not have an account.
The user clicks the "Sign Up" button.
The system redirects the user to the Sign Up page.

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
### Entity 4: Movie Feedback

---
## API Usage
**API Name: TMDB API
**Documentation:** https://developer.themoviedb.org/reference/getting-started
**How it is used in the program:**
Our program heavily depends on the API, and it essentially serves as the foundation of our program. When a user searches 
a movie title, any information about the movie (title, release year, description, review, etc) is retrieved form the API.
---
## Design Diagrams
### UML Class Diagram

## Sequence Diagrams

### ChangePassword 
```mermaid
sequenceDiagram
    actor User
    User ->> ChangePasswordInteractor : execute
    activate ChangePasswordInteractor
    ChangePasswordInteractor ->> ChangePasswordOutputBoundary : PrepareFailView
    activate ChangePasswordOutputBoundary
    ChangePasswordOutputBoundary ->> ChangePasswordPresenter : PrepareFailView
    activate ChangePasswordPresenter
    ChangePasswordPresenter ->> LoggedInViewModel : notifyPasswordChangeUpdate
    activate LoggedInViewModel
    LoggedInViewModel ->> LoggedInViewModelListener : passwordChanged
    activate LoggedInViewModelListener
    LoggedInViewModelListener -->> LoggedInViewModel : #32;
    deactivate LoggedInViewModelListener
    LoggedInViewModel -->> ChangePasswordPresenter : #32;
    deactivate LoggedInViewModel
    ChangePasswordPresenter -->> ChangePasswordOutputBoundary : #32;
    deactivate ChangePasswordPresenter
    ChangePasswordOutputBoundary -->> ChangePasswordInteractor : #32;
    deactivate ChangePasswordOutputBoundary
    ChangePasswordInteractor ->> UserFactory : create
    activate UserFactory
    UserFactory ->> User : new
    activate User
    User -->> UserFactory : #32;
    deactivate User
    UserFactory -->> ChangePasswordInteractor : #32;
    deactivate UserFactory
    ChangePasswordInteractor ->> ChangePasswordUserDataAccessInterface : changePassword
    activate ChangePasswordUserDataAccessInterface
    ChangePasswordUserDataAccessInterface -->> ChangePasswordInteractor : #32;
    deactivate ChangePasswordUserDataAccessInterface
    ChangePasswordInteractor ->> ChangePasswordOutputData : new
    activate ChangePasswordOutputData
    ChangePasswordOutputData -->> ChangePasswordInteractor : #32;
    deactivate ChangePasswordOutputData
    ChangePasswordInteractor ->> ChangePasswordOutputBoundary : PrepareSuccessView
    activate ChangePasswordOutputBoundary
    ChangePasswordOutputBoundary ->> ChangePasswordPresenter : PrepareSuccessView
    activate ChangePasswordPresenter
    ChangePasswordPresenter ->> LoggedInViewModel : notifyPasswordChangeUpdate
    activate LoggedInViewModel
    LoggedInViewModel ->> LoggedInViewModelListener : passwordChanged
    activate LoggedInViewModelListener
    LoggedInViewModelListener -->> LoggedInViewModel : #32;
    deactivate LoggedInViewModelListener
    LoggedInViewModel -->> ChangePasswordPresenter : #32;
    deactivate LoggedInViewModel
    ChangePasswordPresenter -->> ChangePasswordOutputBoundary : #32;
    deactivate ChangePasswordPresenter
    ChangePasswordOutputBoundary -->> ChangePasswordInteractor : #32;
    deactivate ChangePasswordOutputBoundary
    deactivate ChangePasswordInteractor
```
### CommentsAndRatings
```mermaid
sequenceDiagram
actor User
User ->> CommentsAndRatingsInteractor : execute
activate CommentsAndRatingsInteractor
CommentsAndRatingsInteractor ->> CommentsAndRatingsDataAccessInterface : getCommentsAndRatings
activate CommentsAndRatingsDataAccessInterface
CommentsAndRatingsDataAccessInterface ->> CommentsAndRatingsDataAccessObject : getCommentsAndRatings
activate CommentsAndRatingsDataAccessObject
CommentsAndRatingsDataAccessObject ->> GetMovieData : get
activate GetMovieData
GetMovieData ->> GetMovieData : executeRequest
activate GetMovieData
GetMovieData -->> GetMovieData : #32; 
deactivate GetMovieData
GetMovieData -->> CommentsAndRatingsDataAccessObject : #32; 
deactivate GetMovieData
CommentsAndRatingsDataAccessObject ->> FilmFeedback : new
activate FilmFeedback
FilmFeedback -->> CommentsAndRatingsDataAccessObject : #32; 
deactivate FilmFeedback
CommentsAndRatingsDataAccessObject -->> CommentsAndRatingsDataAccessInterface : #32; 
deactivate CommentsAndRatingsDataAccessObject
CommentsAndRatingsDataAccessInterface -->> CommentsAndRatingsInteractor : #32; 
deactivate CommentsAndRatingsDataAccessInterface
CommentsAndRatingsInteractor ->> CommentEntry : new
activate CommentEntry
CommentEntry -->> CommentsAndRatingsInteractor : #32; 
deactivate CommentEntry
CommentsAndRatingsInteractor ->> CommentsAndRatingsOutputData : new
activate CommentsAndRatingsOutputData
CommentsAndRatingsOutputData -->> CommentsAndRatingsInteractor : #32; 
deactivate CommentsAndRatingsOutputData
CommentsAndRatingsInteractor ->> CommentsAndRatingsOutputBoundary : prepareSuccessView
activate CommentsAndRatingsOutputBoundary
CommentsAndRatingsOutputBoundary ->> CommentsAndRatingsPresenter : prepareSuccessView
activate CommentsAndRatingsPresenter
CommentsAndRatingsPresenter ->> CommentsAndRatingsState : new
activate CommentsAndRatingsState
CommentsAndRatingsState -->> CommentsAndRatingsPresenter : #32; 
deactivate CommentsAndRatingsState
CommentsAndRatingsPresenter ->> CommentsAndRatingsViewModel : notifyStateChanged
activate CommentsAndRatingsViewModel
CommentsAndRatingsViewModel ->> CommentsAndRatingsViewModelListener : stateChanged
activate CommentsAndRatingsViewModelListener
CommentsAndRatingsViewModelListener -->> CommentsAndRatingsViewModel : #32; 
deactivate CommentsAndRatingsViewModelListener
CommentsAndRatingsViewModel -->> CommentsAndRatingsPresenter : #32; 
deactivate CommentsAndRatingsViewModel
CommentsAndRatingsPresenter -->> CommentsAndRatingsOutputBoundary : #32; 
deactivate CommentsAndRatingsPresenter
CommentsAndRatingsOutputBoundary -->> CommentsAndRatingsInteractor : #32; 
deactivate CommentsAndRatingsOutputBoundary
CommentsAndRatingsInteractor ->> CommentsAndRatingsOutputBoundary : prepareFailView
activate CommentsAndRatingsOutputBoundary
CommentsAndRatingsOutputBoundary ->> CommentsAndRatingsPresenter : prepareFailView
activate CommentsAndRatingsPresenter
CommentsAndRatingsPresenter ->> CommentsAndRatingsState : new
activate CommentsAndRatingsState
CommentsAndRatingsState -->> CommentsAndRatingsPresenter : #32; 
deactivate CommentsAndRatingsState
CommentsAndRatingsPresenter ->> CommentsAndRatingsViewModel : notifyStateChanged
activate CommentsAndRatingsViewModel
CommentsAndRatingsViewModel ->> CommentsAndRatingsViewModelListener : stateChanged
activate CommentsAndRatingsViewModelListener
CommentsAndRatingsViewModelListener -->> CommentsAndRatingsViewModel : #32; 
deactivate CommentsAndRatingsViewModelListener
CommentsAndRatingsViewModel -->> CommentsAndRatingsPresenter : #32; 
deactivate CommentsAndRatingsViewModel
CommentsAndRatingsPresenter -->> CommentsAndRatingsOutputBoundary : #32; 
deactivate CommentsAndRatingsPresenter
CommentsAndRatingsOutputBoundary -->> CommentsAndRatingsInteractor : #32; 
deactivate CommentsAndRatingsOutputBoundary
deactivate CommentsAndRatingsInteractor
```
### Detail
```mermaid
sequenceDiagram
actor User
User ->> DetailInteractor : execute
activate DetailInteractor
DetailInteractor ->> DetailDataAccessInterface : getMovieById
activate DetailDataAccessInterface
DetailDataAccessInterface ->> MovieDetailInteractorTest$3 : getMovieById
activate MovieDetailInteractorTest$3
MovieDetailInteractorTest$3 -->> DetailDataAccessInterface : #32; 
deactivate MovieDetailInteractorTest$3
DetailDataAccessInterface -->> DetailInteractor : #32; 
deactivate DetailDataAccessInterface
DetailInteractor ->> DetailOutputBoundary : prepareFailView
activate DetailOutputBoundary
DetailOutputBoundary ->> MovieDetailInteractorTest$2 : prepareFailView
activate MovieDetailInteractorTest$2
MovieDetailInteractorTest$2 -->> DetailOutputBoundary : #32; 
deactivate MovieDetailInteractorTest$2
DetailOutputBoundary -->> DetailInteractor : #32; 
deactivate DetailOutputBoundary
DetailInteractor ->> DetailDataAccessInterface : getNetflixUrl
activate DetailDataAccessInterface
DetailDataAccessInterface ->> MovieDetailDataAccessObject : getNetflixUrl
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> GetMovieData : get
activate GetMovieData
GetMovieData ->> GetMovieData : executeRequest
activate GetMovieData
GetMovieData -->> GetMovieData : #32; 
deactivate GetMovieData
GetMovieData -->> MovieDetailDataAccessObject : #32; 
deactivate GetMovieData
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractObjectBlock
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : readBalancedBlock
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractObjectBlock
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : readBalancedBlock
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractJsonString
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> DetailDataAccessInterface : #32; 
deactivate MovieDetailDataAccessObject
DetailDataAccessInterface -->> DetailInteractor : #32; 
deactivate DetailDataAccessInterface
DetailInteractor ->> DetailDataAccessInterface : getSimilarMovies
activate DetailDataAccessInterface
DetailDataAccessInterface ->> MovieDetailDataAccessObject : getSimilarMovies
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> GetMovieData : get
activate GetMovieData
GetMovieData ->> GetMovieData : executeRequest
activate GetMovieData
GetMovieData -->> GetMovieData : #32; 
deactivate GetMovieData
GetMovieData -->> MovieDetailDataAccessObject : #32; 
deactivate GetMovieData
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractResultObjects
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : readBalancedBlock
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractJsonDouble
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractJsonString
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractJsonString
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractJsonDouble
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractJsonString
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractJsonString
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> MovieDetailDataAccessObject : extractJsonString
activate MovieDetailDataAccessObject
MovieDetailDataAccessObject -->> MovieDetailDataAccessObject : #32; 
deactivate MovieDetailDataAccessObject
MovieDetailDataAccessObject ->> Movie : new
activate Movie
Movie -->> MovieDetailDataAccessObject : #32; 
deactivate Movie
MovieDetailDataAccessObject -->> DetailDataAccessInterface : #32; 
deactivate MovieDetailDataAccessObject
DetailDataAccessInterface -->> DetailInteractor : #32; 
deactivate DetailDataAccessInterface
DetailInteractor ->> DetailOutputData : new
activate DetailOutputData
DetailOutputData -->> DetailInteractor : #32; 
deactivate DetailOutputData
DetailInteractor ->> DetailOutputBoundary : prepareSuccessView
activate DetailOutputBoundary
DetailOutputBoundary ->> DetailPresenter : prepareSuccessView
activate DetailPresenter
DetailPresenter ->> DetailViewModel : notifyStateChanged
activate DetailViewModel
DetailViewModel -->> DetailPresenter : #32; 
deactivate DetailViewModel
DetailPresenter -->> DetailOutputBoundary : #32; 
deactivate DetailPresenter
DetailOutputBoundary -->> DetailInteractor : #32; 
deactivate DetailOutputBoundary
deactivate DetailInteractor
```
### DisplayWatchlist
```mermaid
sequenceDiagram
actor User
User ->> DisplayWatchlistInteractor : execute
activate DisplayWatchlistInteractor
DisplayWatchlistInteractor ->> DisplayWatchlistOutputBoundary : prepareFailView
activate DisplayWatchlistOutputBoundary
DisplayWatchlistOutputBoundary ->> DisplayWatchlistPresenter : prepareFailView
activate DisplayWatchlistPresenter
DisplayWatchlistPresenter ->> DisplayWatchlistViewModel : fireStateChanged
activate DisplayWatchlistViewModel
DisplayWatchlistViewModel ->> WatchlistViewModelListener : onWatchlistStateChanged
activate WatchlistViewModelListener
WatchlistViewModelListener -->> DisplayWatchlistViewModel : #32; 
deactivate WatchlistViewModelListener
DisplayWatchlistViewModel -->> DisplayWatchlistPresenter : #32; 
deactivate DisplayWatchlistViewModel
DisplayWatchlistPresenter -->> DisplayWatchlistOutputBoundary : #32; 
deactivate DisplayWatchlistPresenter
DisplayWatchlistOutputBoundary -->> DisplayWatchlistInteractor : #32; 
deactivate DisplayWatchlistOutputBoundary
DisplayWatchlistInteractor ->> DisplayWatchlistDataAccessInterface : getWatchlist
activate DisplayWatchlistDataAccessInterface
DisplayWatchlistDataAccessInterface ->> WatchlistDataAccessObject : getWatchlist
activate WatchlistDataAccessObject
WatchlistDataAccessObject -->> DisplayWatchlistDataAccessInterface : #32; 
deactivate WatchlistDataAccessObject
DisplayWatchlistDataAccessInterface -->> DisplayWatchlistInteractor : #32; 
deactivate DisplayWatchlistDataAccessInterface
DisplayWatchlistInteractor ->> MovieData : new
activate MovieData
MovieData -->> DisplayWatchlistInteractor : #32; 
deactivate MovieData
DisplayWatchlistInteractor ->> DisplayWatchlistOutputData : new
activate DisplayWatchlistOutputData
DisplayWatchlistOutputData -->> DisplayWatchlistInteractor : #32; 
deactivate DisplayWatchlistOutputData
DisplayWatchlistInteractor ->> DisplayWatchlistOutputBoundary : prepareSuccessView
activate DisplayWatchlistOutputBoundary
DisplayWatchlistOutputBoundary ->> RecordingDisplayPresenter : prepareSuccessView
activate RecordingDisplayPresenter
RecordingDisplayPresenter -->> DisplayWatchlistOutputBoundary : #32; 
deactivate RecordingDisplayPresenter
DisplayWatchlistOutputBoundary -->> DisplayWatchlistInteractor : #32; 
deactivate DisplayWatchlistOutputBoundary
deactivate DisplayWatchlistInteractor
```
### Favorite
```mermaid
sequenceDiagram
actor User
User ->> FavoriteInteractor : addFavorite
activate FavoriteInteractor
FavoriteInteractor ->> FavoriteOutputBoundary : prepareFailView
activate FavoriteOutputBoundary
FavoriteOutputBoundary ->> FavoritePresenter : prepareFailView
activate FavoritePresenter
FavoritePresenter ->> FavoriteState : new
activate FavoriteState
FavoriteState -->> FavoritePresenter : #32; 
deactivate FavoriteState
FavoritePresenter -->> FavoriteOutputBoundary : #32; 
deactivate FavoritePresenter
FavoriteOutputBoundary -->> FavoriteInteractor : #32; 
deactivate FavoriteOutputBoundary
FavoriteInteractor ->> FavoriteOutputBoundary : prepareFailView
activate FavoriteOutputBoundary
FavoriteOutputBoundary ->> FavoritePresenter : prepareFailView
activate FavoritePresenter
FavoritePresenter ->> FavoriteState : new
activate FavoriteState
FavoriteState -->> FavoritePresenter : #32; 
deactivate FavoriteState
FavoritePresenter -->> FavoriteOutputBoundary : #32; 
deactivate FavoritePresenter
FavoriteOutputBoundary -->> FavoriteInteractor : #32; 
deactivate FavoriteOutputBoundary
FavoriteInteractor ->> FavoriteOutputBoundary : prepareFailView
activate FavoriteOutputBoundary
FavoriteOutputBoundary ->> FavoritePresenter : prepareFailView
activate FavoritePresenter
FavoritePresenter ->> FavoriteState : new
activate FavoriteState
FavoriteState -->> FavoritePresenter : #32; 
deactivate FavoriteState
FavoritePresenter -->> FavoriteOutputBoundary : #32; 
deactivate FavoritePresenter
FavoriteOutputBoundary -->> FavoriteInteractor : #32; 
deactivate FavoriteOutputBoundary
FavoriteInteractor ->> FavoriteMovieDataAccessInterface : addFavorite
activate FavoriteMovieDataAccessInterface
FavoriteMovieDataAccessInterface ->> FavoriteDataAccessObject : addFavorite
activate FavoriteDataAccessObject
FavoriteDataAccessObject ->> FavoriteDataAccessObject : change
activate FavoriteDataAccessObject
FavoriteDataAccessObject ->> FavoriteDataAccessObject : load
activate FavoriteDataAccessObject
FavoriteDataAccessObject -->> FavoriteDataAccessObject : #32; 
deactivate FavoriteDataAccessObject
FavoriteDataAccessObject ->> FavoriteDataAccessObject : movieIds
activate FavoriteDataAccessObject
FavoriteDataAccessObject -->> FavoriteDataAccessObject : #32; 
deactivate FavoriteDataAccessObject
FavoriteDataAccessObject ->> FavoriteDataAccessObject : save
activate FavoriteDataAccessObject
FavoriteDataAccessObject -->> FavoriteDataAccessObject : #32; 
deactivate FavoriteDataAccessObject
FavoriteDataAccessObject ->> FavoriteDataAccessObject : ids -&gt;
activate FavoriteDataAccessObject
FavoriteDataAccessObject -->> FavoriteDataAccessObject : #32; 
deactivate FavoriteDataAccessObject
FavoriteDataAccessObject -->> FavoriteDataAccessObject : #32; 
deactivate FavoriteDataAccessObject
FavoriteDataAccessObject -->> FavoriteMovieDataAccessInterface : #32; 
deactivate FavoriteDataAccessObject
FavoriteMovieDataAccessInterface -->> FavoriteInteractor : #32; 
deactivate FavoriteMovieDataAccessInterface
FavoriteInteractor ->> FavoriteOutputBoundary : prepareFailView
activate FavoriteOutputBoundary
FavoriteOutputBoundary ->> FavoritePresenter : prepareFailView
activate FavoritePresenter
FavoritePresenter ->> FavoriteState : new
activate FavoriteState
FavoriteState -->> FavoritePresenter : #32; 
deactivate FavoriteState
FavoritePresenter -->> FavoriteOutputBoundary : #32; 
deactivate FavoritePresenter
FavoriteOutputBoundary -->> FavoriteInteractor : #32; 
deactivate FavoriteOutputBoundary
FavoriteInteractor ->> FavoriteOutputBoundary : prepareFailView
activate FavoriteOutputBoundary
FavoriteOutputBoundary ->> FavoritePresenter : prepareFailView
activate FavoritePresenter
FavoritePresenter ->> FavoriteState : new
activate FavoriteState
FavoriteState -->> FavoritePresenter : #32; 
deactivate FavoriteState
FavoritePresenter -->> FavoriteOutputBoundary : #32; 
deactivate FavoritePresenter
FavoriteOutputBoundary -->> FavoriteInteractor : #32; 
deactivate FavoriteOutputBoundary
FavoriteInteractor ->> FavoriteOutputData : new
activate FavoriteOutputData
FavoriteOutputData -->> FavoriteInteractor : #32; 
deactivate FavoriteOutputData
FavoriteInteractor ->> FavoriteOutputBoundary : prepareSuccessView
activate FavoriteOutputBoundary
FavoriteOutputBoundary ->> FavoritePresenter : prepareSuccessView
activate FavoritePresenter
FavoritePresenter ->> FavoriteState : new
activate FavoriteState
FavoriteState -->> FavoritePresenter : #32; 
deactivate FavoriteState
FavoritePresenter -->> FavoriteOutputBoundary : #32; 
deactivate FavoritePresenter
FavoriteOutputBoundary -->> FavoriteInteractor : #32; 
deactivate FavoriteOutputBoundary
deactivate FavoriteInteractor
```
### Login
```mermaid
sequenceDiagram
actor User
User ->> LoginInteractor : execute
activate LoginInteractor
LoginInteractor ->> LoginUserDataAccessInterface : existByName
activate LoginUserDataAccessInterface
LoginUserDataAccessInterface ->> InMemoryLoginUserDataAccessObject : existByName
activate InMemoryLoginUserDataAccessObject
InMemoryLoginUserDataAccessObject -->> LoginUserDataAccessInterface : #32; 
deactivate InMemoryLoginUserDataAccessObject
LoginUserDataAccessInterface -->> LoginInteractor : #32; 
deactivate LoginUserDataAccessInterface
LoginInteractor ->> LoginOutputBoundary : prepareFailView
activate LoginOutputBoundary
LoginOutputBoundary ->> LoginPresenter : prepareFailView
activate LoginPresenter
LoginPresenter ->> LoginViewModel : notifyStateChanged
activate LoginViewModel
LoginViewModel ->> LoginViewModelListener : stateChanged
activate LoginViewModelListener
LoginViewModelListener -->> LoginViewModel : #32; 
deactivate LoginViewModelListener
LoginViewModel -->> LoginPresenter : #32; 
deactivate LoginViewModel
LoginPresenter -->> LoginOutputBoundary : #32; 
deactivate LoginPresenter
LoginOutputBoundary -->> LoginInteractor : #32; 
deactivate LoginOutputBoundary
LoginInteractor ->> LoginUserDataAccessInterface : checkPassword
activate LoginUserDataAccessInterface
LoginUserDataAccessInterface ->> InMemoryLoginUserDataAccessObject : checkPassword
activate InMemoryLoginUserDataAccessObject
InMemoryLoginUserDataAccessObject -->> LoginUserDataAccessInterface : #32; 
deactivate InMemoryLoginUserDataAccessObject
LoginUserDataAccessInterface -->> LoginInteractor : #32; 
deactivate LoginUserDataAccessInterface
LoginInteractor ->> LoginOutputBoundary : prepareFailView
activate LoginOutputBoundary
LoginOutputBoundary ->> LoginPresenter : prepareFailView
activate LoginPresenter
LoginPresenter ->> LoginViewModel : notifyStateChanged
activate LoginViewModel
LoginViewModel ->> LoginViewModelListener : stateChanged
activate LoginViewModelListener
LoginViewModelListener -->> LoginViewModel : #32; 
deactivate LoginViewModelListener
LoginViewModel -->> LoginPresenter : #32; 
deactivate LoginViewModel
LoginPresenter -->> LoginOutputBoundary : #32; 
deactivate LoginPresenter
LoginOutputBoundary -->> LoginInteractor : #32; 
deactivate LoginOutputBoundary
LoginInteractor ->> LoginUserDataAccessInterface : get
activate LoginUserDataAccessInterface
LoginUserDataAccessInterface ->> UserDataAccessObject : get
activate UserDataAccessObject
UserDataAccessObject ->> User : new
activate User
User -->> UserDataAccessObject : #32; 
deactivate User
UserDataAccessObject -->> LoginUserDataAccessInterface : #32; 
deactivate UserDataAccessObject
LoginUserDataAccessInterface -->> LoginInteractor : #32; 
deactivate LoginUserDataAccessInterface
LoginInteractor ->> LoginOutputData : new
activate LoginOutputData
LoginOutputData -->> LoginInteractor : #32; 
deactivate LoginOutputData
LoginInteractor ->> LoginOutputBoundary : prepareSuccessView
activate LoginOutputBoundary
LoginOutputBoundary ->> LoginInteractorTest$1 : prepareSuccessView
activate LoginInteractorTest$1
LoginInteractorTest$1 -->> LoginOutputBoundary : #32; 
deactivate LoginInteractorTest$1
LoginOutputBoundary -->> LoginInteractor : #32; 
deactivate LoginOutputBoundary
deactivate LoginInteractor
```
### Logout
```mermaid
sequenceDiagram
actor User
User ->> LogoutInteractor : execute
activate LogoutInteractor
LogoutInteractor ->> LogoutOutputData : new
activate LogoutOutputData
LogoutOutputData -->> LogoutInteractor : #32; 
deactivate LogoutOutputData
LogoutInteractor ->> LogoutOutputBoundary : prepareSuccessView
activate LogoutOutputBoundary
LogoutOutputBoundary ->> LogoutPresenter : prepareSuccessView
activate LogoutPresenter
LogoutPresenter ->> LoggedInViewModel : notifyStateChanged
activate LoggedInViewModel
LoggedInViewModel ->> LoggedInViewModelListener : stateChanged
activate LoggedInViewModelListener
LoggedInViewModelListener -->> LoggedInViewModel : #32; 
deactivate LoggedInViewModelListener
LoggedInViewModel -->> LogoutPresenter : #32; 
deactivate LoggedInViewModel
LogoutPresenter ->> LoginViewModel : notifyStateChanged
activate LoginViewModel
LoginViewModel ->> LoginViewModelListener : stateChanged
activate LoginViewModelListener
LoginViewModelListener -->> LoginViewModel : #32; 
deactivate LoginViewModelListener
LoginViewModel -->> LogoutPresenter : #32; 
deactivate LoginViewModel
LogoutPresenter ->> ViewManagerModel : notifyViewChanged
activate ViewManagerModel
ViewManagerModel ->> ViewManagerModelListener : viewChanged
activate ViewManagerModelListener
ViewManagerModelListener -->> ViewManagerModel : #32; 
deactivate ViewManagerModelListener
ViewManagerModel -->> LogoutPresenter : #32; 
deactivate ViewManagerModel
LogoutPresenter -->> LogoutOutputBoundary : #32; 
deactivate LogoutPresenter
LogoutOutputBoundary -->> LogoutInteractor : #32; 
deactivate LogoutOutputBoundary
deactivate LogoutInteractor
```
### ManageWatchlist
```mermaid
sequenceDiagram
actor User
User ->> ManageWatchlistInteractor : add
activate ManageWatchlistInteractor
ManageWatchlistInteractor ->> ManageWatchlistDataAccessInterface : isInWatchlist
activate ManageWatchlistDataAccessInterface
ManageWatchlistDataAccessInterface ->> MemoryStore : isInWatchlist
activate MemoryStore
MemoryStore ->> MemoryStore : getWatchlist
activate MemoryStore
MemoryStore -->> MemoryStore : #32; 
deactivate MemoryStore
MemoryStore -->> ManageWatchlistDataAccessInterface : #32; 
deactivate MemoryStore
ManageWatchlistDataAccessInterface -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistDataAccessInterface
ManageWatchlistInteractor ->> ManageWatchlistOutputBoundary : prepareFailView
activate ManageWatchlistOutputBoundary
ManageWatchlistOutputBoundary ->> ManageWatchlistPresenter : prepareFailView
activate ManageWatchlistPresenter
ManageWatchlistPresenter ->> ManageWatchlistViewModel : fireStateChanged
activate ManageWatchlistViewModel
ManageWatchlistViewModel ->> ManageWatchlistViewModelListener : onManageWatchlistStateChanged
activate ManageWatchlistViewModelListener
ManageWatchlistViewModelListener -->> ManageWatchlistViewModel : #32; 
deactivate ManageWatchlistViewModelListener
ManageWatchlistViewModel -->> ManageWatchlistPresenter : #32; 
deactivate ManageWatchlistViewModel
ManageWatchlistPresenter -->> ManageWatchlistOutputBoundary : #32; 
deactivate ManageWatchlistPresenter
ManageWatchlistOutputBoundary -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistOutputBoundary
ManageWatchlistInteractor ->> WatchlistMovieFactory : create
activate WatchlistMovieFactory
WatchlistMovieFactory ->> WatchlistMovie : new
activate WatchlistMovie
WatchlistMovie -->> WatchlistMovieFactory : #32; 
deactivate WatchlistMovie
WatchlistMovieFactory -->> ManageWatchlistInteractor : #32; 
deactivate WatchlistMovieFactory
ManageWatchlistInteractor ->> ManageWatchlistDataAccessInterface : addToWatchlist
activate ManageWatchlistDataAccessInterface
ManageWatchlistDataAccessInterface ->> WatchlistDataAccessObject : addToWatchlist
activate WatchlistDataAccessObject
WatchlistDataAccessObject ->> WatchlistDataAccessObject : key -&gt;
activate WatchlistDataAccessObject
WatchlistDataAccessObject -->> WatchlistDataAccessObject : #32; 
deactivate WatchlistDataAccessObject
WatchlistDataAccessObject ->> WatchlistDataAccessObject : save
activate WatchlistDataAccessObject
WatchlistDataAccessObject -->> WatchlistDataAccessObject : #32; 
deactivate WatchlistDataAccessObject
WatchlistDataAccessObject -->> ManageWatchlistDataAccessInterface : #32; 
deactivate WatchlistDataAccessObject
ManageWatchlistDataAccessInterface -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistDataAccessInterface
ManageWatchlistInteractor ->> ManageWatchlistOutputData : new
activate ManageWatchlistOutputData
ManageWatchlistOutputData -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistOutputData
ManageWatchlistInteractor ->> ManageWatchlistOutputBoundary : prepareSuccessView
activate ManageWatchlistOutputBoundary
ManageWatchlistOutputBoundary ->> RecordingManagePresenter : prepareSuccessView
activate RecordingManagePresenter
RecordingManagePresenter -->> ManageWatchlistOutputBoundary : #32; 
deactivate RecordingManagePresenter
ManageWatchlistOutputBoundary -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistOutputBoundary
deactivate ManageWatchlistInteractor
```
```mermaid
sequenceDiagram
actor User
User ->> ManageWatchlistInteractor : remove
activate ManageWatchlistInteractor
ManageWatchlistInteractor ->> ManageWatchlistDataAccessInterface : isInWatchlist
activate ManageWatchlistDataAccessInterface
ManageWatchlistDataAccessInterface ->> MemoryStore : isInWatchlist
activate MemoryStore
MemoryStore ->> MemoryStore : getWatchlist
activate MemoryStore
MemoryStore -->> MemoryStore : #32; 
deactivate MemoryStore
MemoryStore -->> ManageWatchlistDataAccessInterface : #32; 
deactivate MemoryStore
ManageWatchlistDataAccessInterface -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistDataAccessInterface
ManageWatchlistInteractor ->> ManageWatchlistOutputBoundary : prepareFailView
activate ManageWatchlistOutputBoundary
ManageWatchlistOutputBoundary ->> ManageWatchlistPresenter : prepareFailView
activate ManageWatchlistPresenter
ManageWatchlistPresenter ->> ManageWatchlistViewModel : fireStateChanged
activate ManageWatchlistViewModel
ManageWatchlistViewModel ->> ManageWatchlistViewModelListener : onManageWatchlistStateChanged
activate ManageWatchlistViewModelListener
ManageWatchlistViewModelListener -->> ManageWatchlistViewModel : #32; 
deactivate ManageWatchlistViewModelListener
ManageWatchlistViewModel -->> ManageWatchlistPresenter : #32; 
deactivate ManageWatchlistViewModel
ManageWatchlistPresenter -->> ManageWatchlistOutputBoundary : #32; 
deactivate ManageWatchlistPresenter
ManageWatchlistOutputBoundary -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistOutputBoundary
ManageWatchlistInteractor ->> ManageWatchlistDataAccessInterface : removeFromWatchlist
activate ManageWatchlistDataAccessInterface
ManageWatchlistDataAccessInterface ->> MemoryStore : removeFromWatchlist
activate MemoryStore
MemoryStore ->> MemoryStore : movie -&gt;
activate MemoryStore
MemoryStore -->> MemoryStore : #32; 
deactivate MemoryStore
MemoryStore -->> ManageWatchlistDataAccessInterface : #32; 
deactivate MemoryStore
ManageWatchlistDataAccessInterface -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistDataAccessInterface
ManageWatchlistInteractor ->> ManageWatchlistOutputData : new
activate ManageWatchlistOutputData
ManageWatchlistOutputData -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistOutputData
ManageWatchlistInteractor ->> ManageWatchlistOutputBoundary : prepareSuccessView
activate ManageWatchlistOutputBoundary
ManageWatchlistOutputBoundary ->> RecordingManagePresenter : prepareSuccessView
activate RecordingManagePresenter
RecordingManagePresenter -->> ManageWatchlistOutputBoundary : #32; 
deactivate RecordingManagePresenter
ManageWatchlistOutputBoundary -->> ManageWatchlistInteractor : #32; 
deactivate ManageWatchlistOutputBoundary
deactivate ManageWatchlistInteractor
```
### Poster
```mermaid
sequenceDiagram
actor User
User ->> PosterInteractor : execute
activate PosterInteractor
PosterInteractor ->> PosterInteractor : isInvalidPosterUrl
activate PosterInteractor
PosterInteractor -->> PosterInteractor : #32; 
deactivate PosterInteractor
PosterInteractor ->> PosterOutputData : new
activate PosterOutputData
PosterOutputData -->> PosterInteractor : #32; 
deactivate PosterOutputData
PosterInteractor ->> PosterOutputBoundary : preparePosterView
activate PosterOutputBoundary
PosterOutputBoundary ->> PosterPresenter : preparePosterView
activate PosterPresenter
PosterPresenter ->> PosterViewModel : firePropertyChanged
activate PosterViewModel
PosterViewModel -->> PosterPresenter : #32; 
deactivate PosterViewModel
PosterPresenter -->> PosterOutputBoundary : #32; 
deactivate PosterPresenter
PosterOutputBoundary -->> PosterInteractor : #32; 
deactivate PosterOutputBoundary
PosterInteractor ->> PosterDataAccessInterface : fetchPosterImage
activate PosterDataAccessInterface
PosterDataAccessInterface ->> PosterDataAccessObject : fetchPosterImage
activate PosterDataAccessObject
PosterDataAccessObject -->> PosterDataAccessInterface : #32; 
deactivate PosterDataAccessObject
PosterDataAccessInterface -->> PosterInteractor : #32; 
deactivate PosterDataAccessInterface
PosterInteractor ->> PosterOutputData : new
activate PosterOutputData
PosterOutputData -->> PosterInteractor : #32; 
deactivate PosterOutputData
PosterInteractor ->> PosterOutputBoundary : preparePosterView
activate PosterOutputBoundary
PosterOutputBoundary ->> PosterPresenter : preparePosterView
activate PosterPresenter
PosterPresenter ->> PosterViewModel : firePropertyChanged
activate PosterViewModel
PosterViewModel -->> PosterPresenter : #32; 
deactivate PosterViewModel
PosterPresenter -->> PosterOutputBoundary : #32; 
deactivate PosterPresenter
PosterOutputBoundary -->> PosterInteractor : #32; 
deactivate PosterOutputBoundary
PosterInteractor ->> PosterOutputData : new
activate PosterOutputData
PosterOutputData -->> PosterInteractor : #32; 
deactivate PosterOutputData
PosterInteractor ->> PosterOutputBoundary : preparePosterView
activate PosterOutputBoundary
PosterOutputBoundary ->> PosterPresenter : preparePosterView
activate PosterPresenter
PosterPresenter ->> PosterViewModel : firePropertyChanged
activate PosterViewModel
PosterViewModel -->> PosterPresenter : #32; 
deactivate PosterViewModel
PosterPresenter -->> PosterOutputBoundary : #32; 
deactivate PosterPresenter
PosterOutputBoundary -->> PosterInteractor : #32; 
deactivate PosterOutputBoundary
deactivate PosterInteractor
```
### Search
```mermaid
sequenceDiagram
actor User
User ->> SearchInteractor : execute
activate SearchInteractor
SearchInteractor ->> SearchOutputBoundary : prepareFailView
activate SearchOutputBoundary
SearchOutputBoundary ->> SearchTest$1 : prepareFailView
activate SearchTest$1
SearchTest$1 -->> SearchOutputBoundary : #32; 
deactivate SearchTest$1
SearchOutputBoundary -->> SearchInteractor : #32; 
deactivate SearchOutputBoundary
SearchInteractor ->> SearchInteractor : getMovies
activate SearchInteractor
SearchInteractor ->> SearchMovieDataAccessInterface : getMovie
activate SearchMovieDataAccessInterface
SearchMovieDataAccessInterface ->> MovieDataAccessObject : getMovie
activate MovieDataAccessObject
MovieDataAccessObject ->> GetMovieData : new
activate GetMovieData
GetMovieData -->> MovieDataAccessObject : #32; 
deactivate GetMovieData
MovieDataAccessObject ->> GetMovieData : get
activate GetMovieData
GetMovieData -->> MovieDataAccessObject : #32; 
deactivate GetMovieData
MovieDataAccessObject ->> MovieDataAccessObject : createMovie
activate MovieDataAccessObject
MovieDataAccessObject -->> MovieDataAccessObject : #32; 
deactivate MovieDataAccessObject
MovieDataAccessObject ->> MovieDataAccessObject : createMovie
activate MovieDataAccessObject
MovieDataAccessObject -->> MovieDataAccessObject : #32; 
deactivate MovieDataAccessObject
MovieDataAccessObject -->> SearchMovieDataAccessInterface : #32; 
deactivate MovieDataAccessObject
SearchMovieDataAccessInterface -->> SearchInteractor : #32; 
deactivate SearchMovieDataAccessInterface
SearchInteractor ->> Movie : new
activate Movie
Movie -->> SearchInteractor : #32; 
deactivate Movie
SearchInteractor -->> SearchInteractor : #32; 
deactivate SearchInteractor
SearchInteractor ->> SearchOutputBoundary : prepareFailView
activate SearchOutputBoundary
SearchOutputBoundary ->> SearchTest$1 : prepareFailView
activate SearchTest$1
SearchTest$1 -->> SearchOutputBoundary : #32; 
deactivate SearchTest$1
SearchOutputBoundary -->> SearchInteractor : #32; 
deactivate SearchOutputBoundary
SearchInteractor ->> SearchInteractor : createOutputList
activate SearchInteractor
SearchInteractor -->> SearchInteractor : #32; 
deactivate SearchInteractor
SearchInteractor ->> SearchOutputData : new
activate SearchOutputData
SearchOutputData -->> SearchInteractor : #32; 
deactivate SearchOutputData
SearchInteractor ->> SearchOutputBoundary : prepareSuccessView
activate SearchOutputBoundary
SearchOutputBoundary ->> SearchPresenter : prepareSuccessView
activate SearchPresenter
SearchPresenter ->> SearchedViewModel : notifyStateChanged
activate SearchedViewModel
SearchedViewModel ->> SearchViewModelListener : stateChanged
activate SearchViewModelListener
SearchViewModelListener -->> SearchedViewModel : #32; 
deactivate SearchViewModelListener
SearchedViewModel -->> SearchPresenter : #32; 
deactivate SearchedViewModel
SearchPresenter ->> SearchState : new
activate SearchState
SearchState -->> SearchPresenter : #32; 
deactivate SearchState
SearchPresenter ->> SearchBarViewModel : notifyStateChanged
activate SearchBarViewModel
SearchBarViewModel ->> SearchViewModelListener : stateChanged
activate SearchViewModelListener
SearchViewModelListener -->> SearchBarViewModel : #32; 
deactivate SearchViewModelListener
SearchBarViewModel -->> SearchPresenter : #32; 
deactivate SearchBarViewModel
SearchPresenter ->> ViewManagerModel : notifyViewChanged
activate ViewManagerModel
ViewManagerModel ->> ViewManagerModelListener : viewChanged
activate ViewManagerModelListener
ViewManagerModelListener -->> ViewManagerModel : #32; 
deactivate ViewManagerModelListener
ViewManagerModel -->> SearchPresenter : #32; 
deactivate ViewManagerModel
SearchPresenter -->> SearchOutputBoundary : #32; 
deactivate SearchPresenter
SearchOutputBoundary -->> SearchInteractor : #32; 
deactivate SearchOutputBoundary
deactivate SearchInteractor
```
### Signup
```mermaid
sequenceDiagram
actor User
User ->> SignupInteractor : execute
activate SignupInteractor
SignupInteractor ->> SignupUserDataAccessInterface : existByName
activate SignupUserDataAccessInterface
SignupUserDataAccessInterface ->> UserDataAccessObject : existByName
activate UserDataAccessObject
UserDataAccessObject -->> SignupUserDataAccessInterface : #32; 
deactivate UserDataAccessObject
SignupUserDataAccessInterface -->> SignupInteractor : #32; 
deactivate SignupUserDataAccessInterface
SignupInteractor ->> SignupOutputBoundary : prepareFailView
activate SignupOutputBoundary
SignupOutputBoundary ->> SignupPresenter : prepareFailView
activate SignupPresenter
SignupPresenter ->> SignupViewModel : notifyStateChanged
activate SignupViewModel
SignupViewModel ->> SignupViewModelListener : stateChanged
activate SignupViewModelListener
SignupViewModelListener -->> SignupViewModel : #32; 
deactivate SignupViewModelListener
SignupViewModel -->> SignupPresenter : #32; 
deactivate SignupViewModel
SignupPresenter -->> SignupOutputBoundary : #32; 
deactivate SignupPresenter
SignupOutputBoundary -->> SignupInteractor : #32; 
deactivate SignupOutputBoundary
SignupInteractor ->> SignupOutputBoundary : prepareFailView
activate SignupOutputBoundary
SignupOutputBoundary ->> SignupPresenter : prepareFailView
activate SignupPresenter
SignupPresenter ->> SignupViewModel : notifyStateChanged
activate SignupViewModel
SignupViewModel ->> SignupViewModelListener : stateChanged
activate SignupViewModelListener
SignupViewModelListener -->> SignupViewModel : #32; 
deactivate SignupViewModelListener
SignupViewModel -->> SignupPresenter : #32; 
deactivate SignupViewModel
SignupPresenter -->> SignupOutputBoundary : #32; 
deactivate SignupPresenter
SignupOutputBoundary -->> SignupInteractor : #32; 
deactivate SignupOutputBoundary
SignupInteractor ->> SignupOutputBoundary : prepareFailView
activate SignupOutputBoundary
SignupOutputBoundary ->> SignupPresenter : prepareFailView
activate SignupPresenter
SignupPresenter ->> SignupViewModel : notifyStateChanged
activate SignupViewModel
SignupViewModel ->> SignupViewModelListener : stateChanged
activate SignupViewModelListener
SignupViewModelListener -->> SignupViewModel : #32; 
deactivate SignupViewModelListener
SignupViewModel -->> SignupPresenter : #32; 
deactivate SignupViewModel
SignupPresenter -->> SignupOutputBoundary : #32; 
deactivate SignupPresenter
SignupOutputBoundary -->> SignupInteractor : #32; 
deactivate SignupOutputBoundary
SignupInteractor ->> SignupOutputBoundary : prepareFailView
activate SignupOutputBoundary
SignupOutputBoundary ->> SignupPresenter : prepareFailView
activate SignupPresenter
SignupPresenter ->> SignupViewModel : notifyStateChanged
activate SignupViewModel
SignupViewModel ->> SignupViewModelListener : stateChanged
activate SignupViewModelListener
SignupViewModelListener -->> SignupViewModel : #32; 
deactivate SignupViewModelListener
SignupViewModel -->> SignupPresenter : #32; 
deactivate SignupViewModel
SignupPresenter -->> SignupOutputBoundary : #32; 
deactivate SignupPresenter
SignupOutputBoundary -->> SignupInteractor : #32; 
deactivate SignupOutputBoundary
SignupInteractor ->> UserFactory : create
activate UserFactory
UserFactory ->> User : new
activate User
User -->> UserFactory : #32; 
deactivate User
UserFactory -->> SignupInteractor : #32; 
deactivate UserFactory
SignupInteractor ->> SignupUserDataAccessInterface : save
activate SignupUserDataAccessInterface
SignupUserDataAccessInterface ->> UserDataAccessObject : save
activate UserDataAccessObject
UserDataAccessObject ->> UserDataAccessObject : existByName
activate UserDataAccessObject
UserDataAccessObject -->> UserDataAccessObject : #32; 
deactivate UserDataAccessObject
UserDataAccessObject -->> SignupUserDataAccessInterface : #32; 
deactivate UserDataAccessObject
SignupUserDataAccessInterface -->> SignupInteractor : #32; 
deactivate SignupUserDataAccessInterface
SignupInteractor ->> SignupOutputData : new
activate SignupOutputData
SignupOutputData -->> SignupInteractor : #32; 
deactivate SignupOutputData
SignupInteractor ->> SignupOutputBoundary : prepareSuccessView
activate SignupOutputBoundary
SignupOutputBoundary ->> SignupPresenter : prepareSuccessView
activate SignupPresenter
SignupPresenter ->> LoginViewModel : notifyStateChanged
activate LoginViewModel
LoginViewModel ->> LoginViewModelListener : stateChanged
activate LoginViewModelListener
LoginViewModelListener -->> LoginViewModel : #32; 
deactivate LoginViewModelListener
LoginViewModel -->> SignupPresenter : #32; 
deactivate LoginViewModel
SignupPresenter ->> ViewManagerModel : notifyViewChanged
activate ViewManagerModel
ViewManagerModel ->> ViewManagerModelListener : viewChanged
activate ViewManagerModelListener
ViewManagerModelListener -->> ViewManagerModel : #32; 
deactivate ViewManagerModelListener
ViewManagerModel -->> SignupPresenter : #32; 
deactivate ViewManagerModel
SignupPresenter -->> SignupOutputBoundary : #32; 
deactivate SignupPresenter
SignupOutputBoundary -->> SignupInteractor : #32; 
deactivate SignupOutputBoundary
deactivate SignupInteractor
```
## How to Run
Requirements
Before running Flicksy, make sure you have:
Java JDK 11 or later
IntelliJ IDEA
Maven (for managing project dependencies)
A TMDB API Read Access Token
An internet connection

Steps:
Clone the repository.
Open the project in IntelliJ IDEA.
Configure the TMDB API token by going to Run -> Edit Configuration in IntelliJ and add TMDB_ACCESS_TOKEN as an 
environment variable.
Run the application.
Use Flicksy.

---
## Notes
A valid TMDB API token and internet connection are required to retrieve movie information.
User accounts, watchlists, and favorites are stored locally in the .flicksy directory.
Do not share or commit your API token to GitHub.

