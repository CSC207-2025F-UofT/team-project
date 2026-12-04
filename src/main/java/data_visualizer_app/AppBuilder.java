package data_visualizer_app;

import data_visualizer_app.data_access.FileSaveDataAccessObject;
import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.interface_adapter.export.SaveDataController;
import data_visualizer_app.interface_adapter.export.SaveDataPresenter;
import data_visualizer_app.interface_adapter.export.SaveDataViewModel;
import data_visualizer_app.use_case.export.SaveDataAccessInterface;
import data_visualizer_app.use_case.export.SaveDataInputBoundary;
import data_visualizer_app.use_case.export.SaveDataInteractor;
import data_visualizer_app.use_case.export.SaveDataOutputBoundary;
import data_visualizer_app.view.ExportView;

import data_visualizer_app.interface_adapter.*;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVController;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVOutputBoundary;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVPresenter;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVViewModel;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInputBoundary;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInteractor;
import data_visualizer_app.data_access.InMemoryWorkingSetDataAccessObject;
import data_visualizer_app.interface_adapter.data_to_visualisation.DataToVisualisationController;
import data_visualizer_app.interface_adapter.data_to_visualisation.DataToVisualizationPresenter;
import data_visualizer_app.interface_adapter.data_to_visualisation.DataToVisualizationViewModel;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualisationDataInterface;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualisationInputBoundary;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualisationInteractor;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualisationOutputBoundary;
import data_visualizer_app.view.DataToVisualizationView;
import data_visualizer_app.view.LoadFromCSVView;
import data_visualizer_app.view.ViewManager;

import javax.swing.*;
import java.awt.*;

public class AppBuilder
{
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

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
        final LoadFromCSVInputBoundary loadFromCSVInteractor = new LoadFromCSVInteractor(
                this.workingSetDataAccessObject::saveWorkingSet, loadFromCSVPresenter);

        LoadFromCSVController loadFromCSVController = new LoadFromCSVController(loadFromCSVInteractor);
        this.loadFromCSVView.setLoadFromCSVController(loadFromCSVController);
        return this;
    }

    // Shared store for the current data, so import, filter and graph all see the same table.
    private final InMemoryWorkingSetDataAccessObject workingSetDataAccessObject =
            new InMemoryWorkingSetDataAccessObject();

    private DataToVisualizationView dataToVisualizationView;
    private DataToVisualizationViewModel dataToVisualizationViewModel;

    public AppBuilder addDataToVisualizationView()
    {
        this.dataToVisualizationViewModel = new DataToVisualizationViewModel();
        this.dataToVisualizationView = new DataToVisualizationView(this.dataToVisualizationViewModel);

        this.cardPanel.add(dataToVisualizationView, DataToVisualizationViewModel.VIEW_NAME);

        return this;
    }

    public AppBuilder addDataToVisualizationUseCase()
    {
        final DataToVisualisationOutputBoundary dataToVisualizationPresenter =
                new DataToVisualizationPresenter(this.dataToVisualizationViewModel);
        final DataToVisualisationDataInterface dataToVisualizationDataAccessObject =
                this.workingSetDataAccessObject::getWorkingSet;
        final DataToVisualisationInputBoundary dataToVisualizationInteractor =
                new DataToVisualisationInteractor(dataToVisualizationDataAccessObject, dataToVisualizationPresenter);

        this.dataToVisualizationView.setController(new DataToVisualisationController(dataToVisualizationInteractor));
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

    public AppBuilder addExportUseCase() {

        SaveDataViewModel saveDataViewModel = new SaveDataViewModel();
        SaveDataOutputBoundary saveDataPresenter = new SaveDataPresenter(saveDataViewModel);

        //DAO
        SaveDataAccessInterface saveDataDAO = new FileSaveDataAccessObject();

        //Interactor
        SaveDataInputBoundary saveDataInteractor = new SaveDataInteractor(saveDataDAO, saveDataPresenter);

        //Controller
        SaveDataController saveDataController = new SaveDataController(saveDataInteractor);

        ExportView exportView = new ExportView(saveDataViewModel);
        exportView.setController(saveDataController);

        // Warning: cardPanel is the name assumed in AppBuilder, chnage it if it is not
        cardPanel.add(exportView, "export");

        return this;
    }

    }
