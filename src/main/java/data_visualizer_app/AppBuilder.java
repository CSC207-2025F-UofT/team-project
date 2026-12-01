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

    public JFrame build()
    {
        final JFrame frame = new JFrame("DataViz");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(this.cardPanel);

        // viewManagerModel.setState(X);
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
