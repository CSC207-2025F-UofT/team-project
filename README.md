# Team Project
Last updated: Dec 7th

# Project Name
Appointment Tracker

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
As a patient, I want to schedule an appointment so that I can receive care.

### User Story 5
As a doctor, I want to be able to make an account so that I can track my appointments.

### User Story 6
As a doctor, I want to view the details of an appointment from the calendar, so that I can prepare for the visit.
---

## Use Cases 

### Use Case 1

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

### Use Case 2
**Use Case: View Available Appointment Times**

**Primary Actor:** Patient booking an appointment

**Preconditions:**

- The patient has expressed their interest in booking an appointment

**Trigger:** The patient selects a day to book the appointment from a calendar view

**Success Outcome:** The patient can see a list of the available appointment times for that day.

**Main success scenario:**
1. The user chooses a day from a calendar view
2. The app checks the database to see what times are available on that day
3. The app displays the timeslots the user can choose to book for that day.

**Extensions:**

* **2a.** There are no available timeslots.
  1. The app displays a screen that says that there are no available timeslots.

### Use Case 3
**Use Case: Book Appointment**

**Primary Actor:** Patient booking an appointment

**Preconditions:**

- The patient chosen a date and available timeslot

**Trigger:** The patient fills in the required information for the appointment and clicks the book appointment button

**Success Outcome:** The patient books an appointment successfully and popup shows up confirming it.

**Main success scenario:**
1. The patient fills out the info boxes for their appointment (name, email, reason, phone number)
2. The patient clicks the book appointment button
3. The app checks to see if the information provided is valid.
4. The app makes an appointment entity and calls the api to store the appointment info
5. The app notifies the user that their appointment has been successfully booked

**Extensions:**

* **1a.** The user decides not to book an appointment and returns
  1. The app returns the user to the timeslot view
* **3a.** The information the patient provided is invalid in some way
  1. The app displays an error message letting the patient know what information to change or fill out

### Use Case 4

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

### Use Case 5

**Use Case: Doctor Logout**

**Primary Actor:** User trying to log out

**Preconditions:**

- The user is logged in.

**Trigger:** The user presses the log out button.

**Success Outcome:** The user is logged out and redirected back to the starting view.

**Main success scenario:**
1. The user presses the log out button.
2. The calendar is cleared.
3. The user's information is cleared.
4. The view is changed back to the starting view.


### Use Case 6
**Use Case: View Doctor Calendar**

**Primary Actor:** Doctor

**Preconditions:**
- The doctor has an account.
- The doctor is logged in.

**Trigger:** The doctor logs in successfully and selects a month from the drop-down menu.

**Success Outcome:** All appointments in the selected month are displayed on the calendar.

**Main Success Scenario:**
1. The system retrieves all of the doctor's appointments for the selected month.
2. The system displays each appointment in the box for its date.
3. Each appointment appears as a button labeled with its time slot (e.g., 13:00–13:15).
4. The doctor clicks an appointment button, and a new window opens showing the appointment details.
5. The doctor closes the details window by clicking the "OK" button at the bottom.

**Alternative Scenario:**
- 1a. The doctor has no appointments: the system displays the message "No appointment yet." 

---

## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Jinhan | Use Case 6 |
| Brad | Use Case ___|
| Steven | Use Case 1, 4, 5|
| Brianna | Use Case 2, 3|

---

## Entities

- Doctor
- Appointment

---

## API Usage - IPR
**API Name: Cal.com
**Documentation:** https://cal.com/docs/api-reference/v2/introduction
**How it is used in the program:**
1. Appointment data is stored through the API (it remains available even after the application is closed)
2. HTTP methods: POST (create a booking) + GET (get all bookings)
   - Create an appointment: Get patientName, doctorUsername, startTime, patientEmail, and phoneNumber from the Appointment entity, and pass them to the API.
   - Get all appointments: Fetch all appointments from the API, filter them by the specific doctor, and store the result in appointmentMap.
---

## Design Diagrams

### UML Class Diagram

### Sequence Diagrams

---

## How to Run

Run the main method.

---

## Notes

