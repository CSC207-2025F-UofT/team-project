package data_visualizer_app.view;

import data_visualizer_app.interface_adapter.export.*;
import data_visualizer_app.use_case.export.ExportData;
import data_visualizer_app.use_case.export.ExportDataProvider;
import data_visualizer_app.use_case.export.ExportType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.awt.Desktop;

/**
 * The View for exporting data and charts.
 * Displays a preview of the data and allows the user to select export formats.
 */
public class ExportView extends JPanel implements ActionListener, SaveDataViewModelListener {

    private final SaveDataViewModel viewModel;
    private SaveDataController controller;

    /** The data to be exported. */
    private ExportData currentData;

    /** The interface to fetch the latest export data. */
    private ExportDataProvider dataAccess;

    private final JComboBox<ExportType> formatDropdown;
    private final JButton exportButton;

    private final DataTableAdapter tableAdapter;

    private final JCheckBox openFileCheckbox;

    /** The chart image to be exported. */
    private BufferedImage currentImage;

    /**
     * Sets the chart image to be exported.
     *
     * @param image the chart image
     */
    public void setChartImage(BufferedImage image) {
        this.currentImage = image;
    }

    /**
     * Constructs the ExportView.
     *
     * @param viewModel the view model
     */
    public ExportView(SaveDataViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        data_visualizer_app.entity.DataTable mockTable = new data_visualizer_app.entity.DataTable(
                java.util.Arrays.asList("Column A", "Column B"),
                java.util.Arrays.asList(
                        java.util.Arrays.asList(1.1, 2.2),
                        java.util.Arrays.asList(3.3, 4.4)
                )
        );
        this.currentData = new ExportData(mockTable);
        this.setLayout(new BorderLayout(10, 10));

        // Use the Adapter to bridge data with JTable
        tableAdapter = new DataTableAdapter(currentData);
        JTable previewTable = new JTable(tableAdapter);

        JPanel controlPanel = new JPanel(new FlowLayout());
        formatDropdown = new JComboBox<>(ExportType.values());
        exportButton = new JButton("Export");
        exportButton.addActionListener(this);

        openFileCheckbox = new JCheckBox("Open file after export", true);

        controlPanel.add(new JLabel("Format:"));
        controlPanel.add(formatDropdown);
        controlPanel.add(openFileCheckbox);
        controlPanel.add(exportButton);

        this.add(new JLabel("Data Preview:"), BorderLayout.NORTH);
        this.add(new JScrollPane(previewTable), BorderLayout.CENTER);
        this.add(controlPanel, BorderLayout.SOUTH);
    }

    /**
     * Sets the controller for this view.
     *
     * @param controller the export controller
     */
    public void setController(SaveDataController controller) {
        this.controller = controller;
    }

    /**
     * Sets the data access interface to fetch the latest data.
     *
     * @param dataAccess the export data access
     */
    public void setExportDataAccess(ExportDataProvider dataAccess) {
        this.dataAccess = dataAccess;
        if (this.dataAccess != null) {
            this.currentData = this.dataAccess.getExportData();
            if (tableAdapter != null) {
                tableAdapter.fireTableDataChanged();
            }
        }
    }

    /**
     * Handles the export button click.
     * Chooses the format, saves the file, and optionally opens it.
     */
    @Override
    public void actionPerformed(ActionEvent evt) {
        if (evt.getSource().equals(exportButton)) {
            if (this.dataAccess != null) {
                this.currentData = this.dataAccess.getExportData();
            }
            if (currentData == null || currentData.getDataTable() == null || currentData
                    .getDataTable().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No data loaded yet! Please import data first",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                ExportType type = (ExportType) formatDropdown.getSelectedItem();

                if (type == ExportType.CSV_DATA && !path.endsWith(".csv")) path += ".csv";
                if (type == ExportType.JPG_CHART_ONLY && !path.endsWith(".jpg")) path += ".jpg";
                if (type == ExportType.PDF_WITH_CHART && !path.endsWith(".pdf")) path += ".pdf";

                // call Controller for export
                if (controller != null) {
                    controller.execute(currentData, path, currentImage, type);

                    // Automatically open the exported file if checked
                    if (openFileCheckbox.isSelected()) {
                        try {
                            File fileToOpen = new File(path);
                            if (Desktop.isDesktopSupported() && fileToOpen.exists()) {
                                Desktop.getDesktop().open(fileToOpen);
                            }
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(this,
                                    "Export successful, but could not open the file automatically.",
                                    "Warning", JOptionPane.WARNING_MESSAGE);
                        }
                    }
                }
            }
        }
    }

    /**
     * Called by the ViewModel when the export is completed.
     */
    @Override
    public void exportCompleted() {
        SaveDataState state = viewModel.getState();
        if (state.isSuccess()) {
            JOptionPane.showMessageDialog(this, state.getMessage(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, state.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}