package app;

import data_access.DailySummaryDataAccessObject;
import data_access.GenerateMealDataAccessAdapter;
import data_access.InMemoryFoodDataAccessObject;
import data_access.InMemoryMealPlanDataAccessObject;
import data_access.JsonFoodDataAccessObject;
import data_access.JsonUserHistoryDataAccessObject;
import data_access.SaveGeneratedDishDataAccessAdapter;
import data_access.external.SpoonacularRecipeClient;
import data_access.external.TheMealDbClient;
import data_access.external.USDAFoodDataAccessObject;

import interface_adapter.food_bank.add_food.AddFoodController;
import interface_adapter.food_bank.add_food.AddFoodPresenter;
import interface_adapter.food_bank.add_food.AddFoodViewModel;

import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryPresenter;
import interface_adapter.daily_summary.DailySummaryViewModel;
import interface_adapter.actual_meal.AddActualMealSlotController;
import interface_adapter.actual_meal.AddActualMealSlotPresenter;
import interface_adapter.actual_meal.AddActualMealSlotViewModel;
import interface_adapter.actual_meal.RemoveActualMealSlotController;
import interface_adapter.actual_meal.RemoveActualMealSlotPresenter;
import interface_adapter.actual_meal.RemoveActualMealSlotViewModel;
import interface_adapter.actual_meal.AddActualFoodController;
import interface_adapter.actual_meal.AddActualFoodPresenter;
import interface_adapter.actual_meal.AddActualFoodViewModel;
import interface_adapter.actual_meal.RemoveActualFoodController;
import interface_adapter.actual_meal.RemoveActualFoodPresenter;
import interface_adapter.actual_meal.RemoveActualFoodViewModel;
import interface_adapter.actual_meal.ChangeActualFoodController;
import interface_adapter.actual_meal.ChangeActualFoodPresenter;
import interface_adapter.actual_meal.ChangeActualFoodViewModel;
import interface_adapter.edit_meal_slot.AddMealSlotController;
import interface_adapter.edit_meal_slot.RemoveMealSlotController;
import interface_adapter.edit_meal_slot.MealSlotEditPresenter;
import interface_adapter.edit_meal_slot.MealSlotEditViewModel;

import interface_adapter.food_bank.delete_food.DeleteFoodController;
import interface_adapter.food_bank.delete_food.DeleteFoodPresenter;
import interface_adapter.food_bank.delete_food.DeleteFoodViewModel;

import interface_adapter.food_bank.edit_food.EditFoodController;
import interface_adapter.food_bank.edit_food.EditFoodPresenter;
import interface_adapter.food_bank.edit_food.EditFoodViewModel;

import interface_adapter.edit_planned_meal.ChangePlannedPortionController;
import interface_adapter.edit_planned_meal.ChangePlannedPortionPresenter;
import interface_adapter.edit_planned_meal.RemovePlannedPortionController;
import interface_adapter.edit_planned_meal.RemovePlannedPortionPresenter;
import interface_adapter.edit_planned_meal.SwapPlannedMealsController;
import interface_adapter.edit_planned_meal.SwapPlannedMealsPresenter;
import interface_adapter.generate_meal.GenerateMealController;
import interface_adapter.generate_meal.GenerateMealPresenter;
import interface_adapter.generate_meal.GenerateMealViewModel;

import interface_adapter.food_bank.import_food.ImportFoodController;
import interface_adapter.food_bank.import_food.ImportFoodPresenter;
import interface_adapter.food_bank.import_food.ImportFoodViewModel;

import interface_adapter.meal_planning.AddPlannedMealController;
import interface_adapter.meal_planning.AddPlannedMealPresenter;
import interface_adapter.meal_planning.AddPlannedMealViewModel;
import interface_adapter.meal_planning.CreatePlanController;
import interface_adapter.meal_planning.CreatePlanPresenter;
import interface_adapter.meal_planning.CreatePlanViewModel;

import interface_adapter.food_bank.search_food.SearchFoodController;
import interface_adapter.food_bank.search_food.SearchFoodPresenter;
import interface_adapter.food_bank.search_food.SearchFoodViewModel;

import interface_adapter.food_bank.view_food_bank.ViewFoodBankController;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankPresenter;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankViewModel;

import use_case.food_bank.FoodBankLookup;
import use_case.food_bank.add_food.AddFoodDataAccessInterface;
import use_case.food_bank.delete_food.DeleteFoodDataAccessInterface;
import use_case.food_bank.edit_food.EditFoodDataAccessInterface;
import use_case.food_bank.search_food.SearchFoodDataAccessInterface;
import use_case.food_bank.view_food_bank.ViewFoodBankDataAccessInterface;
import use_case.create_plan.CreatePlanDataAccessInterface;
import use_case.edit_meal.PlannedMealDataAccessInterface;
import use_case.edit_meal.slot.MealSlotDataAccessInterface;

import use_case.food_bank.add_food.AddFoodInputBoundary;
import use_case.food_bank.add_food.AddFoodInteractor;
import use_case.food_bank.add_food.AddFoodOutputBoundary;

import use_case.daily_summary.DailySummaryDataAccessInterface;
import use_case.daily_summary.DailySummaryInputBoundary;
import use_case.daily_summary.DailySummaryInteractor;
import use_case.daily_summary.DailySummaryOutputBoundary;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.slot.AddActualMealSlotInteractor;
import use_case.actual_meal.slot.RemoveActualMealSlotInteractor;
import use_case.actual_meal.food.AddActualFoodInteractor;
import use_case.actual_meal.food.RemoveActualFoodInteractor;
import use_case.actual_meal.food.ChangeActualFoodInteractor;

import use_case.food_bank.delete_food.DeleteFoodInputBoundary;
import use_case.food_bank.delete_food.DeleteFoodInteractor;
import use_case.food_bank.delete_food.DeleteFoodOutputBoundary;

import use_case.food_bank.edit_food.EditFoodInputBoundary;
import use_case.food_bank.edit_food.EditFoodInteractor;
import use_case.food_bank.edit_food.EditFoodOutputBoundary;
import use_case.meal_generator.generate_meal.GenerateMealInputBoundary;
import use_case.meal_generator.generate_meal.GenerateMealInteractor;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishDataAccessInterface.GeneratedIngredientStore;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInteractor;
import use_case.meal_generator.search_recipe.SearchRecipeDataAccessInterface;
import use_case.meal_generator.search_recipe.SearchRecipeInputBoundary;
import use_case.meal_generator.search_recipe.SearchRecipeInteractor;

import use_case.food_bank.import_food.ExternalFoodDataAccessInterface;
import use_case.food_bank.import_food.ImportFoodInputBoundary;
import use_case.food_bank.import_food.ImportFoodInteractor;
import use_case.food_bank.import_food.ImportFoodOutputBoundary;

import use_case.food_bank.search_food.SearchFoodInputBoundary;
import use_case.food_bank.search_food.SearchFoodInteractor;
import use_case.food_bank.search_food.SearchFoodOutputBoundary;

import use_case.edit_meal.change.ChangePlannedPortionInputBoundary;
import use_case.edit_meal.change.ChangePlannedPortionInteractor;
import use_case.edit_meal.change.ChangePlannedPortionOutputBoundary;

import use_case.edit_meal.add.AddPlannedMealInputBoundary;
import use_case.edit_meal.add.AddPlannedMealInteractor;
import use_case.edit_meal.add.AddPlannedMealOutputBoundary;

import use_case.edit_meal.remove.RemovePlannedPortionInputBoundary;
import use_case.edit_meal.remove.RemovePlannedPortionInteractor;
import use_case.edit_meal.remove.RemovePlannedPortionOutputBoundary;

import use_case.edit_meal.swap.SwapPlannedMealsInputBoundary;
import use_case.edit_meal.swap.SwapPlannedMealsInteractor;
import use_case.edit_meal.slot.AddMealSlotInteractor;
import use_case.edit_meal.slot.RemoveMealSlotInteractor;

import use_case.create_plan.CreatePlanInputBoundary;
import use_case.create_plan.CreatePlanInteractor;
import use_case.create_plan.CreatePlanOutputBoundary;

import use_case.food_bank.view_food_bank.ViewFoodBankInputBoundary;
import use_case.food_bank.view_food_bank.ViewFoodBankInteractor;
import use_case.food_bank.view_food_bank.ViewFoodBankOutputBoundary;

import view.AddPlannedMealView;
import view.CreatePlanView;
import view.DailySummaryView;
import view.DietHistoryView;
import interface_adapter.browse_diet_history.BrowseDietHistoryController;
import interface_adapter.browse_diet_history.BrowseDietHistoryPresenter;
import interface_adapter.browse_diet_history.BrowseDietHistoryViewModel;
import use_case.browse_diet_history.BrowseDietHistoryDataAccessInterface;
import use_case.browse_diet_history.BrowseDietHistoryInputBoundary;
import use_case.browse_diet_history.BrowseDietHistoryOutputBoundary;
import use_case.browse_diet_history.BrowseDietHistoryInteractor;
import view.food_bank.FoodBankView;
import view.food_bank.ImportFoodDialog;
import view.GenerateMealView;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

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
    private final FoodBankLookup foodBankLookup;
    private final GeneratedIngredientStore generatedIngredientStore;

    /** Meal-planning ports, backed by the same shared history instance. */
    private final CreatePlanDataAccessInterface createPlanDataAccess;
    private final PlannedMealDataAccessInterface plannedMealDataAccess;
    private final MealSlotDataAccessInterface mealSlotDataAccess;
    private final DailySummaryDataAccessInterface dailySummaryDataAccess;
    private final BrowseDietHistoryDataAccessInterface dietHistoryDataAccess;

    /** Shared by Actual slot edits and Daily Summary reads in production. */
    private final ActualMealDataAccessInterface actualMealDataAccess;

    /**
     * Constructs an in-memory application (retained for existing tests).
     * The running application will switch to the JSON constructor from Main.
     */
    public AppBuilder() {
        this(new InMemoryFoodDataAccessObject());
    }

    /** Retains the existing constructor used by in-memory tests. */
    public AppBuilder(InMemoryFoodDataAccessObject foodDataAccess) {
        this(foodDataAccess, new InMemoryMealPlanDataAccessObject(foodDataAccess));
    }

    /** Allows in-memory planning tests to supply their own Actual repository. */
    public AppBuilder(InMemoryFoodDataAccessObject foodDataAccess,
                      ActualMealDataAccessInterface actualMealDataAccess) {
        this(foodDataAccess, new InMemoryMealPlanDataAccessObject(foodDataAccess),
                actualMealDataAccess);
    }

    private AppBuilder(InMemoryFoodDataAccessObject foodDataAccess,
                       InMemoryMealPlanDataAccessObject mealPlanDataAccess) {
        this(foodDataAccess, mealPlanDataAccess,
                new DailySummaryDataAccessObject(mealPlanDataAccess), null);
    }

    private AppBuilder(InMemoryFoodDataAccessObject foodDataAccess,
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
    public AppBuilder(JsonFoodDataAccessObject foodDataAccess,
                      JsonUserHistoryDataAccessObject userHistoryDataAccess) {
        this(foodDataAccess, userHistoryDataAccess,
                userHistoryDataAccess, userHistoryDataAccess);
    }

    /**
     * Assigns each use-case dependency to its interface, without requiring
     * the interactors to know which concrete repository implements it.
     */
    private <F extends FoodBankLookup & AddFoodDataAccessInterface
            & ViewFoodBankDataAccessInterface & SearchFoodDataAccessInterface
            & EditFoodDataAccessInterface & DeleteFoodDataAccessInterface & GeneratedIngredientStore,
            M extends CreatePlanDataAccessInterface & PlannedMealDataAccessInterface
                    & MealSlotDataAccessInterface>
    AppBuilder(F foodRepository, M mealRepository,
               DailySummaryDataAccessInterface summaryRepository,
               ActualMealDataAccessInterface actualRepository) {
        this.foodBankLookup = foodRepository;
        this.generatedIngredientStore = foodRepository;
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
        this.dietHistoryDataAccess = new BrowseDietHistoryDataAccessInterface() {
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
        SpoonacularRecipeClient spoonacular = spoonacularKey == null || spoonacularKey.isBlank()
                ? null : new SpoonacularRecipeClient(spoonacularKey);
        List<SearchRecipeDataAccessInterface> gateways = new ArrayList<>();
        try {
            gateways.add(new TheMealDbClient(System.getenv("THEMEALDB_API_KEY")));
        } catch (IllegalArgumentException exception) {
            System.err.println("Invalid TheMealDB key format. Using the development key.");
            gateways.add(new TheMealDbClient(null));
        }
        if (spoonacular != null) {
            gateways.add(spoonacular);
        }
        String usdaKey = System.getenv("USDA_API_KEY");
        ExternalFoodDataAccessInterface nutritionLookup = new USDAFoodDataAccessObject(
                usdaKey == null || usdaKey.isBlank() ? "DEMO_KEY" : usdaKey);
        return buildGenerateMealView(new SearchRecipeInteractor(gateways, spoonacular, nutritionLookup));
    }

    /** Builds Meal Generator with the supplied recipe search and the shared Food Bank. */
    public GenerateMealView buildGenerateMealView(SearchRecipeInputBoundary recipeSearch) {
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
                new GenerateMealDataAccessAdapter(foodBankLookup), presenter, recipeSearch);
        SaveGeneratedDishInteractor saveGeneratedDish = new SaveGeneratedDishInteractor(
                new SaveGeneratedDishDataAccessAdapter(plannedMealDataAccess), presenter, generatedIngredientStore);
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
    public AddPlannedMealView buildAddPlannedMealView() {
        AddPlannedMealViewModel viewModel =
                new AddPlannedMealViewModel();

        AddPlannedMealOutputBoundary presenter =
                new AddPlannedMealPresenter(viewModel);

        AddPlannedMealInputBoundary interactor =
                new AddPlannedMealInteractor(
                        plannedMealDataAccess,
                        presenter);

        AddPlannedMealController controller =
                new AddPlannedMealController(interactor);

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

        return new AddPlannedMealView(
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

        MealSlotEditViewModel slotViewModel = new MealSlotEditViewModel();
        MealSlotEditPresenter slotPresenter = new MealSlotEditPresenter(slotViewModel);
        AddMealSlotController addSlotController = new AddMealSlotController(
                new AddMealSlotInteractor(mealSlotDataAccess, slotPresenter));
        RemoveMealSlotController removeSlotController = new RemoveMealSlotController(
                new RemoveMealSlotInteractor(mealSlotDataAccess, slotPresenter));

        summaryView.configurePlannedMealSlots(createController, createViewModel,
                addSlotController, removeSlotController, slotViewModel);

        AddPlannedMealViewModel addFoodViewModel = new AddPlannedMealViewModel();
        AddPlannedMealController addFoodController = new AddPlannedMealController(
                new AddPlannedMealInteractor(plannedMealDataAccess,
                        new AddPlannedMealPresenter(addFoodViewModel)));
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

            AddActualFoodViewModel addFoodModel = new AddActualFoodViewModel();
            AddActualFoodController addFoodControllerActual = new AddActualFoodController(
                    new AddActualFoodInteractor(actualMealDataAccess, foodBankLookup,
                            new AddActualFoodPresenter(addFoodModel)));
            summaryView.configureActualFoodAdding(addFoodControllerActual, addFoodModel);

            RemoveActualFoodViewModel removeFoodModel = new RemoveActualFoodViewModel();
            RemoveActualFoodController removeFoodControllerActual = new RemoveActualFoodController(
                    new RemoveActualFoodInteractor(actualMealDataAccess,
                            new RemoveActualFoodPresenter(removeFoodModel)));
            summaryView.configureActualFoodRemoval(removeFoodControllerActual, removeFoodModel);

            ChangeActualFoodViewModel changeFoodModel = new ChangeActualFoodViewModel();
            ChangeActualFoodController changeFoodControllerActual = new ChangeActualFoodController(
                    new ChangeActualFoodInteractor(actualMealDataAccess,
                            new ChangeActualFoodPresenter(changeFoodModel)));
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

        BrowseDietHistoryViewModel viewModel =
                new BrowseDietHistoryViewModel();

        BrowseDietHistoryOutputBoundary presenter =
                new BrowseDietHistoryPresenter(viewModel);

        BrowseDietHistoryInputBoundary interactor =
                new BrowseDietHistoryInteractor(
                        dietHistoryDataAccess, presenter);

        BrowseDietHistoryController controller =
                new BrowseDietHistoryController(interactor);

        return new DietHistoryView(controller, viewModel);
    }

}
