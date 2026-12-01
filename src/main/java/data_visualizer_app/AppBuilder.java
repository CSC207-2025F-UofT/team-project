package data_visualizer_app;

import data_visualizer_app.interface_adapter.*;
import data_visualizer_app.interface_adapter.LoadFromCSVController;
import data_visualizer_app.interface_adapter.LoadFromCSVOutputBoundary;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVPresenter;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVViewModel;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInputBoundary;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInteractor;
import data_visualizer_app.view.LoadFromCSVView;
import data_visualizer_app.view.ViewManager;

import javax.swing.*;
import java.awt.*;

public class AppBuilder
{
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // Use case data_visualizer_app.view: private UseCaseView useCaseView;
    // Use case data_visualizer_app.view model: private UseCaseViewModel useCaseViewModel;

    // Use case add: public data_visualizer_app.AppBuilder addUseCase() {}

    private LoadFromCSVView loadFromCSVView;
    private LoadFromCSVViewModel loadFromCSVViewModel;

    public AppBuilder addLoadFromCSVView()
    {
        this.loadFromCSVViewModel = new LoadFromCSVViewModel();
        this.loadFromCSVView = new LoadFromCSVView(this.loadFromCSVViewModel);

        this.cardPanel.add(loadFromCSVView, "Load_From_CSV");

        return this;
    }

    public AppBuilder addLoadFromCSVUseCase()
    {
        final LoadFromCSVOutputBoundary loadFromCSVPresenter = new LoadFromCSVPresenter(this.loadFromCSVViewModel,
                this.viewManagerModel);
        final LoadFromCSVInputBoundary loadFromCSVInteractor = new LoadFromCSVInteractor(loadFromCSVPresenter);

        LoadFromCSVController loadFromCSVController = new LoadFromCSVController(loadFromCSVInteractor);
        this.loadFromCSVView.setLoadFromCSVController(loadFromCSVController);
        return this;
    }

    public JFrame build()
    {
        final JFrame frame = new JFrame("DataViz");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(this.cardPanel);

        this.viewManagerModel.setState("Load_From_CSV");
        viewManagerModel.notifyViewChanged();

        return frame;
    }
}
