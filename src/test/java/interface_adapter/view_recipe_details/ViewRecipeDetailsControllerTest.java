package interface_adapter.view_recipe_details;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.view_recipe_details.ViewRecipeDetailsInputBoundary;
import use_case.view_recipe_details.ViewRecipeDetailsInputData;

class ViewRecipeDetailsControllerTest {

    @Test
    void executePassesApiIdToUseCaseOnce() {
        // Arrange: a controller on a fake input boundary that records each call
        RecordingInputBoundary inputBoundary = new RecordingInputBoundary();
        ViewRecipeDetailsController controller = new ViewRecipeDetailsController(inputBoundary);

        // Act
        controller.execute("52772");

        // Assert: one call, carrying the same apiId
        assertEquals(1, inputBoundary.received.size());
        assertEquals("52772", inputBoundary.received.get(0).getApiId());
    }

    private static class RecordingInputBoundary implements ViewRecipeDetailsInputBoundary {
        final List<ViewRecipeDetailsInputData> received = new ArrayList<>();

        @Override
        public void execute(ViewRecipeDetailsInputData inputData) {
            received.add(inputData);
        }
    }
}
