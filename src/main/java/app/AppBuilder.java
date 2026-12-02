package app;

import data_access.MealDbApiGateway;
import data_access.SqliteGroceryListDataAccessObject;
import data_access.SqliteMealPlanDataAccessObject;
import data_access.SqliteRecipeDataAccessObject;
import data_access.InMemoryRecipeEditHistory;
import interface_adapter.undo_edit.UndoEditController;
import interface_adapter.undo_edit.UndoEditPresenter;
import interface_adapter.undo_edit.UndoEditViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.edit_saved_recipe.EditRecipeFormPresenter;
import interface_adapter.edit_saved_recipe.EditSavedRecipeController;
import interface_adapter.edit_saved_recipe.EditSavedRecipePresenter;
import interface_adapter.edit_saved_recipe.EditSavedRecipeViewModel;
import interface_adapter.grocery_list.CheckOffGroceryItemController;
import interface_adapter.grocery_list.CheckOffGroceryItemPresenter;
import interface_adapter.grocery_list.GenerateGroceryListController;
import interface_adapter.grocery_list.GenerateGroceryListPresenter;
import interface_adapter.grocery_list.GroceryListViewModel;
import interface_adapter.grocery_list.LoadGroceryListController;
import interface_adapter.grocery_list.LoadGroceryListPresenter;
import interface_adapter.meal_plan.MealPlanViewModel;
import interface_adapter.meal_plan.ViewMealPlanController;
import interface_adapter.save_recipe.SaveRecipeController;
import interface_adapter.save_recipe.SaveRecipePresenter;
import interface_adapter.save_recipe.SaveRecipeViewModel;
import interface_adapter.search.SearchController;
import interface_adapter.search.SearchPresenter;
import interface_adapter.search.SearchViewModel;
import interface_adapter.view_recipe_details.RecipeDetailsViewModel;
import interface_adapter.view_recipe_details.ViewRecipeDetailsController;
import interface_adapter.view_recipe_details.ViewRecipeDetailsPresenter;
import interface_adapter.view_saved_recipes.ViewSavedRecipesController;
import interface_adapter.view_saved_recipes.ViewSavedRecipesPresenter;
import interface_adapter.view_saved_recipes.ViewSavedRecipesViewModel;
import use_case.undo_edit.UndoEditInteractor;
import use_case.check_off_grocery_item.CheckOffGroceryItemInteractor;
import use_case.edit_saved_recipe.EditSavedRecipeInteractor;
import use_case.generate_grocery_list.GenerateGroceryListInteractor;
import use_case.load_grocery_list.LoadGroceryListInteractor;
import use_case.save_recipe.SaveRecipeInteractor;
import use_case.search_recipes.SearchRecipesInteractor;
import use_case.view_recipe_details.ViewRecipeDetailsInteractor;
import use_case.view_saved_recipes.ViewSavedRecipesInteractor;
import view.EditRecipeView;
import view.GroceryListView;
import view.MealPlanView;
import view.RecipeDetailsDialog;
import view.SaveRecipePanel;
import view.SearchView;
import view.ViewManager;
import view.SavedRecipesView;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Builds the app: creates the data access objects, wires each use case
 * (interactor, presenter, controller, view model, view) and puts the views in
 * a card layout managed by the {@link ViewManager}.
 *
 * <p>Usage: call the {@code add...} methods, then {@link #build()}.</p>
 */
public class AppBuilder {
    private static final String HOME_VIEW_NAME = "home";

    // One database file for every SQLite DAO in the app. Tests use their own temporary file.
    private static final String DATABASE_URL = "jdbc:sqlite:solid_meals.db";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // Data access. Saved recipes, the meal plan and the grocery list are all stored in
    // SQLite, in one file. Order matters: the plan looks its recipes up through
    // recipeDataAccess, and the grocery list reads the plan through mealPlanDataAccess.
    private final MealDbApiGateway mealDbApiGateway = new MealDbApiGateway();
    private final SqliteRecipeDataAccessObject recipeDataAccess =
            new SqliteRecipeDataAccessObject(DATABASE_URL);
    private final SqliteMealPlanDataAccessObject mealPlanDataAccess =
            new SqliteMealPlanDataAccessObject(DATABASE_URL, recipeDataAccess);
    // Reads the plan through mealPlanDataAccess on every call, so meals planned later are included.
    private final SqliteGroceryListDataAccessObject groceryListDataAccess =
            new SqliteGroceryListDataAccessObject(DATABASE_URL, mealPlanDataAccess::getMealPlan);
    // Undo Edit's caretaker (Memento pattern): one instance shared by Edit Saved Recipe, which
    // records a snapshot before each save, and Undo Edit, which takes the latest one back.
    private final InMemoryRecipeEditHistory recipeEditHistory = new InMemoryRecipeEditHistory();

    // View Recipe Details pop-up: one dialog and one controller, shared by Saved Recipes' View
    // button and the search screen's Details button. The dialog listens to the view model.
    private final RecipeDetailsViewModel recipeDetailsViewModel = new RecipeDetailsViewModel();
    private final RecipeDetailsDialog recipeDetailsDialog =
            new RecipeDetailsDialog(recipeDetailsViewModel);
    private final ViewRecipeDetailsController recipeDetailsController =
            new ViewRecipeDetailsController(new ViewRecipeDetailsInteractor(
                    recipeDataAccess, mealDbApiGateway::fetchById,
                    new ViewRecipeDetailsPresenter(recipeDetailsViewModel)));

    private ViewSavedRecipesController mealPlanRecipeLoader;
    private ViewMealPlanController mealPlanLoader;
    private String searchViewName;
    private String mealPlanViewName;
    private String groceryListViewName;
    private String savedRecipesViewName;

    /**
     * Adds the home screen shown when the app starts.
     *
     * @return this builder
     */
    public AppBuilder addHomeView() {
        JLabel welcome = new JLabel("<html><div style='text-align:center'>Welcome to SOLID Meals<br>"
                + "Search for recipes, save them, and plan your week.</div></html>",
                SwingConstants.CENTER);
        welcome.setFont(welcome.getFont().deriveFont(Font.PLAIN, 16f));
        JPanel home = new JPanel(new BorderLayout());
        home.add(welcome, BorderLayout.CENTER);
        cardPanel.add(home, HOME_VIEW_NAME);
        return this;
    }

    /**
     * Adds the search screen with the Search Recipes and Save Recipe use cases.
     * Clicking a search result selects it for saving.
     *
     * @return this builder
     */
    public AppBuilder addSearchView() {
        // Search Recipes use case
        SearchViewModel searchViewModel = new SearchViewModel();
        SearchPresenter searchPresenter = new SearchPresenter(searchViewModel);
        SearchRecipesInteractor searchInteractor =
                new SearchRecipesInteractor(mealDbApiGateway, searchPresenter);
        SearchController searchController = new SearchController(searchInteractor);

        SearchView searchView = new SearchView(searchViewModel);
        searchView.setSearchController(searchController);
        searchView.setOnBack(() -> showView(HOME_VIEW_NAME));

        // Save Recipe use case
        SaveRecipeViewModel saveRecipeViewModel = new SaveRecipeViewModel();
        SaveRecipePresenter saveRecipePresenter = new SaveRecipePresenter(saveRecipeViewModel);
        SaveRecipeInteractor saveRecipeInteractor =
                new SaveRecipeInteractor(recipeDataAccess, mealDbApiGateway, saveRecipePresenter);
        SaveRecipeController saveRecipeController = new SaveRecipeController(saveRecipeInteractor);
        SaveRecipePanel saveRecipePanel = new SaveRecipePanel(saveRecipeViewModel, saveRecipeController);

        // Clicking a result picks it for saving.
        searchView.setOnRecipeSelected(
                item -> saveRecipePanel.setSelectedRecipe(item.getApiId(), item.getName()));
        saveRecipePanel.setOnViewDetails(recipeDetailsController::execute);

        JPanel searchCard = new JPanel(new BorderLayout());
        searchCard.add(searchView, BorderLayout.CENTER);
        searchCard.add(saveRecipePanel, BorderLayout.SOUTH);

        searchViewName = searchView.getViewName();
        cardPanel.add(searchCard, searchViewName);
        return this;
    }

    /**
     * Adds the saved recipes screen with the View Saved Recipes use case, and
     * the edit screen its Edit button opens.
     * The view is added straight to the card panel, because it reloads itself
     * on componentShown, which only fires on the card itself.
     *
     * @return this builder
     */
    public AppBuilder addSavedRecipesView() {
        ViewSavedRecipesViewModel viewModel = new ViewSavedRecipesViewModel();
        ViewSavedRecipesPresenter presenter = new ViewSavedRecipesPresenter(viewModel);
        ViewSavedRecipesInteractor interactor =
                new ViewSavedRecipesInteractor(recipeDataAccess, presenter);
        ViewSavedRecipesController controller = new ViewSavedRecipesController(interactor);
        SavedRecipesView savedRecipesView = new SavedRecipesView(viewModel, controller);
        savedRecipesView.setOnViewRecipe(recipeDetailsController::execute);

        savedRecipesViewName = savedRecipesView.getViewName();
        cardPanel.add(savedRecipesView, savedRecipesViewName);
        addEditRecipeView(viewModel, savedRecipesView);
        return this;
    }

    /**
     * Adds the edit screen with the Edit Saved Recipe use case, and hooks Saved
     * Recipes' Edit button to the View Recipe Details use case, which fills the
     * form and switches to it. Back returns to Saved Recipes, which reloads
     * itself when shown.
     *
     * @param savedRecipesViewModel shows the error if a recipe cannot be loaded
     * @param savedRecipesView      the screen whose Edit button opens the form
     */
    private void addEditRecipeView(ViewSavedRecipesViewModel savedRecipesViewModel,
                                   SavedRecipesView savedRecipesView) {
        // Edit Saved Recipe use case: Save on the form
        EditSavedRecipeViewModel editViewModel = new EditSavedRecipeViewModel();
        EditSavedRecipeInteractor editInteractor = new EditSavedRecipeInteractor(
                recipeDataAccess, new EditSavedRecipePresenter(editViewModel), recipeEditHistory);
        EditRecipeView editRecipeView =
                new EditRecipeView(editViewModel, new EditSavedRecipeController(editInteractor));
        editRecipeView.setOnBack(() -> showView(savedRecipesViewName));

        // Undo Edit use case: Undo on the form puts back the recipe as it was before the last save
        UndoEditViewModel undoViewModel = new UndoEditViewModel();
        UndoEditInteractor undoInteractor = new UndoEditInteractor(recipeDataAccess,
                recipeEditHistory, new UndoEditPresenter(editViewModel, undoViewModel));
        editRecipeView.setUndoEdit(undoViewModel, new UndoEditController(undoInteractor));

        // View Recipe Details use case: Edit on Saved Recipes loads the form
        EditRecipeFormPresenter formPresenter = new EditRecipeFormPresenter(editViewModel,
                savedRecipesViewModel, viewManagerModel, editRecipeView.getViewName());
        ViewRecipeDetailsInteractor detailsInteractor = new ViewRecipeDetailsInteractor(
                recipeDataAccess, mealDbApiGateway::fetchById, formPresenter);
        ViewRecipeDetailsController detailsController =
                new ViewRecipeDetailsController(detailsInteractor);
        savedRecipesView.setOnEditRecipe(detailsController::execute);

        cardPanel.add(editRecipeView, editRecipeView.getViewName());
    }

    /**
     * Adds the weekly meal plan screen with the Add Meal to Plan use case.
     *
     * @return this builder
     */
    public AppBuilder addMealPlanView() {
        MealPlanViewModel mealPlanViewModel = new MealPlanViewModel();
        MealPlanView mealPlanView =
                MealPlanUseCaseFactory.create(mealPlanViewModel, recipeDataAccess, mealPlanDataAccess);
        mealPlanRecipeLoader = MealPlanUseCaseFactory.createRecipeOptionsLoader(
                mealPlanViewModel, recipeDataAccess);
        mealPlanLoader = MealPlanUseCaseFactory.createPlanLoader(
                mealPlanViewModel, mealPlanDataAccess);
        mealPlanViewName = mealPlanView.getViewName();
        cardPanel.add(mealPlanView, mealPlanViewName);
        return this;
    }

    /**
     * Adds the grocery list screen with the Generate Grocery List and Check Off
     * Grocery Item use cases, and shows the list saved in the last session.
     *
     * @return this builder
     */
    public AppBuilder addGroceryListView() {
        GroceryListViewModel groceryListViewModel = new GroceryListViewModel();
        GenerateGroceryListPresenter groceryListPresenter =
                new GenerateGroceryListPresenter(groceryListViewModel);
        GenerateGroceryListInteractor groceryListInteractor =
                new GenerateGroceryListInteractor(groceryListDataAccess, groceryListPresenter);
        GenerateGroceryListController groceryListController =
                new GenerateGroceryListController(groceryListInteractor);
        // Check Off Grocery Item: ticks are saved with the list.
        CheckOffGroceryItemInteractor checkOffInteractor = new CheckOffGroceryItemInteractor(
                groceryListDataAccess, new CheckOffGroceryItemPresenter(groceryListViewModel));
        CheckOffGroceryItemController checkOffController =
                new CheckOffGroceryItemController(checkOffInteractor);
        GroceryListView groceryListView =
                new GroceryListView(groceryListViewModel, groceryListController, checkOffController);

        // Load Grocery List: show the list saved last time, so it survives a restart.
        LoadGroceryListInteractor loadGroceryListInteractor = new LoadGroceryListInteractor(
                groceryListDataAccess, new LoadGroceryListPresenter(groceryListViewModel));
        new LoadGroceryListController(loadGroceryListInteractor).execute();

        groceryListViewName = groceryListView.getViewName();
        cardPanel.add(groceryListView, groceryListViewName);
        return this;
    }

    /**
     * Creates the window: a navigation bar on top and the views below it.
     * Shows the home screen first.
     *
     * @return the application window, not yet visible
     */
    public JFrame build() {
        JFrame application = new JFrame("SOLID Meals");
        application.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        application.setLayout(new BorderLayout());
        application.add(buildNavigationBar(), BorderLayout.NORTH);
        application.add(cardPanel, BorderLayout.CENTER);
        application.setMinimumSize(new Dimension(900, 520));
        application.pack();
        application.setLocationRelativeTo(null);

        showView(HOME_VIEW_NAME);
        return application;
    }

    private JPanel buildNavigationBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, java.awt.Color.LIGHT_GRAY));

        JButton homeButton = new JButton("Home");
        homeButton.addActionListener(event -> showView(HOME_VIEW_NAME));
        bar.add(homeButton);

        if (searchViewName != null) {
            JButton searchButton = new JButton("Search Recipes");
            searchButton.addActionListener(event -> showView(searchViewName));
            bar.add(searchButton);
        }
        if (savedRecipesViewName != null) {
            JButton savedButton = new JButton("Saved Recipes");
            savedButton.addActionListener(event -> showView(savedRecipesViewName));
            bar.add(savedButton);
        }
        if (mealPlanViewName != null) {
            JButton planButton = new JButton("Meal Plan");
            planButton.addActionListener(event -> showMealPlan());
            bar.add(planButton);
        }
        if (groceryListViewName != null) {
            JButton groceryButton = new JButton("Grocery List");
            groceryButton.addActionListener(event -> showView(groceryListViewName));
            bar.add(groceryButton);
        }
        return bar;
    }

    /** Refreshes the recipe drop-down and the stored plan, then shows the plan screen. */
    private void showMealPlan() {
        mealPlanRecipeLoader.execute();
        mealPlanLoader.execute();
        showView(mealPlanViewName);
    }

    private void showView(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }
}