# Data Visualizor

## Team Information

### Team Members
- Rex Huang
- Shaorui Wu
- Shuhan Yuan
- Alexander Michael Abesteh

---

## Project Description

### Domain: Data Visualizer

Data Analyses Visualizer enables Students to import their lab data, set certain filters/restrictions and plot them out as scatterplot with unique colour and shapes. It also allows students to compare their plot with the average of all their classmates.


---

## User Stories

### As a user, I want to filter my imported dataset based on specific conditions so that I can focus on relevant subsets of data during my analysis.

### As a user, I want to see my imported data as a scatter plot, with a colour and shape I choose for each category, so that I can tell groups apart at a glance.

### As a user, I want to compare my experimental dataset with my peers who are in the same class and doing the same experiment, so that I know how my data deviates or relates to that of my peers.

### As a user, I want to save my cleaned dataset and charts as csv, jpg or pdf so I can reference them later.




---

## Use Cases

### Use Case 0 (Required for the app to achieve all other use cases)
**Name:** Import .csv data.

**Primary Actor:** User importing their data.

**Preconditions:**
- The user's data format contains one header row and following data rows that are strictly doubles (our convention).
- The user's data file is of type .csv.

**Trigger:** The user loads the file via JFileChooser.

**Success Outcome:** The data is parsed into a WorkingSet (See Entities).

**Main Success Scenario:**
1. The user loads the file via JFileChooser.
2. The system checks if the file is a .csv file.
3. The system checks if the format is in our convention (See Precondition).
4. The system processes the data and parses them into a WorkingSet (See Entities.
5. The system auto charts, a scatter plot (via use case 2), of the uploaded data.

**Extensions:**
**2a.** File is flagged to not be a .csv file.

i. The system notifies the user the data is in the wrong file type.

**3a.** File's format is flagged to not be in our convention.

i. The system notifies the user the data is in the wrong file type.

### Use Case 1

**Name:** Filter Dataset

**Primary Actor:** User filtering an imported dataset.

**Preconditions:**
- The user has successfully imported a dataset.
- The dataset contains at least one column that can be filtered.

**Trigger:** The user selects the option to filter the imported dataset.

**Success Outcome:** The system displays a filtered version of the dataset containing only rows that satisfy the user's specified filtering condition. The original dataset remains unchanged.

**Main Success Scenario:**
1. The user selects the option to filter the dataset.
2. The system displays the available columns in the imported dataset.
3. The user selects a column to filter.
4. The system displays the available filtering operators based on the selected column's data type.
5. The user selects a filtering operator and specifies a comparison value.
6. The user confirms the filtering condition.
7. The system validates the filtering condition and comparison value.
8. The system processes the dataset and selects all rows satisfying the filtering condition.
9. The system displays the resulting filtered dataset.
10. The system notifies the user that filtering was completed successfully.

**Extensions:**
**7a.** The comparison value is incompatible with the selected column's data type.

   i. The system notifies the user that the comparison value is invalid.

   ii. The user is prompted to enter a valid value.

**8a.** No rows satisfy the filtering condition.

   i. The system displays an empty filtered dataset.

   ii. The system notifies the user that no matching records were found.

**8b.** The filtering operation fails.

   i. The system notifies the user that filtering could not be completed.

   ii. The original dataset remains unchanged.


### Use Case 2

**Name:** Data Visualization and Customization

**Primary Actor:** A user analysing an imported dataset.

**Preconditions:**
- A dataset has been imported.
- The dataset has at least two numeric columns.
- For customization, the dataset has a column whose values identify categories (e.g. `group` = 1, 2).

**Trigger:** The user imports a file, or selects *Compile* on the graph screen.

**Success Outcome:** The data is shown as a scatter plot, with each category drawn in the colour and shape the user chose.

**Main Success Scenario:**
1. The system displays a scatter plot of the first two columns of the dataset.
2. The user optionally chooses the X column, Y column and a *Colour by* column, and selects *Compile*.
3. The system validates the columns and plots the Y column against the X column.
4. The user selects *Customize colours*.
5. The user selects a category column; the system lists the category values found in the data.
6. For each category, the user chooses a colour and a shape and selects *Add category*.
7. The user selects *Apply*; the system saves the styles and returns to the graph.
8. The system redraws the scatter plot with each category in its chosen colour and shape, with a legend.

**Extensions:**

**1a.** No dataset is loaded.

   i. The system shows "No dataset loaded. Import a CSV file first."

**1b.** The dataset has fewer than two columns or no rows.

   i. The system shows an error message and does not plot.

**3a.** A chosen column does not exist.

   i. The system shows an error message and keeps the previous chart.

**5a.** No column has 12 or fewer distinct values.

   i. The system shows that no column can be used as categories.

**7a.** No category has been added.

   i. The system shows an error message and nothing is saved.

**8a.** A category has no chosen style.

   i. The system draws it in the chart's default colour and shape.

**Alternative:** The user may select *Back to graph* at any time to return without applying changes.


---


### Use Case 4

**Name:** Export Data and Charts

**Primary Actor:** A user who has finished analyzing data and wants to preserve or share their current work.

**Preconditions:**
- The user has successfully imported a dataset and generated a chart.
- The working instance contains valid data.

**Trigger:** The user clicks the *Export* button on the visualization screen.

**Success Outcome:** The system saves the dataset and chart to the user's chosen location in the selected format (CSV, JPG, or PDF) and display a success message window.

**Main Success Scenario:**
1. The user clicks *Export* on the graph screen.
2. The system opens a export window displaying a preview of the data in a table.
3. The user selects the desired export format (CSV, JPG, or PDF) from a dropdown menu.
4. The user optionally checks the *Open file after export* checkbox.
5. The user clicks *Export* and selects a target location via the file chooser.
6. The system validates the file path and the presence of data/chart images based on the selected format.
7. The system generates the file. For JPG and PDF, a watermark is automatically embedded.
8. The system writes the file to the chosen location and notifies the user by displaying a success message window..
9. If the *Open file after export* checkbox was selected, the system automatically opens the file using the computer's default application.

**Extensions:**

**5a.** The user cancels the file chooser dialog.

i. The system aborts the export process without displaying an error message.

**6a.** The file path is empty.
   
   i. The system shows an error message: "Export failed: File path cannot be empty."

**6b.** The user selects CSV or PDF but the dataset is empty.
   
   i. The system shows an error message: "Export failed: No data to export."

**6c.** The user selects JPG or PDF but no chart has been generated.
   
   i. The system shows an error message: "Export failed: No chart image to export."

**9a.** The system does not have permission to automatically open the file, or no default application is found.

   i. The system shows a warning message that the file was saved but could not be opened automatically.



## Entities

### Use Case 2: Data Visualization and Customization

- **StyleMapping**: the colours and shapes chosen for the categories of one column.
- **CategoryStyle**: the colour (`#RRGGBB`) and shape of one category. Rejects a blank category or an invalid colour.
- **MarkerShape**: the shapes a category can be drawn with: `CIRCLE`, `SQUARE`, `TRIANGLE`, `DIAMOND`.
- **CategoryLabel**: turns a category value from the data into the label shown to the user (e.g. `2.0` becomes `2`), so the graph and the customization screen always match.

This use case also reads the shared `DataTable` and `WorkingSet` entities (Use Case 4) to get the imported data.


### Use Case 3
**Name:** Collaborative Room Trend Line

**Primary Actor:** User part of a class doing the same experiment.

**Preconditions:**
- The user has loaded a valid data (See Use Case 0 for a full walkthrough)

**Trigger:** The user inputs a room code and presses [Join Room] / [Sync Room] / [Leave Room]

**Success Outcome:** An up-to-date trend line of the room gets drawn or gets revoked.

**Main Success Scenario:**
1. The user inputs a room code and presses [Join Room] / [Sync Room] / [Leave Room]
2. The system checks the validity of the room code (Can only contain lowercase letters and numbers and must begin with a lowercase letter)
3. The system checks the validity of WorkingSet (Must be non-empty and the DataTable in the WorkingSet is non-empty) (Applies to [Join Room] only)
4. The system fetches the latest room data (via HttpClient requests from Firebase API)
5. The system deletes the user's data's local trend line from the room (via HttpClient requests to Firebase API) (Applies to [Leave Room] only)
6. The system computes the user's data's local trend line (Applies to [Join Room] only)
7. The system computes the new trend line of the room (Applies to [Join Room] and [Leave Room])
8. The system uploads the new trend line (via HttpClient requests to Firebase API)
9. The system uploads the user's data's local trend line to the room (via HttpClient requests to Firebase API) (Applies to [Join Room] only)
10. The system draws / revokes the up-to-date trend line of the room (via JFreeChart)

**Extensions:**
**2a.** Room code is invalid

i. The system notifies the user the room code is invalid

**3a.** WorkingSet is invalid

i. The system notifies the user to first load a .csv file with data, first. (Note: This should never reach, as users cannot access this use case before loading a .csv file with data)


### Use Case 4
Name: Share analysis artifact
Primary actor:  Data analyst, stakeholder
Pre:
Trigger: The user have finished analyzing data and want to preserve or share current work.
Main Success Scenario: 
1.The user asked to save or export for the data set
2.The system (transfer to some form e.g pdf....)
3. the system write the files to the chosen location
Extensions:
2a. The storage was unavailable
3a. The file name already exist

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Alexander Abesteh | Use Case 1: Filter Data being Plotted |
| Shuhan Yuan | Use Case 2: Data Visualization and Customization |
| Sheng-Chieh Huang | Use Case 3: Collaborative Room Trend Line |
| Shaorui Wu | Use Case 4 Save & Export as CSV, JPG or PDF|



---

## API Usage

**API Name:** Firebase REST API 

**Documentation:** [[Firebase REST API Docs]](https://firebase.google.com/docs?utm_source=google&utm_medium=cpc&utm_campaign=Cloud-SS-DR-Firebase-FY26-global-gsem-1713590&utm_content=text-ad&utm_term=KW_firebase%20documentation&gad_source=1&gad_campaignid=23417478209&gbraid=0AAAAADpUDOjxfF633gy6F3e0IYxP27WiU&gclid=Cj0KCQiArNTYBhCTARIsAFDons-Fo8Xlbzgf16Y3OSc2DZ7nVzHfLqFHoasiYhWVqFtk7kM1afOOdQMaAmTLEALw_wcB)

**How it is used in the program:** A Firebase Realtime Database has been setup to house any collaborative rooms (for Use Case 5). When a user joins a room, the system sends the user's local trend line and the room's new, weighted trend line to the database through HttpClient.
Conversely, when a user leaves a room, the user's local trend line is removed from the database and the system re-uploads the room's new, weighted trend line to the database.
When a user requests a room sync, the system simply requests the current up-to-date trend line from the room in the database.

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
