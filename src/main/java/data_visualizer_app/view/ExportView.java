package data_visualizer_app.view;



import data_visualizer_app.interface_adapter.export.*;
import data_visualizer_app.use_case.export.ExportData;
import data_visualizer_app.use_case.export.ExportType;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.List;

public class ExportView extends JPanel implements ActionListener, SaveDataViewModelListener {

    private final SaveDataViewModel viewModel;
    private SaveDataController controller;

    private ExportData currentData;

    private final JComboBox<ExportType> formatDropdown;
    private final JButton exportButton;

    private final DataTableAdapter tableAdapter;

    private BufferedImage currentImage;

    public void setChartImage(BufferedImage image) {
        this.currentImage = image;
    }

    public ExportView(SaveDataViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        this.currentData = new ExportData(
                java.util.Arrays.asList("Column A", "Column B"),
                java.util.Arrays.asList(java.util.Arrays.asList(1.1, 2.2), java.util.Arrays.asList(3.3, 4.4))
        );
        this.setLayout(new BorderLayout(10, 10));

        // 使用 Adapter
        tableAdapter = new DataTableAdapter(currentData);
        JTable previewTable = new JTable(tableAdapter);

        JPanel controlPanel = new JPanel(new FlowLayout());
        formatDropdown = new JComboBox<>(ExportType.values());
        exportButton = new JButton("Export");
        exportButton.addActionListener(this);
        controlPanel.add(new JLabel("Format:"));
        controlPanel.add(formatDropdown);
        controlPanel.add(exportButton);

        this.add(new JLabel("Data Preview:"), BorderLayout.NORTH);
        this.add(new JScrollPane(previewTable), BorderLayout.CENTER);
        this.add(controlPanel, BorderLayout.SOUTH);
    }



    public void setController(SaveDataController controller) {
        this.controller = controller;
    }


    public void setExportData(ExportData exportData) {
        this.currentData = exportData;
        tableAdapter.fireTableDataChanged();
    }

    @Override
    public void actionPerformed(ActionEvent evt) {
        if (evt.getSource().equals(exportButton)) {
            if (currentData == null || currentData.getRows().isEmpty()) {
                JOptionPane.showMessageDialog(this, "No data loaded yet! Please import data first", "Error", JOptionPane.ERROR_MESSAGE);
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
                }
            }
        }
    }

    // Presenter finished，use ViewModel to notify
    @Override
    public void exportCompleted() {
        SaveDataState state = viewModel.getState();
        if (state.isSuccess()) {
            JOptionPane.showMessageDialog(this, state.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, state.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}