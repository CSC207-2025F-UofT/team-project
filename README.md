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

# Recipe Finder

## Project Specification

Recipe Finder is a Java application that helps users search for recipes using an external recipe API.
Users can search for recipes, view recipe details, filter results, and save recipes they like.

## User Stories

1. As a family member, I want to search for recipes by keyword so that I can find meals I want to cook.(Lindsay)
### Use Case 1: Search Recipes by Keyword

**Lead:** Lindsay

**Primary Actor:** Family Member

**Goal:** Allow users to search for recipes by keyword to find meals they want to cook.

**Preconditions:**
- The user is on the recipe search page.
- A search field is available.

**Main Success Scenario:**
1. The user enters a keyword in the search field.
2. The user clicks the "Search" button.
3. The system receives the keyword and searches for matching recipes using TheMealDB API.
4. The system displays a list of matching recipes, including their names and images.
5. The user can select a recipe to view its details.

**Alternative Scenarios:**
- If the keyword is empty or contains only whitespace, the system asks the user to enter a keyword.
- If no recipes match the keyword, the system displays a message indicating that no matching recipes were found.
- If the API request fails, the system informs the user that the search results could not be loaded and allows them to try again.

**Postconditions:**
- If the search succeeds, matching recipes or a no-results message are displayed.
- The user can enter another keyword to perform a new search.

## 2. As a cook, I want to view the details of a recipe so that I can see its ingredients and cooking instructions.

(Shangzhe Jin)
### Use Case 2: View Recipe Details

**Lead:** Shangzhe Jin

**Primary Actor:** User

**Goal:** Allow users to view the ingredients and cooking instructions of a selected recipe.

**Preconditions:**
- The user has selected a recipe from search or filter results.
- A valid recipe ID is available.

**app.Main Success Scenario:**
    1. The user clicks "View Details" on a recipe.
    2. The system receives the selected recipe ID.
    3. The system retrieves the recipe details from TheMealDB API.
    4. The system displays the recipe name, image, category, ingredients, measurements, and cooking instructions.

**Alternative Scenarios:**
- If the recipe cannot be found, an error message is displayed.
- If the API request fails, the user is informed that the recipe details could not be loaded.

**Postconditions:**
- The selected recipe's details are displayed to the user.
- The user can return to the previous page.

### Use Case 3: Filter Recipes

**As a cook, I want to filter recipes by category or dietary preference so that I can find recipes that fit my needs.**

**Lead:** Eden Liu

**Primary Actor:** User

**Goal:** Allow users to filter recipes by category or dietary preference to find recipes that match their needs.

**Preconditions:**
- The user has opened the Filter Recipes page.
- The system can access recipe data and available filtering options.

**Main Success Scenario:**
1. The user selects a recipe category, a dietary preference, or both from the available filter options.
2. The user clicks the "Apply Filters" button.
3. The system receives the selected filtering criteria.
4. The system retrieves candidate recipes from TheMealDB API.
5. The system applies the selected filtering criteria to the retrieved recipes.
6. The system displays a list of matching recipes, including their names, categories, and images.
7. The user can select a recipe to view its details.

**Alternative Scenarios:**
- If the user applies filters without selecting a category or dietary preference, the system prompts the user to select at least one filtering criterion.
- If no recipes match the selected filters, the system displays a message indicating that no matching recipes were found.
- If the API request fails, the user is informed that the filtered recipes could not be loaded.
- If the user clicks the "Clear" button, the system resets the category to "Any Category" and the dietary preference to "ANY", clears the currently displayed results, and prompts the user to select new filtering criteria.

**Postconditions:**
- If filtering succeeds, the matching recipes are displayed to the user.
- The user can select a displayed recipe to view its details.
- The user can modify the filtering criteria and apply new filters.
- The user can clear the current filters and start a new filtering operation.


4. As a cook, I want to save recipes to my favorites so that I can easily find them again later.(Isabella)
## Use Case 4: Manage Favorite Recipes

**Lead:** Isabella Mei

**User Story:**

As a cook, I want to save recipes to my favorites so that I can easily find them again later.

### 1. Use Case Description

This use case allows users to save recipes to their favorites, view their saved recipes, and remove recipes from their favorites list.

### 2. Primary Actor

User (Cook)

### 3. Preconditions

- The user has selected a recipe from the search results or recipe details page.
- The selected recipe has a valid recipe ID.

### 4. Main Success Scenario

1. The user opens a recipe's details page.
2. The user clicks the "Add to Favorites" button.
3. The system saves the selected recipe to the favorites list.
4. The system updates the UI to indicate that the recipe has been saved.
5. The user opens the Favorites page.
6. The system displays all saved recipes.
7. The user can select a saved recipe to view its details.

### 5. Alternative Scenarios

**A. Recipe Already Saved**
- If the recipe is already in the favorites list, the system prevents duplicate entries.

**B. Remove a Favorite**
1. The user clicks "Remove from Favorites" on a saved recipe.
2. The system removes the recipe from the favorites list.
3. The UI updates to reflect the change.

**C. Empty Favorites List**
- If the user has not saved any recipes, the system displays a message such as "No favorite recipes yet."

**D. Save Failure**
- If the system cannot save the recipe, it displays an error message and does not indicate that the operation succeeded.

### 6. Postconditions

- The favorites list reflects any successful additions or removals.
- The user can access their saved recipes from the Favorites page.
- If persistent storage is implemented, saved recipes remain available after restarting the application.
