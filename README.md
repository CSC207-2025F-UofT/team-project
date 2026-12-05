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

### Sequence Diagrams
---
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

