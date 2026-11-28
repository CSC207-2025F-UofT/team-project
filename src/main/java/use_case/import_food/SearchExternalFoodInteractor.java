package use_case.import_food;

import entity.FoodItem;
import use_case.view_food_bank.ViewFoodBankDataAccessInterface;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SearchExternalFoodInteractor implements SearchExternalFoodInputBoundary {
    private final ViewFoodBankDataAccessInterface foodBank;
    private final FoodDataGateway gateway;
    private final SearchExternalFoodOutputBoundary presenter;

    public SearchExternalFoodInteractor(ViewFoodBankDataAccessInterface foodBank,
                                        FoodDataGateway gateway,
                                        SearchExternalFoodOutputBoundary presenter) {
        this.foodBank = foodBank;
        this.gateway = gateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(SearchExternalFoodInputData inputData) {
        String query = inputData == null ? null : inputData.getQuery();
        if (query == null || query.isBlank()) {
            presenter.presentSearchFailure("Enter a food name.");
            return;
        }

        String term = query.strip().toLowerCase(Locale.ROOT);
        List<FoodSearchMatch> matches = new ArrayList<>();
        try {
            for (FoodItem food : foodBank.getAllFoods()) {
                if (food.getName().toLowerCase(Locale.ROOT).contains(term)) {
                    matches.add(FoodSearchMatch.local(food));
                }
            }
            if (matches.isEmpty()) {
                gateway.search(query.strip()).forEach((id, name) ->
                        matches.add(FoodSearchMatch.external(id, name)));
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            presenter.presentSearchFailure("Ingredient search interrupted.");
            return;
        } catch (IOException | IllegalArgumentException exception) {
            presenter.presentSearchFailure("Could not search for ingredients.");
            return;
        }

        presenter.presentResults(new SearchExternalFoodOutputData(matches));
    }

    @Override
    public void select(FoodSearchMatch match) {
        if (match == null) {
            presenter.presentSelectionFailure("Select an ingredient.");
            return;
        }

        FoodItem food = match.getLocalFood();
        if (food == null) {
            try {
                food = gateway.getFood(match.getExternalId());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                presenter.presentSelectionFailure("Nutrition lookup interrupted.");
                return;
            } catch (IOException | IllegalArgumentException exception) {
                presenter.presentSelectionFailure("Could not load nutrition data for this ingredient.");
                return;
            }
        }
        if (food == null) {
            presenter.presentSelectionFailure("No nutrition data was found for this ingredient.");
            return;
        }
        presenter.presentFood(food);
    }

    @Override
    public void loadCatalog() {
        presenter.presentCatalog(foodBank.getAllFoods());
    }
}
