package app;

import data_access.user_history.DailySummaryDataAccessObject;
import data_access.meal_generator.GenerateMealDataAccessObject;
import data_access.food_bank.InMemoryFoodBankDataAccessObject;
import data_access.user_history.InMemoryMealPlanDataAccessObject;
import data_access.food_bank.JsonFoodBankDataAccessObject;
import data_access.user_history.JsonUserHistoryDataAccessObject;
import data_access.meal_generator.SaveGeneratedDishDataAccessObject;
import data_access.external.SpoonacularRecipeDataAccessObject;
import data_access.external.TheMealDBRecipeDataAccessObject;
import data_access.external.USDAFoodDataAccessObject;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionController;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionPresenter;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionViewModel;
import interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotController;
import interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotPresenter;
import interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotViewModel;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionController;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionPresenter;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionViewModel;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionController;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionPresenter;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionViewModel;
import interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotController;
import interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotPresenter;
import interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotViewModel;
import interface_adapter.diet_history.DietHistoryController;
import interface_adapter.diet_history.DietHistoryPresenter;
import interface_adapter.diet_history.DietHistoryViewModel;
import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryPresenter;
import interface_adapter.daily_summary.DailySummaryViewModel;
import interface_adapter.planned_meal.planned_meal_slot.add_planned_meal_slot.AddPlannedMealSlotController;
import interface_adapter.planned_meal.planned_meal_slot.PlannedMealSlotPresenter;
import interface_adapter.planned_meal.planned_meal_slot.PlannedMealSlotViewModel;
import interface_adapter.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemovePlannedMealSlotController;
import interface_adapter.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionController;
import interface_adapter.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionPresenter;
import interface_adapter.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionController;
import interface_adapter.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionPresenter;
import interface_adapter.planned_meal.swap_planned_meals.SwapPlannedMealsController;
import interface_adapter.planned_meal.swap_planned_meals.SwapPlannedMealsPresenter;
import interface_adapter.food_bank.add_food.AddFoodController;
import interface_adapter.food_bank.add_food.AddFoodPresenter;
import interface_adapter.food_bank.add_food.AddFoodViewModel;
import interface_adapter.food_bank.delete_food.DeleteFoodController;
import interface_adapter.food_bank.delete_food.DeleteFoodPresenter;
import interface_adapter.food_bank.delete_food.DeleteFoodViewModel;
import interface_adapter.food_bank.edit_food.EditFoodController;
import interface_adapter.food_bank.edit_food.EditFoodPresenter;
import interface_adapter.food_bank.edit_food.EditFoodViewModel;
import interface_adapter.food_bank.import_food.ImportFoodController;
import interface_adapter.food_bank.import_food.ImportFoodPresenter;
import interface_adapter.food_bank.import_food.ImportFoodViewModel;
import interface_adapter.food_bank.search_food.SearchFoodController;
import interface_adapter.food_bank.search_food.SearchFoodPresenter;
import interface_adapter.food_bank.search_food.SearchFoodViewModel;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankController;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankPresenter;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankViewModel;
import interface_adapter.meal_generator.GenerateMealController;
import interface_adapter.meal_generator.GenerateMealPresenter;
import interface_adapter.meal_generator.GenerateMealViewModel;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionController;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionPresenter;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel;
import interface_adapter.planned_meal.create_plan.CreatePlanController;
import interface_adapter.planned_meal.create_plan.CreatePlanPresenter;
import interface_adapter.planned_meal.create_plan.CreatePlanViewModel;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import javax.swing.SwingUtilities;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInteractor;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionInteractor;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionInteractor;
import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotInteractor;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotInteractor;
import use_case.diet_history.DietHistoryDataAccessInterface;
import use_case.diet_history.DietHistoryInputBoundary;
import use_case.diet_history.DietHistoryInteractor;
import use_case.diet_history.DietHistoryOutputBoundary;
import use_case.planned_meal.create_plan.CreatePlanDataAccessInterface;
import use_case.planned_meal.create_plan.CreatePlanInputBoundary;
import use_case.planned_meal.create_plan.CreatePlanInteractor;
import use_case.planned_meal.create_plan.CreatePlanOutputBoundary;
import use_case.daily_summary.DailySummaryDataAccessInterface;
import use_case.daily_summary.DailySummaryInputBoundary;
import use_case.daily_summary.DailySummaryInteractor;
import use_case.daily_summary.DailySummaryOutputBoundary;
import use_case.planned_meal.PlannedMealDataAccessInterface;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionInputBoundary;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionInteractor;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionOutputBoundary;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionInputBoundary;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionInteractor;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionOutputBoundary;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionInputBoundary;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionInteractor;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionOutputBoundary;
import use_case.planned_meal.planned_meal_slot.add_planned_meal_slot.AddMealSlotInteractor;
import use_case.planned_meal.planned_meal_slot.MealSlotDataAccessInterface;
import use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemoveMealSlotInteractor;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsInputBoundary;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsInteractor;
import use_case.food_bank.FoodBankLookupDataAccessInterface;
import use_case.food_bank.add_food.AddFoodDataAccessInterface;
import use_case.food_bank.add_food.AddFoodInputBoundary;
import use_case.food_bank.add_food.AddFoodInteractor;
import use_case.food_bank.add_food.AddFoodOutputBoundary;
import use_case.food_bank.delete_food.DeleteFoodDataAccessInterface;
import use_case.food_bank.delete_food.DeleteFoodInputBoundary;
import use_case.food_bank.delete_food.DeleteFoodInteractor;
import use_case.food_bank.delete_food.DeleteFoodOutputBoundary;
import use_case.food_bank.edit_food.EditFoodDataAccessInterface;
import use_case.food_bank.edit_food.EditFoodInputBoundary;
import use_case.food_bank.edit_food.EditFoodInteractor;
import use_case.food_bank.edit_food.EditFoodOutputBoundary;
import use_case.food_bank.import_food.ExternalFoodDataAccessInterface;
import use_case.food_bank.import_food.ImportFoodInputBoundary;
import use_case.food_bank.import_food.ImportFoodInteractor;
import use_case.food_bank.import_food.ImportFoodOutputBoundary;
import use_case.food_bank.search_food.SearchFoodDataAccessInterface;
import use_case.food_bank.search_food.SearchFoodInputBoundary;
import use_case.food_bank.search_food.SearchFoodInteractor;
import use_case.food_bank.search_food.SearchFoodOutputBoundary;
import use_case.food_bank.view_food_bank.ViewFoodBankDataAccessInterface;
import use_case.food_bank.view_food_bank.ViewFoodBankInputBoundary;
import use_case.food_bank.view_food_bank.ViewFoodBankInteractor;
import use_case.food_bank.view_food_bank.ViewFoodBankOutputBoundary;
import use_case.meal_generator.generate_meal.GenerateMealInputBoundary;
import use_case.meal_generator.generate_meal.GenerateMealInteractor;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchHelper;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchInterface;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInteractor;
import view.daily_summary.planned_meal.AddPlannedPortionView;
import view.daily_summary.planned_meal.CreatePlanView;
import view.daily_summary.DailySummaryView;
import view.diet_history.DietHistoryView;
import view.meal_generator.GenerateMealView;
import view.food_bank.FoodBankView;
import view.food_bank.ImportFoodDialog;

/**
 * Application builder for NutriTrack.
 *
 * <p>Constructs and connects the controllers, interactors,
 * presenters, view models, and data access implementations
 * required by the application's views.</p>
 *
 * <p>All food-management use cases share the same food data
 * access object while depending on their respective
 * data access interfaces.</p>
 *
 * <p>This class belongs to the outer application layer
 * and is responsible for dependency construction.</p>
 */
public class AppBuilder {

    /** Food Bank ports, backed by the same shared repository instance. */
    private final AddFoodDataAccessInterface addFoodDataAccess;
    private final ViewFoodBankDataAccessInterface viewFoodDataAccess;
    private final SearchFoodDataAccessInterface searchFoodDataAccess;
    private final EditFoodDataAccessInterface editFoodDataAccess;
    private final DeleteFoodDataAccessInterface deleteFoodDataAccess;
    private final FoodBankLookupDataAccessInterface foodBankLookup;

    /** Meal-planning ports, backed by the same shared history instance. */
    private final CreatePlanDataAccessInterface createPlanDataAccess;
    private final PlannedMealDataAccessInterface plannedMealDataAccess;
    private final MealSlotDataAccessInterface mealSlotDataAccess;
    private final DailySummaryDataAccessInterface dailySummaryDataAccess;
    private final DietHistoryDataAccessInterface dietHistoryDataAccess;

    /** Shared by Actual slot edits and Daily Summary reads in production. */
    private final ActualMealDataAccessInterface actualMealDataAccess;

    /**
     * Constructs an in-memory application (retained for existing tests).
     * The running application will switch to the JSON constructor from Main.
     */
    public AppBuilder() {
        this(new InMemoryFoodBankDataAccessObject());
    }

    /** Retains the existing constructor used by in-memory tests. */
    public AppBuilder(InMemoryFoodBankDataAccessObject foodDataAccess) {
        this(foodDataAccess, new InMemoryMealPlanDataAccessObject(foodDataAccess));
    }

    /** Allows in-memory planning tests to supply their own Actual repository. */
    public AppBuilder(InMemoryFoodBankDataAccessObject foodDataAccess,
                      ActualMealDataAccessInterface actualMealDataAccess) {
        this(foodDataAccess, new InMemoryMealPlanDataAccessObject(foodDataAccess),
                actualMealDataAccess);
    }

    private AppBuilder(InMemoryFoodBankDataAccessObject foodDataAccess,
                       InMemoryMealPlanDataAccessObject mealPlanDataAccess) {
        this(foodDataAccess, mealPlanDataAccess,
                new DailySummaryDataAccessObject(mealPlanDataAccess), null);
    }

    private AppBuilder(InMemoryFoodBankDataAccessObject foodDataAccess,
                       InMemoryMealPlanDataAccessObject mealPlanDataAccess,
                       ActualMealDataAccessInterface actualMealDataAccess) {
        this(foodDataAccess, mealPlanDataAccess,
                new DailySummaryDataAccessObject(mealPlanDataAccess, actualMealDataAccess),
                actualMealDataAccess);
    }

    /**
     * Constructs the app with two shared JSON-backed repositories.
     * All food-management operations use foodDataAccess, and all
     * meal-history operations use userHistoryDataAccess.
     */
    public AppBuilder(JsonFoodBankDataAccessObject foodDataAccess,
                      JsonUserHistoryDataAccessObject userHistoryDataAccess) {
        this(foodDataAccess, userHistoryDataAccess,
                userHistoryDataAccess, userHistoryDataAccess);
    }

    /**
     * Assigns each use-case dependency to its interface, without requiring
     * the interactors to know which concrete repository implements it.
     */
    private <F extends FoodBankLookupDataAccessInterface & AddFoodDataAccessInterface
            & ViewFoodBankDataAccessInterface & SearchFoodDataAccessInterface
            & EditFoodDataAccessInterface & DeleteFoodDataAccessInterface,
            M extends CreatePlanDataAccessInterface & PlannedMealDataAccessInterface
                    & MealSlotDataAccessInterface>
    AppBuilder(F foodRepository, M mealRepository,
               DailySummaryDataAccessInterface summaryRepository,
               ActualMealDataAccessInterface actualRepository) {
        this.foodBankLookup = foodRepository;
        this.addFoodDataAccess = foodRepository;
        this.viewFoodDataAccess = foodRepository;
        this.searchFoodDataAccess = foodRepository;
        this.editFoodDataAccess = foodRepository;
        this.deleteFoodDataAccess = foodRepository;
        this.createPlanDataAccess = mealRepository;
        this.plannedMealDataAccess = mealRepository;
        this.mealSlotDataAccess = mealRepository;
        this.dailySummaryDataAccess = summaryRepository;

        // Reuse the same history repository for weekly read operations.
        this.dietHistoryDataAccess = new DietHistoryDataAccessInterface() {
            @Override
            public entity.DailyMealPlan findPlanByDate(java.time.LocalDate date) {
                return summaryRepository.findPlanByDate(date);
            }

            @Override
            public entity.DailyFoodLog findLogByDate(java.time.LocalDate date) {
                return summaryRepository.findLogByDate(date);
            }
        };
        this.actualMealDataAccess = actualRepository;
    }

    /**
     * Builds the unified Food Bank view.
     *
     * <p>Connects View Food Bank, Search Food, Add Food,
     * Edit Food, Delete Food, and Import Food to the same screen.</p>
     *
     * <p>Each use case has its own controller, interactor,
     * presenter, and view model. The local food interactors access
     * the same underlying food repository through their
     * respective data access interfaces. Import Food uses a separate
     * external USDA data access interface.</p>
     *
     * <p>Add Food and Edit Food use modal dialogs,
     * while Delete Food uses a confirmation dialog.</p>
     *
     * @return configured Food Bank view
     */
    public FoodBankView buildFoodBankView() {
        String apiKey = System.getenv("USDA_API_KEY");
        boolean importFoodAvailable =
                apiKey != null && !apiKey.trim().isEmpty();
        ExternalFoodDataAccessInterface externalFoodDataAccess = importFoodAvailable
                ? new USDAFoodDataAccessObject(apiKey)
                : query -> {
            throw new IOException(
                    "USDA FoodData Central API key is not configured.");
        };

        return buildFoodBankView(externalFoodDataAccess, importFoodAvailable);
    }

    FoodBankView buildFoodBankView(ExternalFoodDataAccessInterface externalFoodDataAccess,
                                   boolean importFoodAvailable) {
        // View Food Bank dependencies.
        ViewFoodBankViewModel viewFoodBankViewModel =
                new ViewFoodBankViewModel();

        ViewFoodBankOutputBoundary viewFoodBankPresenter =
                new ViewFoodBankPresenter(viewFoodBankViewModel);

        ViewFoodBankInputBoundary viewFoodBankInteractor =
                new ViewFoodBankInteractor(
                        viewFoodDataAccess,
                        viewFoodBankPresenter);

        ViewFoodBankController viewFoodBankController =
                new ViewFoodBankController(viewFoodBankInteractor);

        // Search Food dependencies.
        SearchFoodViewModel searchFoodViewModel =
                new SearchFoodViewModel();

        SearchFoodOutputBoundary searchFoodPresenter =
                new SearchFoodPresenter(searchFoodViewModel);

        SearchFoodInputBoundary searchFoodInteractor =
                new SearchFoodInteractor(
                        searchFoodDataAccess,
                        searchFoodPresenter);

        SearchFoodController searchFoodController =
                new SearchFoodController(searchFoodInteractor);

        // Add Food dependencies.
        AddFoodViewModel addFoodViewModel =
                new AddFoodViewModel();

        AddFoodOutputBoundary addFoodPresenter =
                new AddFoodPresenter(addFoodViewModel);

        AddFoodInputBoundary addFoodInteractor =
                new AddFoodInteractor(
                        addFoodDataAccess,
                        addFoodPresenter);

        AddFoodController addFoodController =
                new AddFoodController(addFoodInteractor);

        // Edit Food dependencies.
        EditFoodViewModel editFoodViewModel =
                new EditFoodViewModel();

        EditFoodOutputBoundary editFoodPresenter =
                new EditFoodPresenter(editFoodViewModel);

        EditFoodInputBoundary editFoodInteractor =
                new EditFoodInteractor(
                        editFoodDataAccess,
                        editFoodPresenter);

        EditFoodController editFoodController =
                new EditFoodController(editFoodInteractor);

        // Delete Food dependencies.
        DeleteFoodViewModel deleteFoodViewModel =
                new DeleteFoodViewModel();

        DeleteFoodOutputBoundary deleteFoodPresenter =
                new DeleteFoodPresenter(deleteFoodViewModel);

        DeleteFoodInputBoundary deleteFoodInteractor =
                new DeleteFoodInteractor(
                        deleteFoodDataAccess,
                        deleteFoodPresenter);

        DeleteFoodController deleteFoodController =
                new DeleteFoodController(deleteFoodInteractor);

        // All food-management use cases share the Food Bank screen.
        return new FoodBankView(
                viewFoodBankController,
                viewFoodBankViewModel,
                searchFoodController,
                searchFoodViewModel,
                addFoodController,
                addFoodViewModel,
                editFoodController,
                editFoodViewModel,
                deleteFoodController,
                deleteFoodViewModel,
                owner -> {
                    ImportFoodViewModel importViewModel = new ImportFoodViewModel();
                    ImportFoodOutputBoundary importPresenter =
                            new ImportFoodPresenter(importViewModel);
                    ImportFoodInputBoundary importInteractor =
                            new ImportFoodInteractor(externalFoodDataAccess, importPresenter);
                    ImportFoodController importController =
                            new ImportFoodController(importInteractor);
                    return new ImportFoodDialog(owner, importController, importViewModel,
                            addFoodController, addFoodViewModel);
                },
                importFoodAvailable);
    }

    /** Builds Meal Generator with recipe providers and FoodData Central nutrition lookup. */
    public GenerateMealView buildGenerateMealView() {
        String spoonacularKey = System.getenv("SPOONACULAR_API_KEY");
        SpoonacularRecipeDataAccessObject spoonacular = spoonacularKey == null || spoonacularKey.isBlank()
                ? null : new SpoonacularRecipeDataAccessObject(spoonacularKey);
        List<RecipeSearchDataAccessInterface> gateways = new ArrayList<>();
        try {
            gateways.add(new TheMealDBRecipeDataAccessObject(System.getenv("THEMEALDB_API_KEY")));
        } catch (IllegalArgumentException exception) {
            System.err.println("Invalid TheMealDB key format. Using the development key.");
            gateways.add(new TheMealDBRecipeDataAccessObject(null));
        }
        if (spoonacular != null) {
            gateways.add(spoonacular);
        }
        String usdaKey = System.getenv("USDA_API_KEY");
        USDAFoodDataAccessObject nutritionLookup = new USDAFoodDataAccessObject(
                usdaKey == null || usdaKey.isBlank() ? "DEMO_KEY" : usdaKey);
        return buildGenerateMealView(new RecipeSearchHelper(gateways, spoonacular, nutritionLookup));
    }

    /** Builds Meal Generator with the supplied recipe search and the shared Food Bank. */
    public GenerateMealView buildGenerateMealView(RecipeSearchInterface recipeSearch) {
        GenerateMealViewModel viewModel = new GenerateMealViewModel();
        Executor uiExecutor = task -> {
            if (SwingUtilities.isEventDispatchThread()) {
                task.run();
            } else {
                SwingUtilities.invokeLater(task);
            }
        };
        GenerateMealPresenter presenter = new GenerateMealPresenter(viewModel, uiExecutor);
        GenerateMealInputBoundary interactor = new GenerateMealInteractor(
                new GenerateMealDataAccessObject(foodBankLookup), presenter, recipeSearch);
        SaveGeneratedDishInteractor saveGeneratedDish = new SaveGeneratedDishInteractor(
                new SaveGeneratedDishDataAccessObject(plannedMealDataAccess), presenter);
        GenerateMealController controller = new GenerateMealController(interactor, saveGeneratedDish);
        return new GenerateMealView(controller, viewModel);
    }

    /**
     * Builds the Create Plan view and its dependencies.
     *
     * @return configured Create Plan view
     */
    public CreatePlanView buildCreatePlanView() {
        CreatePlanViewModel viewModel =
                new CreatePlanViewModel();

        CreatePlanOutputBoundary presenter =
                new CreatePlanPresenter(viewModel);

        CreatePlanInputBoundary interactor =
                new CreatePlanInteractor(
                        createPlanDataAccess,
                        presenter);

        CreatePlanController controller =
                new CreatePlanController(interactor);

        return new CreatePlanView(controller, viewModel);
    }

    /**
     * Builds the Add Planned Meal view and its dependencies.
     *
     * @return configured Add Planned Meal view
     */
    public AddPlannedPortionView buildAddPlannedMealView() {
        AddPlannedPortionViewModel viewModel =
                new AddPlannedPortionViewModel();

        AddPlannedPortionOutputBoundary presenter =
                new AddPlannedPortionPresenter(viewModel);

        AddPlannedPortionInputBoundary interactor =
                new AddPlannedPortionInteractor(
                        plannedMealDataAccess,
                        presenter);

        AddPlannedPortionController controller =
                new AddPlannedPortionController(interactor);

        ChangePlannedPortionOutputBoundary changePresenter =
                new ChangePlannedPortionPresenter(viewModel);

        ChangePlannedPortionInputBoundary changeInteractor =
                new ChangePlannedPortionInteractor(
                        plannedMealDataAccess, changePresenter);

        ChangePlannedPortionController changeController =
                new ChangePlannedPortionController(changeInteractor);

        RemovePlannedPortionOutputBoundary removePresenter =
                new RemovePlannedPortionPresenter(viewModel);

        RemovePlannedPortionInputBoundary removeInteractor =
                new RemovePlannedPortionInteractor(
                        plannedMealDataAccess, removePresenter);

        RemovePlannedPortionController removeController =
                new RemovePlannedPortionController(removeInteractor);

        SwapPlannedMealsPresenter swapPresenter =
                new SwapPlannedMealsPresenter(viewModel);

        SwapPlannedMealsInputBoundary swapInteractor =
                new SwapPlannedMealsInteractor(
                        plannedMealDataAccess, swapPresenter);

        SwapPlannedMealsController swapController =
                new SwapPlannedMealsController(swapInteractor);

        return new AddPlannedPortionView(
                controller, changeController, removeController,
                swapController, viewModel);
    }

    /**
     * Builds the Daily Summary view and its dependencies.
     *
     * @return configured Daily Summary view
     */
    public DailySummaryView buildDailySummaryView() {

        DailySummaryViewModel viewModel =
                new DailySummaryViewModel();

        DailySummaryOutputBoundary presenter =
                new DailySummaryPresenter(viewModel);

        DailySummaryInputBoundary interactor =
                new DailySummaryInteractor(dailySummaryDataAccess, presenter);

        DailySummaryController controller =
                new DailySummaryController(interactor);

        DailySummaryView summaryView = new DailySummaryView(controller, viewModel);

        CreatePlanViewModel createViewModel = new CreatePlanViewModel();
        CreatePlanController createController = new CreatePlanController(
                new CreatePlanInteractor(createPlanDataAccess,
                        new CreatePlanPresenter(createViewModel)));

        PlannedMealSlotViewModel slotViewModel = new PlannedMealSlotViewModel();
        PlannedMealSlotPresenter slotPresenter = new PlannedMealSlotPresenter(slotViewModel);
        AddPlannedMealSlotController addSlotController = new AddPlannedMealSlotController(
                new AddMealSlotInteractor(mealSlotDataAccess, slotPresenter));
        RemovePlannedMealSlotController removeSlotController = new RemovePlannedMealSlotController(
                new RemoveMealSlotInteractor(mealSlotDataAccess, slotPresenter));

        summaryView.configurePlannedMealSlots(createController, createViewModel,
                addSlotController, removeSlotController, slotViewModel);

        AddPlannedPortionViewModel addFoodViewModel = new AddPlannedPortionViewModel();
        AddPlannedPortionController addFoodController = new AddPlannedPortionController(
                new AddPlannedPortionInteractor(plannedMealDataAccess,
                        new AddPlannedPortionPresenter(addFoodViewModel)));
        summaryView.configurePlannedFoodAdding(addFoodController, addFoodViewModel);

        RemovePlannedPortionController removeFoodController = new RemovePlannedPortionController(
                new RemovePlannedPortionInteractor(plannedMealDataAccess,
                        new RemovePlannedPortionPresenter(addFoodViewModel)));
        summaryView.configurePlannedFoodRemoval(removeFoodController, addFoodViewModel);

        ChangePlannedPortionController changeFoodController = new ChangePlannedPortionController(
                new ChangePlannedPortionInteractor(plannedMealDataAccess,
                        new ChangePlannedPortionPresenter(addFoodViewModel)));
        summaryView.configurePlannedFoodChanging(changeFoodController, addFoodViewModel);

        SwapPlannedMealsController swapMealsController = new SwapPlannedMealsController(
                new SwapPlannedMealsInteractor(plannedMealDataAccess,
                        new SwapPlannedMealsPresenter(addFoodViewModel)));
        summaryView.configurePlannedMealSwapping(swapMealsController, addFoodViewModel);

        if (actualMealDataAccess != null) {
            AddActualMealSlotViewModel addActualViewModel = new AddActualMealSlotViewModel();
            AddActualMealSlotController addActualController = new AddActualMealSlotController(
                    new AddActualMealSlotInteractor(actualMealDataAccess,
                            new AddActualMealSlotPresenter(addActualViewModel)));

            RemoveActualMealSlotViewModel removeActualViewModel =
                    new RemoveActualMealSlotViewModel();
            RemoveActualMealSlotController removeActualController =
                    new RemoveActualMealSlotController(
                            new RemoveActualMealSlotInteractor(actualMealDataAccess,
                                    new RemoveActualMealSlotPresenter(removeActualViewModel)));

            summaryView.configureActualMealSlots(addActualController, addActualViewModel,
                    removeActualController, removeActualViewModel);

            AddActualPortionViewModel addFoodModel = new AddActualPortionViewModel();
            AddActualPortionController addFoodControllerActual = new AddActualPortionController(
                    new AddActualPortionInteractor(actualMealDataAccess, foodBankLookup,
                            new AddActualPortionPresenter(addFoodModel)));
            summaryView.configureActualFoodAdding(addFoodControllerActual, addFoodModel);

            RemoveActualPortionViewModel removeFoodModel = new RemoveActualPortionViewModel();
            RemoveActualPortionController removeFoodControllerActual = new RemoveActualPortionController(
                    new RemoveActualPortionInteractor(actualMealDataAccess,
                            new RemoveActualPortionPresenter(removeFoodModel)));
            summaryView.configureActualFoodRemoval(removeFoodControllerActual, removeFoodModel);

            ChangeActualPortionViewModel changeFoodModel = new ChangeActualPortionViewModel();
            ChangeActualPortionController changeFoodControllerActual = new ChangeActualPortionController(
                    new ChangeActualPortionInteractor(actualMealDataAccess,
                            new ChangeActualPortionPresenter(changeFoodModel)));
            summaryView.configureActualFoodChanging(changeFoodControllerActual, changeFoodModel);
        }
        return summaryView;
    }

    /**
     * Builds the Diet History view using the shared history repository.
     *
     * @return configured Diet History view
     */
    public DietHistoryView buildDietHistoryView() {

        DietHistoryViewModel viewModel =
                new DietHistoryViewModel();

        DietHistoryOutputBoundary presenter =
                new DietHistoryPresenter(viewModel);

        DietHistoryInputBoundary interactor =
                new DietHistoryInteractor(
                        dietHistoryDataAccess, presenter);

        DietHistoryController controller =
                new DietHistoryController(interactor);

        return new DietHistoryView(controller, viewModel);
    }

}
