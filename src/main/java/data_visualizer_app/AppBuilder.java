package data_visualizer_app;

import data_visualizer_app.data_access.FileSaveDataAccessObject;
import data_visualizer_app.data_access.RoomTrendLineDataAccessObject;
import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.interface_adapter.export.SaveDataController;
import data_visualizer_app.interface_adapter.export.SaveDataPresenter;
import data_visualizer_app.interface_adapter.export.SaveDataViewModel;
import data_visualizer_app.interface_adapter.room.RoomController;
import data_visualizer_app.interface_adapter.room.RoomOutputBoundary;
import data_visualizer_app.interface_adapter.room.RoomPresenter;
import data_visualizer_app.interface_adapter.room.RoomViewModel;
import data_visualizer_app.use_case.export.SaveDataAccessInterface;
import data_visualizer_app.use_case.export.SaveDataInputBoundary;
import data_visualizer_app.use_case.export.SaveDataInteractor;
import data_visualizer_app.use_case.export.SaveDataOutputBoundary;
import data_visualizer_app.use_case.room.RoomInputBoundary;
import data_visualizer_app.use_case.room.RoomInteractor;
import data_visualizer_app.view.ExportView;

import data_visualizer_app.interface_adapter.*;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVController;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVOutputBoundary;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVPresenter;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVViewModel;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInputBoundary;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInteractor;
import data_visualizer_app.data_access.InMemoryWorkingSetDataAccessObject;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationController;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationPresenter;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationViewModel;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationDataAccessInterface;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationInputBoundary;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationInteractor;
import data_visualizer_app.use_case.data_to_visualization.DataToVisualizationOutputBoundary;
import data_visualizer_app.data_access.InMemoryStyleDataAccessObject;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataController;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataPresenter;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataViewModel;
import data_visualizer_app.use_case.customize_data.CustomizeDataInputBoundary;
import data_visualizer_app.use_case.customize_data.CustomizeDataInteractor;
import data_visualizer_app.use_case.customize_data.CustomizeDataOutputBoundary;
import data_visualizer_app.view.CustomizeDataView;
import data_visualizer_app.view.DataToVisualizationView;
import data_visualizer_app.view.LoadFromCSVView;
import data_visualizer_app.view.ViewManager;
import data_visualizer_app.interface_adapter.filter.FilterViewModel;
import data_visualizer_app.view.filter.FilterView;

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
        final LoadFromCSVOutputBoundary loadFromCSVPresenter =
                new LoadFromCSVPresenter(this.loadFromCSVViewModel,
                this.viewManagerModel);
        final LoadFromCSVInputBoundary loadFromCSVInteractor = new LoadFromCSVInteractor(
                this.workingSetDataAccessObject::saveWorkingSet, loadFromCSVPresenter);

        LoadFromCSVController loadFromCSVController =
                new LoadFromCSVController(loadFromCSVInteractor);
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
        this.dataToVisualizationView = new DataToVisualizationView
                (this.dataToVisualizationViewModel);
        this.dataToVisualizationView.setViewManagerModel(this.viewManagerModel);

        this.dataToVisualizationView.setWorkingSetDataAccessObject(this.workingSetDataAccessObject);

        this.cardPanel.add(dataToVisualizationView, DataToVisualizationViewModel.VIEW_NAME);

        return this;
    }

    public AppBuilder addDataToVisualizationUseCase()
    {
        final DataToVisualizationOutputBoundary dataToVisualizationPresenter =
                new DataToVisualizationPresenter(this.dataToVisualizationViewModel,
                        this.viewManagerModel);
        final DataToVisualizationDataAccessInterface dataToVisualizationDataAccessObject =
                this.workingSetDataAccessObject::getWorkingSet;
        final DataToVisualizationInputBoundary dataToVisualizationInteractor =
                new DataToVisualizationInteractor(dataToVisualizationDataAccessObject,
                        this.styleDataAccessObject, dataToVisualizationPresenter);

        this.dataToVisualizationView
                .setController(new DataToVisualizationController(dataToVisualizationInteractor));
        return this;
    }

    // Shared store for the colors and shapes, so customize saves them and the graph reads them.
    private final InMemoryStyleDataAccessObject styleDataAccessObject =
            new InMemoryStyleDataAccessObject();

    private CustomizeDataView customizeDataView;
    private CustomizeDataViewModel customizeDataViewModel;

    public AppBuilder addCustomizeDataView()
    {
        this.customizeDataViewModel = new CustomizeDataViewModel();
        this.customizeDataView = new CustomizeDataView(this.customizeDataViewModel);

        this.cardPanel.add(customizeDataView, CustomizeDataViewModel.VIEW_NAME);

        return this;
    }

    /**
     * Must be called after addDataToVisualizationView(),
     * because applying styles returns to the graph.
     */
    public AppBuilder addCustomizeDataUseCase()
    {
        final CustomizeDataOutputBoundary customizeDataPresenter = new CustomizeDataPresenter(
                this.customizeDataViewModel, this.dataToVisualizationViewModel,
                this.viewManagerModel);
        final CustomizeDataInputBoundary customizeDataInteractor =
                new CustomizeDataInteractor(this.styleDataAccessObject,
                        this.workingSetDataAccessObject::getWorkingSet, customizeDataPresenter);

        this.customizeDataView.setCustomizeDataController
                (new CustomizeDataController(customizeDataInteractor));
        return this;
    }

    public AppBuilder addRoomUseCase()
    {
        final RoomViewModel roomViewModel = new RoomViewModel();

        final RoomOutputBoundary roomPresenter =
                new RoomPresenter(roomViewModel, this.viewManagerModel);

        final RoomInputBoundary roomInteractor =
                new RoomInteractor(
                        this.workingSetDataAccessObject::getWorkingSet,
                        new RoomTrendLineDataAccessObject(), roomPresenter);

        this.dataToVisualizationView.setRoomController(new RoomController(roomInteractor));
        this.dataToVisualizationView.setRoomViewModel(roomViewModel);
        return this;
    }

    /**
     * Adds the filter screen. It works on the same working set as import and the graph.
     */
    public AppBuilder addFilterView()
    {
        final FilterView filterView =
                new FilterViewBuilder(this.workingSetDataAccessObject,
                        this.viewManagerModel).build();
        this.cardPanel.add(filterView, FilterViewModel.VIEW_NAME);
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

    /**
     * Adds the Export use case.
     * Assembles the DAO, Presenter, Interactor, and Controller,
     * and injects them into the visualization view.
     */
    public AppBuilder addExportUseCase() {

        // Set up the use case engine
        SaveDataViewModel saveDataViewModel = new SaveDataViewModel();
        SaveDataOutputBoundary saveDataPresenter =
                new SaveDataPresenter(saveDataViewModel);
        SaveDataAccessInterface saveDataDAO =
                new FileSaveDataAccessObject();
        SaveDataInputBoundary saveDataInteractor =
                new SaveDataInteractor(saveDataDAO, saveDataPresenter);
        SaveDataController saveDataController =
                new SaveDataController(saveDataInteractor);

        // Inject the controller, view model, and pure data into the visualization view
        if (this.dataToVisualizationView != null) {
            this.dataToVisualizationView.setSaveDataController(saveDataController);
            this.dataToVisualizationView.setSaveDataViewModel(saveDataViewModel);
            if (this.workingSetDataAccessObject.getWorkingSet() != null) {
                data_visualizer_app.entity.DataTable table = this.workingSetDataAccessObject
                        .getWorkingSet().getData();
                data_visualizer_app.use_case.export.ExportData pureData =
                        new data_visualizer_app.use_case.export.ExportData(table);

                this.dataToVisualizationView.setExportData(pureData);
            }
        }

        return this;
    }

}
