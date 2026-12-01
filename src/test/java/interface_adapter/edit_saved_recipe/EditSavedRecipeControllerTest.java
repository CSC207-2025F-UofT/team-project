package interface_adapter.edit_saved_recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.edit_saved_recipe.EditSavedRecipeInputBoundary;
import use_case.edit_saved_recipe.EditSavedRecipeInputData;
import use_case.edit_saved_recipe.IngredientData;

class EditSavedRecipeControllerTest {

    @Test
    void executePassesApiIdNotesAndServingsOnce() {
        // Arrange: recording fake input boundary, controller on that fake
        RecordingInputBoundary inputBoundary = new RecordingInputBoundary();
        EditSavedRecipeController controller = new EditSavedRecipeController(inputBoundary);

        // Act
        controller.execute("52772", "Less salt", 6, List.of("Soy Sauce"), List.of("1/2 cup"));

        // Assert: called exactly once; apiId, notes and servings match
        assertEquals(1, inputBoundary.callCount);
        assertEquals("52772", inputBoundary.lastInputData.getApiId());
        assertEquals("Less salt", inputBoundary.lastInputData.getNotes());
        assertEquals(6, inputBoundary.lastInputData.getServings());
    }

    @Test
    void executePairsIngredientRowsInOrder() {
        // Arrange: recording fake, controller, two names and two measures
        RecordingInputBoundary inputBoundary = new RecordingInputBoundary();
        EditSavedRecipeController controller = new EditSavedRecipeController(inputBoundary);
        List<String> names = List.of("Soy Sauce", "Water");
        List<String> measures = List.of("1/2 cup", "1 cup");

        // Act
        controller.execute("52772", "", 4, names, measures);

        // Assert: 2 rows; row 0 is Soy Sauce / 1/2 cup, row 1 is Water / 1 cup
        List<IngredientData> rows = inputBoundary.lastInputData.getIngredients();
        assertEquals(2, rows.size());
        assertEquals("Soy Sauce", rows.get(0).getName());
        assertEquals("1/2 cup", rows.get(0).getMeasure());
        assertEquals("Water", rows.get(1).getName());
        assertEquals("1 cup", rows.get(1).getMeasure());
    }

    @Test
    void executeRejectsIngredientListsOfDifferentLengths() {
        // Arrange: recording fake, controller, 2 names and 1 measure
        RecordingInputBoundary inputBoundary = new RecordingInputBoundary();
        EditSavedRecipeController controller = new EditSavedRecipeController(inputBoundary);
        List<String> names = List.of("Soy Sauce", "Water");
        List<String> measures = List.of("1/2 cup");

        // Act + Assert: the controller throws
        assertThrows(IllegalArgumentException.class,
                () -> controller.execute("52772", "", 4, names, measures));

        // Assert: the fake was never called
        assertEquals(0, inputBoundary.callCount);
    }

    private static class RecordingInputBoundary implements EditSavedRecipeInputBoundary {
        int callCount = 0;
        EditSavedRecipeInputData lastInputData = null;

        @Override
        public void execute(EditSavedRecipeInputData inputData) {
            callCount++;
            lastInputData = inputData;
        }
    }
}
