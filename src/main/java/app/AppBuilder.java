package app;

import data_access.ClosetData;
import data_access.UserImages;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import interface_adapter.add_clothing.AddClothingController;
import interface_adapter.add_clothing.AddClothingPresenter;
import interface_adapter.add_clothing.AddClothingViewModel;
import interface_adapter.view_closet.ViewClosetController;
import interface_adapter.view_closet.ViewClosetPresenter;
import interface_adapter.view_closet.ViewClosetViewModel;
import interface_adapter.welcome.WelcomeController;
import interface_adapter.welcome.WelcomeViewModel;
import interface_adapter.generate_outfit.GenerateOutfitController;
import use_case.add_clothing.AddClothingInputBoundary;
import use_case.add_clothing.AddClothingInteractor;
import use_case.add_clothing.AddClothingOutputBoundary;
import use_case.view_closet.ViewClosetFilter;
import use_case.view_closet.ViewClosetInteractor;
import view.AddClothingView;
import view.ClosetView;
import view.ViewManager;
import view.WelcomeView;
import view.GenerateOutfitView;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.awt.event.HierarchyEvent;

/**
 * Builds the whole app: creates each screen and connects its
 * Controller -> Interactor -> Presenter -> ViewModel -> View.
 */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, Dimension> windowSizes = new HashMap<>();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
//    setting the layout?
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel, windowSizes);
    }

//     welcome screen
    private WelcomeViewModel welcomeViewModel;
    private WelcomeView welcomeView;
    public AppBuilder addWelcomeView() {
        welcomeViewModel = new WelcomeViewModel();
        welcomeView = new WelcomeView(welcomeViewModel);
        welcomeView.setWelcomeController(new WelcomeController(viewManagerModel));
        cardPanel.add(welcomeView, welcomeView.getViewName());
        return this;
    }
    // ginni: add clothing
    private AddClothingViewModel addClothingViewModel;
    private AddClothingView addClothingView;
    public AppBuilder addAddClothingView() {
        addClothingViewModel = new AddClothingViewModel();
        addClothingView = new AddClothingView(addClothingViewModel);
        cardPanel.add(addClothingView, addClothingView.getViewName());
        return this;
    }
    /** Connects Add Clothing's controller, interactor and presenter (call after addAddClothingView)*/
    private final ClosetData closetData = new ClosetData();
    public AppBuilder addAddClothingUseCase() {
        final AddClothingOutputBoundary presenter =
                new AddClothingPresenter(addClothingViewModel, viewManagerModel);
        final AddClothingInputBoundary interactor =
                new AddClothingInteractor(closetData, new UserImages(), presenter);
        addClothingView.setAddClothingController(new AddClothingController(interactor));
        return this;
    }
    public AppBuilder addGenerateOutfitView() {
        GenerateOutfitController controller =
                new GenerateOutfitController(viewManagerModel);

        GenerateOutfitView generateOutfitView = new GenerateOutfitView();
        generateOutfitView.setController(controller);
        addClothingView.setOutfitController(controller);

        //this section is just for mini testing, should be deleted later
        controller.addTopColor("blue");
        controller.addTopColor("pink");
        controller.addTopColor("yellow");
        controller.addBottomColor("denim");
        controller.addBottomColor("white");
        controller.addBottomColor("black");
        controller.addStyle("coquette");
        controller.addStyle("grunge");

        cardPanel.add(generateOutfitView.GeneratePage(), ViewNames.QUESTIONNAIRE);
        windowSizes.put(ViewNames.QUESTIONNAIRE, new Dimension(465, 700));
        return this;
    }

    public AppBuilder addSetStyleView() {return this;}
    public AppBuilder addSaveOutfitView() {return this;}
    public AppBuilder addViewClosetView() {
        final ViewClosetViewModel viewModel = new ViewClosetViewModel();
        final ClosetView view = new ClosetView(viewModel);
        final ViewClosetPresenter presenter = new ViewClosetPresenter(viewModel);
        final ViewClosetInteractor interactor = new ViewClosetInteractor(
                () -> closetData.getAllItems(closetData.getCurrentUsername()),
                presenter);
        final ViewClosetController controller = new ViewClosetController(interactor);

        view.setViewClosetController(controller);
        view.setNavigationController(new WelcomeController(viewManagerModel));

        view.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                    && view.isShowing()) {
                controller.execute(ViewClosetFilter.ALL);
            }
        });

        cardPanel.add(view, viewModel.getViewName());
        return this;
    }


    // for evryone so dont change it!
    public JFrame build() {
        final JFrame frame = new JFrame("Sweater Weather");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(cardPanel);
        frame.pack();

        viewManagerModel.setState(ViewNames.QUESTIONNAIRE);
        viewManagerModel.firePropertyChanged();
        return frame;
    }
}

