# Team Project

Please keep this up-to-date with information about your project throughout the term.

The readme should include information such as:
- a summary of what your application is all about
- a list of the user stories, along with who is responsible for each one
- information about the API(s) that your project uses 
- screenshots or animations demonstrating current functionality

By keeping this README up-to-date,
your team will find it easier to prepare for the final presentation
at the end of the term.

# Find My Tutor
## Team Information
### Team Members
- Alexandra Lubczenko
- Alisia Lee
- Yeonji Lee
- Capucine Crouzet

---
## Project Description
### Domain
Education 
### Description
A Java desktop application that helps University of Toronto students find the right tutor.

Students and tutors create an account and a profile, then log in and out securely; their data is saved and preserved between sessions. Tutors describe what they teach, and students can browse tutors and view their profiles for more information. Students can also rate a tutor from 1 to 5 with a comment and each tutor's profile shows their average rating and the reviews they received.

The app is built with Java Swing and follows Clean Architecture and SOLID principles.

---
## User Stories
### User Story 1
“As a University of Toronto student, I want to be able to rate tutors on a scale of 1 to 5 and provide reviews, so that I can reflect on my tutee experience.” 
### User Story 2
### User Story 3
### User Story 4

---
## Use Cases
### Use Case 1
_Leave a review_ <br/>
A student rates a tutor from 1 to 5 and adds a comment. Only one review per student per tutor; the tutor's average rating is updated.
### Use Case 2
### Use Case 3
### Use Case 4
(Add additional use cases as needed.)
---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Alexandra | Use Case |
| Alisia | Use Case |
| Yeonji | Use Case |
| Capucine | Leave review |
---
## Entities
_See corresponding UML diagram at the bottom._
### Entity 1
`User`<br/>
A person using the app (student), identified by a username, with a profile and a list of saved tutors.<br/>

Note:
`UserFactory` creates `User` objects, so that the rest of the code does not depend on how users are built.
### Entity 2
`Tutor`<br/>
Extends `User`. Stores the reviews it received and its average rating, updated after each new or edited review.
### Entity 3
`Review`<br/>
A student's review of a tutor: rating (1 to 5), comment, creation date, and whether it has been edited. 

---
## API Usage
**API Name:**
**Documentation:** [Link]
**How it is used in the program:**
---
## Design Diagrams
### UML Class Diagram
Entities

![Entities class diagram](docs/entities-0.png)
### Sequence Diagrams
Leave review use case
![Leave review use case](docs/leave_review_sequence1-0.png)
---
## How to Run
[Instructions for running the program.]
---
## Notes
[Any additional project information.]
