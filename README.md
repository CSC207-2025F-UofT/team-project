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


# Project Name

Text Editor

## Team Information

### Team Members

- Alex Madnick-Poczak

- Amalia Acharya

- Zila Okoroze-Trust

- Annabel Talitha

---

## Project Description

A simple JSwing text editor with user profiles, document saving and sharing, and API-supported font families and spellcheck.

### Project Domain

Text and code editors

---

## User Stories

As a user, I want to be able to make stylistic changes like fonts or italics in order to personalize my document and emphasize certain text.

As a user, I want to be able to enable spellcheck in order to ensure correctness.

As a user, I want to be able to create new documents, save them, and open old files in order to be able to work on them over time.

As a user, I want to be able to have my account to separate my documents from others'.

As a user, I want to be able to share my documents with others so others can edit them.

---

## Use Cases

Change font to a font from an external API.

Make text bold.

Make text italics.

Enable spellcheck.

Check document for spelling errors using external API.

Create new file.

Save current file.

See existing files that the user has access to (documents created by the user and ones shared with them).

Open existing file.

Create a new account.

Log into an existing account.

Share a document with another user.

---

## Minimal Viable Product (MVP)

| Amalia | Spellcheck via API |

| Ampere | Creating, saving, and opening files |

| Zila | Sharing documents |

| Annabel | Stylistic edits |

---

## Entities

### Document

Attributes: who created it, who can access it, the text contents of the document

### User

Attributes: username, documents created, documents shared with them

---

## API Usage

**API 1:**

Spell Check API

**Documentation:** 

https://api-ninjas.com/api/spellcheck

**How it is used in the program:**


This API supports the spellcheck feature of the text editor. Requests return suggested corrections for potentially misspelled words in a document.

**API 2:**

Google Fonts Developer API

**Documentation:** 

https://developers.google.com/fonts/docs/developer_api

**How it is used in the program:**


This API supports the dynamic font family offerings of the text editor. Requests return font specifications.

---

## Design Diagrams

### UML Class Diagram
**Spellcheck**
<img width="1629" height="1052" alt="image" src="https://github.com/user-attachments/assets/59a1346a-3eb3-4eaa-b639-95ec71f26bdb" />

### Sequence Diagrams
**Spellcheck**
<img width="2356" height="988" alt="image" src="https://github.com/user-attachments/assets/2e2e1d24-7504-40bf-9b75-0aedf74e187e" />

---

## How to Run

Configure API_NINJAS_KEY and GOOGLE_FONTS_API_KEY environment variables in your IDE's run configuration for full functionality. Run main -> java -> app -> Main.

---

## Notes

Using the program:

An open spellcheck sidebar **must be closed** before running spellcheck again.

Documents must be created and named to be saved.

APIs:

Requests to Api Ninjas' Spell Check API are limited to 50 characters each, for a total of 3,000/month, for users on the free tier. Running SpellcheckDataAccessTest online tests uses up these requests, though negligibly. A cache of misspellings is kept to limit excessive, redundant API calls.
