package use_case.import_food;

import data_access.InMemoryFoodDataAccessObject;
import entity.FoodItem;
import entity.NutritionTotals;
import interface_adapter.import_food.SearchExternalFoodController;
import interface_adapter.import_food.SearchExternalFoodPresenter;
import interface_adapter.import_food.SearchExternalFoodViewModel;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchExternalFoodFlowTest {
    private final InMemoryFoodDataAccessObject foodBank = new InMemoryFoodDataAccessObject();
    private final SearchExternalFoodViewModel viewModel = new SearchExternalFoodViewModel();

    @Test
    void checksFoodBankBeforeExternalSearchAndUsesItsNutrition() {
        FoodItem salmon = new FoodItem("salmon", "My Salmon", new NutritionTotals(200, 10, 0, 5));
        foodBank.addFood(salmon);
        AtomicInteger requests = new AtomicInteger();
        SearchExternalFoodController controller = controller(requests, false);
        controller.search("  SALMON ");

        assertEquals(1, viewModel.getOptions().size());
        assertEquals("My Salmon (Food Bank)", viewModel.getOptions().get(0).toString());
        controller.select(viewModel.getOptions().get(0));

        assertEquals(salmon, viewModel.getSelectedFood().food);
        assertEquals(0, requests.get());
        assertEquals(1, foodBank.getAllFoods().size());
    }

    @Test
    void searchesAndLoadsUsdaWhenLocalFoodIsMissing() {
        AtomicInteger requests = new AtomicInteger();
        SearchExternalFoodController controller = controller(requests, false);
        controller.search("avocado");

        assertEquals("Avocado (USDA)", viewModel.getOptions().get(0).toString());
        controller.select(viewModel.getOptions().get(0));

        assertEquals("Avocado", viewModel.getSelectedFood().food.getName());
        assertEquals(2, requests.get());
        assertTrue(foodBank.getAllFoods().isEmpty());
    }

    @Test
    void invalidQueryAndGatewayFailureDoNotLeaveSelectableResults() {
        AtomicInteger requests = new AtomicInteger();
        SearchExternalFoodController controller = controller(requests, true);
        controller.search(" ");
        assertEquals(0, requests.get());
        assertEquals("Enter a food name.", viewModel.getSearchStatus());

        controller.search("avocado");

        assertEquals(1, requests.get());
        assertTrue(viewModel.getOptions().isEmpty());
        assertEquals("Could not search for ingredients.", viewModel.getSearchStatus());
        assertNull(viewModel.getSelectedFood());
    }

    private SearchExternalFoodController controller(AtomicInteger requests, boolean fail) {
        FoodDataGateway usda = new FoodDataGateway() {
            @Override
            public Map<Integer, String> search(String query) throws IOException {
                requests.incrementAndGet();
                if (fail) {
                    throw new IOException("offline");
                }
                return Map.of(1, "Avocado");
            }

            @Override
            public FoodItem getFood(int foodId) {
                requests.incrementAndGet();
                assertEquals(1, foodId);
                return new FoodItem("usda-1", "Avocado", new NutritionTotals(160, 2, 8, 15));
            }
        };
        return new SearchExternalFoodController(
                new SearchExternalFoodInteractor(foodBank, usda, new SearchExternalFoodPresenter(viewModel)));
    }
}
