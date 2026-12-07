package app;

import adapters.ViewManagerModel;
import adapters.browse.BrowseController;
import adapters.browse.BrowsePresenter;
import adapters.browse.BrowseViewModel;
import adapters.login.LoginController;
import adapters.login.LoginPresenter;
import adapters.login.LoginViewModel;
import adapters.logout.LogoutController;
import adapters.logout.LogoutPresenter;
import adapters.outfit.OutfitViewModel;
import adapters.outfit.addOutfit.AddOutfitController;
import adapters.outfit.addOutfit.AddOutfitPresenter;
import adapters.outfit.getOutfitProducts.GetOutfitProductsController;
import adapters.outfit.getOutfitProducts.GetOutfitProductsPresenter;
import adapters.outfit.getOutfits.GetOutfitsController;
import adapters.outfit.getOutfits.GetOutfitsPresenter;
import adapters.outfit.removeOutfit.RemoveOutfitController;
import adapters.outfit.removeOutfit.RemoveOutfitPresenter;
import adapters.outfitSelection.OutfitSelectionViewModel;
import adapters.outfitSelection.addOutfit.AddOutfitSelectionPresenter;
import adapters.outfitSelection.getOutfitSelection.GetOutfitSelectionController;
import adapters.outfitSelection.getOutfitSelection.GetOutfitSelectionPresenter;
import adapters.outfitSelection.saveOutfitSelection.SaveOutfitSelectionController;
import adapters.outfitSelection.saveOutfitSelection.SaveOutfitSelectionPresenter;
import adapters.saveUser.SaveUserController;
import adapters.saveUser.SaveUserPresenter;
import adapters.signup.SignupController;
import adapters.signup.SignupPresenter;
import adapters.signup.SignupViewModel;
import adapters.taskbar.TaskbarViewModel;
import adapters.viewProduct.ViewProductController;
import adapters.viewProduct.ViewProductPresenter;
import adapters.viewProduct.ViewProductViewModel;
import data.embedding.CachingEmbedder;
import data.embedding.Embedder;
import data.embedding.OklabEmbeder;
import data.embedding.TextEmbeder;
import data.product.CosmosDataBase;
import data.product.filter.ColorMatchFilter;
import data.product.filter.GenderFilter;
import data.product.filter.PriceRangeFilter;
import data.product.ranking.VectorSimilarityRanking;
import data.user.CosmosUserDataBase;
import entity.UserFactory;
import uses.addOutfit.AddOutfitInteractor;
import uses.browse.BrowseInteractor;
import uses.getOutfitProducts.GetOutfitProductsInteractor;
import uses.getOutfitSelection.GetOutfitSelectionInteractor;
import uses.getOutfits.GetOutfitsInteractor;
import uses.login.LoginInteractor;
import uses.logout.LogoutInteractor;
import uses.removeOutfit.RemoveOutfitInteractor;
import uses.saveOutfitSelection.SaveOutfitSelectionInteractor;
import uses.saveUser.SaveUserInteractor;
import uses.session.UserSession;
import uses.signup.SignupInteractor;
import uses.viewProduct.ViewProductInteractor;
import view.BrowseView;
import view.HomeView;
import view.LoginView;
import view.OutfitSelectionDialog;
import view.OutfitView;
import view.ProductDetailView;
import view.SignupView;
import view.ViewManager;
import view.Wordmark;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * The composition root: the only place concrete classes are created and wired together.
 */
public class AppBuilder {
    /**
     * The most products a semantic or color search returns. Cosmos sorts vector results on
     * the client, so all of them arrive before the first page is shown; a smaller number
     * makes searches appear sooner.
     */
    private static final int MAX_SIMILARITY_RESULTS = 100;
    /** How many recent embeddings each cache keeps. */
    private static final int EMBEDDING_CACHE_SIZE = 100;
    /** Every environment variable the app reads; all must be set before anything is built. */
    static final List<String> REQUIRED_ENVIRONMENT_VARIABLES = List.of(
            "COSMOS_ENDPOINT", "COSMOS_KEY", "COSMOS_DATABASE", "COSMOS_CONTAINER",
            "COSMOS_USER_CONTAINER", "AZURE_FOUNDRY_ENDPOINT", "AZURE_FOUNDRY_API_KEY",
            "AZURE_FOUNDRY_EMBEDDING_DEPLOYMENT");

    /**
     * Creates every part of the app and wires them together.
     *
     * @return the main window, not yet visible
     * @throws MissingConfigurationException if any required environment variable is not set
     */
    public JFrame build() {
        List<String> missing = missingVariables(System.getenv());
        if (!missing.isEmpty()) {
            throw new MissingConfigurationException(missing);
        }

        // Each embedder is wrapped in a cache. The color cache is shared by the color ranking
        // and the color filter, so one search embeds its colors only once.
        Embedder<String, float[]> textEmbedder = new CachingEmbedder<>(
                new TextEmbeder(
                        requiredEnvironmentVariable("AZURE_FOUNDRY_ENDPOINT"),
                        requiredEnvironmentVariable("AZURE_FOUNDRY_API_KEY"),
                        requiredEnvironmentVariable("AZURE_FOUNDRY_EMBEDDING_DEPLOYMENT")),
                EMBEDDING_CACHE_SIZE, float[]::clone);
        Embedder<Collection<String>, double[]> colorEmbedder = new CachingEmbedder<>(
                new OklabEmbeder(), EMBEDDING_CACHE_SIZE, double[]::clone);

        CosmosDataBase dataBase = new CosmosDataBase(
                requiredEnvironmentVariable("COSMOS_ENDPOINT"),
                requiredEnvironmentVariable("COSMOS_KEY"),
                requiredEnvironmentVariable("COSMOS_DATABASE"),
                requiredEnvironmentVariable("COSMOS_CONTAINER"),
                // To add a filter, write a new ProductFilter and list it here.
                List.of(new ColorMatchFilter(colorEmbedder, ColorMatchFilter.DEFAULT_MIN_SIMILARITY),
                        new GenderFilter(), new PriceRangeFilter()),
                // The first ranking that applies orders the results: text search wins over colors.
                List.of(VectorSimilarityRanking.bySearchText(textEmbedder, MAX_SIMILARITY_RESULTS),
                        VectorSimilarityRanking.byColors(colorEmbedder, MAX_SIMILARITY_RESULTS)));

        BrowseViewModel viewModel = new BrowseViewModel();
        BrowsePresenter presenter = new BrowsePresenter(viewModel);
        BrowseInteractor interactor = new BrowseInteractor(dataBase, presenter);
        BrowseController controller = new BrowseController(interactor);
        BrowseView browseView = new BrowseView(viewModel);
        browseView.setController(controller);

        UserFactory userFactory = new UserFactory();
        CosmosUserDataBase userDataBase = new CosmosUserDataBase(
                requiredEnvironmentVariable("COSMOS_ENDPOINT"),
                requiredEnvironmentVariable("COSMOS_KEY"),
                requiredEnvironmentVariable("COSMOS_DATABASE"),
                requiredEnvironmentVariable("COSMOS_USER_CONTAINER"),
                userFactory, dataBase);

        // Login and signup put the user here; the outfit use cases read it.
        UserSession session = new UserSession();
        OutfitView outfitView = buildOutfitView(session);

        // Created here so the outfit picker can use it as its owner.
        JFrame frame = new JFrame(Wordmark.APP_NAME);
        // The outfit picker and the product page share these: the page's bookmark is filled
        // when loading the product's outfits says it is saved.
        OutfitSelectionViewModel selectionViewModel = new OutfitSelectionViewModel();
        GetOutfitSelectionController getOutfitSelectionController =
                new GetOutfitSelectionController(new GetOutfitSelectionInteractor(
                        session, new GetOutfitSelectionPresenter(selectionViewModel)));
        OutfitSelectionDialog outfitSelectionDialog = buildOutfitSelectionDialog(
                frame, session, dataBase, selectionViewModel, getOutfitSelectionController);
        ProductDetailView productDetailView = buildProductDetailView(
                dataBase, outfitSelectionDialog, selectionViewModel, getOutfitSelectionController);
        // Clicking a product, on the browse page or in an outfit, opens its page over that page.
        browseView.setOnProductSelected(
                productId -> productDetailView.open(productId, browseView, null));
        // Back on the outfit, its products are reloaded in case the product was moved.
        outfitView.setOnProductSelected(productId -> productDetailView.open(
                productId, outfitView, outfitView::refreshProducts));

        ViewManagerModel viewManagerModel = new ViewManagerModel();
        SignupViewModel signupViewModel = new SignupViewModel();
        LoginViewModel loginViewModel = new LoginViewModel();

        // Taskbar: Save writes the user to the database; Log out saves, then goes to login.
        TaskbarViewModel taskbarViewModel = new TaskbarViewModel();
        SaveUserController saveUserController = new SaveUserController(new SaveUserInteractor(
                session, userDataBase, new SaveUserPresenter(taskbarViewModel)));
        LogoutController logoutController = new LogoutController(new LogoutInteractor(
                session, userDataBase, new LogoutPresenter(
                        taskbarViewModel, viewManagerModel, loginViewModel.getViewName())));
        HomeView homeView = new HomeView(browseView, outfitView, taskbarViewModel,
                saveUserController, logoutController);

        SignupPresenter signupPresenter = new SignupPresenter(
                signupViewModel, viewManagerModel, taskbarViewModel, viewModel.getViewName());
        SignupInteractor signupInteractor = new SignupInteractor(
                userDataBase, signupPresenter, userFactory, session);
        SignupView signupView = new SignupView(
                new SignupController(signupInteractor), signupViewModel,
                loginViewModel.getViewName(), viewManagerModel);
        LoginPresenter loginPresenter = new LoginPresenter(
                loginViewModel, viewManagerModel, taskbarViewModel, viewModel.getViewName());
        LoginInteractor loginInteractor = new LoginInteractor(userDataBase, loginPresenter, session);
        LoginView loginView = new LoginView(new LoginController(loginInteractor),
                loginViewModel, signupViewModel.getViewName(), viewManagerModel);

        ViewManager viewManager = new ViewManager(viewManagerModel);
        // The first view added is the one shown at startup. Login comes first because
        // returning users log in far more often than new users sign up.
        viewManager.addView(loginViewModel.getViewName(), loginView);
        viewManager.addView(signupViewModel.getViewName(), signupView);
        viewManager.addView(viewModel.getViewName(), homeView);
        viewManagerModel.addPropertyChangeListener(event -> {
            if (viewModel.getViewName().equals(event.getNewValue())) {
                // After login or signup the user lands on the browse page.
                SwingUtilities.invokeLater(() -> {
                    homeView.showBrowse();
                    browseView.loadInitialBlock();
                });
            }
        });

        frame.setIconImages(Wordmark.iconImages());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1180, 800);
        frame.setMinimumSize(new java.awt.Dimension(900, 600));
        frame.setContentPane(viewManager);
        frame.setLocationRelativeTo(null);
        return frame;
    }

    /** Builds the My Outfits page: add, remove and list outfits, and view an outfit's products. */
    private static OutfitView buildOutfitView(UserSession session) {
        OutfitViewModel outfitViewModel = new OutfitViewModel();
        return new OutfitView(outfitViewModel,
                new AddOutfitController(new AddOutfitInteractor(
                        session, new AddOutfitPresenter(outfitViewModel))),
                new RemoveOutfitController(new RemoveOutfitInteractor(
                        session, new RemoveOutfitPresenter(outfitViewModel))),
                new GetOutfitsController(new GetOutfitsInteractor(
                        session, new GetOutfitsPresenter(outfitViewModel))),
                new GetOutfitProductsController(new GetOutfitProductsInteractor(
                        session, new GetOutfitProductsPresenter(outfitViewModel))));
    }

    /**
     * Builds the outfit picker: tick the outfits a product belongs in, or create a new one.
     * Its create button reuses the add-outfit use case with a presenter of its own.
     */
    private static OutfitSelectionDialog buildOutfitSelectionDialog(
            JFrame owner, UserSession session, CosmosDataBase dataBase,
            OutfitSelectionViewModel selectionViewModel,
            GetOutfitSelectionController getOutfitSelectionController) {
        return new OutfitSelectionDialog(owner, selectionViewModel, getOutfitSelectionController,
                new SaveOutfitSelectionController(new SaveOutfitSelectionInteractor(
                        session, dataBase, new SaveOutfitSelectionPresenter(selectionViewModel))),
                new AddOutfitController(new AddOutfitInteractor(
                        session, new AddOutfitSelectionPresenter(selectionViewModel))));
    }

    /**
     * Builds a product's page. Its bookmark button opens the outfit picker, and it shares the
     * picker's view model to know whether the product is saved.
     */
    private static ProductDetailView buildProductDetailView(
            CosmosDataBase dataBase, OutfitSelectionDialog outfitSelectionDialog,
            OutfitSelectionViewModel selectionViewModel,
            GetOutfitSelectionController getOutfitSelectionController) {
        ViewProductViewModel viewProductViewModel = new ViewProductViewModel();
        return new ProductDetailView(viewProductViewModel,
                new ViewProductController(new ViewProductInteractor(
                        dataBase, new ViewProductPresenter(viewProductViewModel))),
                selectionViewModel, getOutfitSelectionController, outfitSelectionDialog::open);
    }

    /** Returns the required variables that are unset or blank in the given environment. */
    static List<String> missingVariables(Map<String, String> environment) {
        List<String> missing = new ArrayList<>();
        for (String name : REQUIRED_ENVIRONMENT_VARIABLES) {
            if (isBlank(environment.get(name))) {
                missing.add(name);
            }
        }
        return missing;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (isBlank(value)) {
            throw new MissingConfigurationException(List.of(name));
        }
        return value;
    }
}
