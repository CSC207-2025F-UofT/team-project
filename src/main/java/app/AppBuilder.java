package app;

import adapters.ViewManagerModel;
import adapters.browse.BrowseController;
import adapters.browse.BrowsePresenter;
import adapters.browse.BrowseViewModel;
import adapters.signup.SignupController;
import adapters.signup.SignupPresenter;
import adapters.signup.SignupViewModel;
import data.product.CosmosDataBase;
import data.product.filter.CategoryFilter;
import data.product.filter.GenderFilter;
import data.product.filter.PriceRangeFilter;
import data.user.CosmosUserDataBase;
import entity.UserFactory;
import uses.browse.BrowseInteractor;
import uses.signup.SignupInteractor;
import view.BrowseView;
import view.HomeView;
import view.SignupView;
import view.ViewManager;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.List;

public class AppBuilder {
    public JFrame build() {
        CosmosDataBase dataBase = new CosmosDataBase(
                requiredEnvironmentVariable("COSMOS_ENDPOINT"),
                requiredEnvironmentVariable("COSMOS_KEY"),
                requiredEnvironmentVariable("COSMOS_DATABASE"),
                requiredEnvironmentVariable("COSMOS_CONTAINER"),
                // To add a filter, write a new ProductFilter and list it here.
                List.of(new CategoryFilter(), new GenderFilter(), new PriceRangeFilter()));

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
                userFactory);

        ViewManagerModel viewManagerModel = new ViewManagerModel();
        SignupViewModel signupViewModel = new SignupViewModel();
        SignupPresenter signupPresenter = new SignupPresenter(
                signupViewModel, viewManagerModel, viewModel.getViewName());
        SignupInteractor signupInteractor = new SignupInteractor(
                userDataBase, signupPresenter, userFactory);
        SignupView signupView = new SignupView(
                new SignupController(signupInteractor), signupViewModel);

        ViewManager viewManager = new ViewManager(viewManagerModel);
        // The first view added is the one shown at startup.
        viewManager.addView(signupViewModel.getViewName(), signupView);
        viewManager.addView(viewModel.getViewName(), new HomeView(browseView));
        viewManagerModel.addPropertyChangeListener(event -> {
            if (viewModel.getViewName().equals(event.getNewValue())) {
                SwingUtilities.invokeLater(browseView::loadInitialBlock);
            }
        });

        JFrame frame = new JFrame("Fashion Discovery");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 750);
        frame.setContentPane(viewManager);
        frame.setLocationRelativeTo(null);
        return frame;
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Required environment variable is not set: " + name);
        }
        return value;
    }
}
