package data_visualizer_app.demo;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.interface_adapter.export.*;
import data_visualizer_app.use_case.export.*;
import data_visualizer_app.data_access.FileSaveDataAccessObject;
import data_visualizer_app.view.ExportView;

import javax.swing.*;
import java.util.Arrays;

public class RunExportDemo {
    public static void main(String[] args) {
        // CA
        SaveDataViewModel viewModel = new SaveDataViewModel();
        SaveDataOutputBoundary presenter = new SaveDataPresenter(viewModel);
        SaveDataAccessInterface dao = new FileSaveDataAccessObject();
        SaveDataInputBoundary interactor = new SaveDataInteractor(dao, presenter);
        SaveDataController controller = new SaveDataController(interactor);

        DataTable fakeTable = new DataTable(
                Arrays.asList("Col1", "Col2"),
                Arrays.asList(Arrays.asList(1.0, 2.0))
        );
        ExportData fakeData = new ExportData(fakeTable);

        ExportView exportView = new ExportView(viewModel);
        exportView.setController(controller);
        exportView.setExportDataAccess(() -> fakeData);

        JFrame frame = new JFrame("Export Test Window");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(exportView);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
