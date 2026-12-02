# Team Project
Last updated: Dec 1st

# Project Name
TBD

## Team Information

### Team Members
- Brad Xu
- Brianna Wang
- Jinhan Wang
- Steven Wang
---

## Project Description

### Domain - Healthcare

An application that allows doctors to see patient appointments and look up patient information. Patients can schedule
an interview online according to the available slots of the doctor and fill out information ahead of their appointment
to make the visit a smoother process.

---
## User Stories

### User Story 1
As a doctor, I want to see a calendar of my appointments that are scheduled so that I can stay organized.

### User Story 2
As a doctor, I want to be able to search up a patients information so that I can prepare for the appointment.

### User Story 3
As a doctor, I want to log into my account so that I can see my appointments.

### User Story 4
As a user, I want to schedule an appointment so that I can recieve care.

### User Story 5
As a doctor, I want to be able to make an account so that I can track my appointments.

---

## Use Cases - IPR

### Use Case 1

### Use Case 2

### Use Case 3

**Use Case: Doctor Login**

**Primary Actor:** User trying to login

**Preconditions:**

- The user is not yet logged in.

**Trigger:** The user types in their username and password and presses the login button.

**Success Outcome:** The user is logged in.

**Main success scenario:**
1. The user types in their username and password.
2. The app checks the database to see if their username exists.
3. The app checks to see if the passwords match.
4. The user is logged in, and the view is changed.

**Extensions:**

* **2a.** The username does not exist.
    1. The app displays a warning that the username does not exist and the use case ends.
* **2b.** The username is empty.
    1. The app displays a warning that the username cannot be empty and the use case ends.
* **3a.** The password is wrong
    1. The app displays that the password is incorrect and the use case ends.

### Use Case 4

### Use Case 5

**Use Case: Doctor Signup**

**Primary Actor:** User trying to signup

**Preconditions:**

- The user is not yet logged in.
- The user is not yet signed up.

**Trigger:** The user types in their username and password and presses the sign up button.

**Success Outcome:** The user is signed up and redirected back to login.

**Main success scenario:**
1. The user types in their username and password.
2. The app checks the database to see if their username exists.
4. The user is signed up, and the view is changed back to login.

**Extensions:**

* **2a.** The username exists.
    1. The app displays a warning that the username exists and the use case ends.
* **2b.** The username is empty.
    1. The app displays a warning that the username cannot be empty and the use case ends.

---

## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Jinhan | Use Case 1 |
| Brad | Use Case 2|
| Steven | Use Case 3|
| Brianna | Use Case 4|

---

## Entities

- Patient
- Doctor
- Appointment

---

## API Usage - IPR
**API Name:**
**Documentation:** [Link]
**How it is used in the program:**

---

## Design Diagrams

### UML Class Diagram

### Sequence Diagrams

---

## How to Run

Run the main method.

---

## Notes

