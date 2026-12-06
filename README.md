# Data Visualizor

## Team Information

### Team Members
- Sheng-Chieh Huang
- Shaorui Wu
- Shuhan Yuan
- Alexander Michael Abesteh

---

## Project Description

### Domain: Data Visualizer

Data Analyses Visualizer enables Students to import their lab data, set certain filters/restrictions and plot them out as scatterplot with unique colour and shapes. It also allows students to compare their plot with the average of all their classmates.


---

## User Stories

### As a user, I want to import data in .json or .csv files by dragging-and-dropping on to some workspace to begin analysing the data.

### As a user, I want to see my imported data as a scatter plot, with a colour and shape I choose for each category, so that I can tell groups apart at a glance.

### As a user, I want to save my cleaned dataset and charts so I can revisit or share my analysis later

### As a user, I want to filter my imported dataset based on specific conditions so that I can focus on relevant subsets of data during my analysis.


---

## Use Cases

### Use Case 1
Name: Import .json / .csv data.
Primary Actor: User importing their data.
Preconditions: 
- The user's data format follows our convention.
- The user's data file is of type .json or .csv.
Trigger: The user drags the file onto the workspace.
Success Outcome: The data is successfully parsed into a Map.
Main Success Scenario:
1. The user drags the file onto the workspace.
2. The system checks if the file is a .json or .csv file.
3. The system checks if the format is in our convention.
4. The system processes the data and parses them into a Map.
5. The system notifies the user the data is successfully parsed via a toast notification.
Extensions:
- 2a. File is flagged to not be a .json or .csv file.
i. The system notifies the user the data is in the wrong file type.
- 3a. File's format is flagged to not be in our convention.
i. The system notifies the user the data is in the wrong file type.


### Use Case 2

**Name:** Data Visualization and Customization

**Primary Actor:** A user analysing an imported dataset.

**Preconditions:**
- A dataset has been imported (Use Case 1).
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


### Use Case 3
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


### Use Case 4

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

(Add additional use cases as needed.)

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Sheng-Chieh Huang | Use Case 1 |
| Shuhan Yuan | Use Case 2: Data Visualization and Customization |
| Shaorui Wu | Use Case 3 |
| Alexander Abesteh | Use Case 4 |

---

## Entities

### Use Case 2: Data Visualization and Customization

- **StyleMapping**: the colours and shapes chosen for the categories of one column.
- **CategoryStyle**: the colour (`#RRGGBB`) and shape of one category. Rejects a blank category or an invalid colour.
- **MarkerShape**: the shapes a category can be drawn with: `CIRCLE`, `SQUARE`, `TRIANGLE`, `DIAMOND`.
- **CategoryLabel**: turns a category value from the data into the label shown to the user (e.g. `2.0` becomes `2`), so the graph and the customization screen always match.

This use case also reads the shared `DataTable` and `WorkingSet` entities (Use Case 4) to get the imported data.







---

## API Usage

**API Name:**

**Documentation:** [Link]

**How it is used in the program:**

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
