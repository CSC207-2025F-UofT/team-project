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
import adapters.saveUser.SaveUserController;
import adapters.saveUser.SaveUserPresenter;
import adapters.signup.SignupController;
import adapters.signup.SignupPresenter;
import adapters.signup.SignupViewModel;
import adapters.taskbar.TaskbarViewModel;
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
import uses.getOutfits.GetOutfitsInteractor;
import uses.login.LoginInteractor;
import uses.logout.LogoutInteractor;
import uses.removeOutfit.RemoveOutfitInteractor;
import uses.saveUser.SaveUserInteractor;
import uses.session.UserSession;
import uses.signup.SignupInteractor;
import view.BrowseView;
import view.HomeView;
import view.LoginView;
import view.OutfitView;
import view.SignupView;
import view.ViewManager;
import view.Wordmark;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.Collection;
import java.util.List;

public class AppBuilder {
    /** The most products a semantic or color search returns. */
    private static final int MAX_SIMILARITY_RESULTS = 200;
    /** How many recent embeddings each cache keeps. */
    private static final int EMBEDDING_CACHE_SIZE = 100;

    public JFrame build() {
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
                signupViewModel, viewManagerModel, viewModel.getViewName());
        SignupInteractor signupInteractor = new SignupInteractor(
                userDataBase, signupPresenter, userFactory, session);
        SignupView signupView = new SignupView(
                new SignupController(signupInteractor), signupViewModel,
                loginViewModel.getViewName(), viewManagerModel);
        LoginPresenter loginPresenter = new LoginPresenter(
                loginViewModel, viewManagerModel, viewModel.getViewName());
        LoginInteractor loginInteractor = new LoginInteractor(userDataBase, loginPresenter, session);
        LoginView loginView = new LoginView(new LoginController(loginInteractor),
                loginViewModel, signupViewModel.getViewName(), viewManagerModel);

        ViewManager viewManager = new ViewManager(viewManagerModel);
        // The first view added is the one shown at startup.
        viewManager.addView(signupViewModel.getViewName(), signupView);
        viewManager.addView(loginViewModel.getViewName(), loginView);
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

        JFrame frame = new JFrame(Wordmark.APP_NAME);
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

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Required environment variable is not set: " + name);
        }
        return value;
    }
}
