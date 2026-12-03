package app;

import adapters.browse.BrowseController;
import adapters.browse.BrowsePresenter;
import adapters.browse.BrowseViewModel;
import data.CosmosDataBase;
import uses.browse.BrowseInteractor;
import view.BrowseView;
import view.HomeView;

import javax.swing.JFrame;

public class AppBuilder {
    public JFrame build() {
        CosmosDataBase dataBase = new CosmosDataBase(
                requiredEnvironmentVariable("COSMOS_ENDPOINT"),
                requiredEnvironmentVariable("COSMOS_KEY"),
                requiredEnvironmentVariable("COSMOS_DATABASE"),
                requiredEnvironmentVariable("COSMOS_CONTAINER"));

        BrowseViewModel viewModel = new BrowseViewModel();
        BrowsePresenter presenter = new BrowsePresenter(viewModel);
        BrowseInteractor interactor = new BrowseInteractor(dataBase, presenter);
        BrowseController controller = new BrowseController(interactor);
        BrowseView browseView = new BrowseView(viewModel);
        browseView.setController(controller);

        JFrame frame = new JFrame("Fashion Discovery");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 750);
        frame.setContentPane(new HomeView(browseView));
        frame.setLocationRelativeTo(null);
        browseView.loadInitialBlock();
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
