package app;
import javax.swing.*;

//Access interfaces
import use_case.recipe.*;
import use_case.favorite_recipe.*;

//Data Access Implementations
import data_access.*;

//Use Cases
import use_case.search_recipe.*;
import use_case.view_recipe.*;
import use_case.filter_recipe.*;

//Interface Adapters
import interface_adapter.search_recipe.*;
import interface_adapter.view_recipe.*;
import interface_adapter.filter_recipe.*;
import interface_adapter.favorite_recipe.*;

//GUI
import view.*;

public class AppBuilder {
    //Data Access Objects
    private final RecipeDataAccessInterface recipeDAO;
    private final FavoriteRecipeDataAccessInterface favoriteDAO;

    //Main window
    private final MainFrame mainFrame;

    //View models
    private final SearchRecipeViewModel searchViewModel;
    private final ViewRecipeViewModel viewRecipeViewModel;
    private final FilterRecipeViewModel filterViewModel;
    private final FavoriteRecipeViewModel favoriteViewModel;

    //Views
    private SearchView searchView;
    private RecipeDetailView recipeDetailView; //"Viewview"
    private FilterView filterView;
    private FavoritesView favoritesView;

    //Controllers
    private ViewRecipeController viewRecipeController;
    private FavoriteRecipeController favoriteRecipeController;
    private String previousBrowsePage = "Search";

    //Constructor
    public AppBuilder() {
        this.recipeDAO = new MealDbRecipeDataAccessObject();
        this.favoriteDAO = new FileFavoriteDataAccessObject();

        this.mainFrame = new MainFrame();
        this.searchViewModel = new SearchRecipeViewModel();
        this.viewRecipeViewModel = new ViewRecipeViewModel();
        this.filterViewModel = new FilterRecipeViewModel();
        this.favoriteViewModel = new FavoriteRecipeViewModel();
    }

    //Use Case 1: search
    public AppBuilder addSearchRecipeUseCase() {
        SearchRecipePresenter presenter = new SearchRecipePresenter(searchViewModel);
        SearchRecipeInputBoundary interacter = new SearchRecipeInteractor(recipeDAO, presenter);
        SearchRecipeController controller = new SearchRecipeController(interacter);
        searchView = new SearchView(controller, searchViewModel);
        mainFrame.addView("Search", searchView);
        return this;
    }

    //Use Case 2: View
    public AppBuilder addViewRecipeUseCase() {
        ViewRecipePresenter presenter = new ViewRecipePresenter(viewRecipeViewModel);
        ViewRecipeInputBoundary interacter = new ViewRecipeInteractor(recipeDAO, presenter);
        viewRecipeController = new ViewRecipeController(interacter);
        recipeDetailView = new RecipeDetailView(viewRecipeController, viewRecipeViewModel);
        mainFrame.addView("Details", recipeDetailView);
        return this;
    }

    //Use Case 3: Filter
    public AppBuilder addFilterRecipeUseCase() {
        FilterRecipePresenter presenter = new FilterRecipePresenter(filterViewModel);
        FilterRecipeInputBoundary interactor = new FilterRecipeInteractor(recipeDAO, presenter);
        FilterRecipeController controller = new FilterRecipeController(interactor);
        filterView = new FilterView(controller, filterViewModel);
        mainFrame.addView("Filter", filterView);
        return this;
    }

    //Use Case 4: Favorite
    public AppBuilder addFavoriteRecipeUseCase() {

        FavoriteRecipePresenter presenter =
                new FavoriteRecipePresenter(favoriteViewModel);

        FavoriteRecipeInputBoundary interacter =
                new FavoriteRecipeInteractor(
                        favoriteDAO, presenter);

        favoriteRecipeController =
                new FavoriteRecipeController(interacter);

        favoritesView = new FavoritesView(
                favoriteRecipeController, favoriteViewModel);

        mainFrame.addView("Favorites", favoritesView);

        return this;
    }

    //JFrame
    public JFrame build() {
        if (searchView == null || recipeDetailView == null || filterView == null || favoritesView == null) {
            throw new IllegalStateException("All four use cases must be added before build()");
        }
        searchView.setOnRecipeSelected(id -> openRecipeDetails(id, "Search"));
        filterView.setOnRecipeSelected(id -> openRecipeDetails(id, "Filter"));
        favoritesView.setOnRecipeSelected(
                id -> openRecipeDetails(id, "Favorites"));

        recipeDetailView.setFavoriteRecipeController(
                favoriteRecipeController, favoriteViewModel);
        recipeDetailView.setOnBackRequested(() -> mainFrame.showView(previousBrowsePage));

        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Navigate");
        JMenuItem searchItem = new JMenuItem("Search");
        JMenuItem filterItem = new JMenuItem("Filter");
        JMenuItem favoriteItem = new JMenuItem("Favorites");
        searchItem.addActionListener(event -> showBrowsePage("Search"));
        filterItem.addActionListener(event -> showBrowsePage("Filter"));
        favoriteItem.addActionListener(event -> showBrowsePage("Favorites"));
        menu.add(searchItem);
        menu.add(filterItem);
        menu.add(favoriteItem);
        menuBar.add(menu);
        mainFrame.setJMenuBar(menuBar);
        mainFrame.showView("Search");
        return mainFrame;
        }
    private void showBrowsePage(String name) {

        previousBrowsePage = name;

        if ("Favorites".equals(name)) {
            favoriteRecipeController.refresh();
        }

        mainFrame.showView(name);
    }
        private void openRecipeDetails(String recipeID, String sourcePage){
        previousBrowsePage = sourcePage;
        viewRecipeController.execute(recipeID);
        mainFrame.showView("Details");
        }
    }
//TODO: All red-labeled methods are to be implemented, do constantly view the app builder for any methods to be built
