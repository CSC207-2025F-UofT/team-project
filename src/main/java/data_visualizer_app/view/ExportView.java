package data_visualizer_app.view;

import data_visualizer_app.interface_adapter.export.SaveDataController;
import data_visualizer_app.interface_adapter.export.SaveDataState;
import data_visualizer_app.interface_adapter.export.SaveDataViewModel;
import data_visualizer_app.interface_adapter.export.SaveDataViewModelListener;
import data_visualizer_app.use_case.export.ExportType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class ExportView extends JPanel implements ActionListener, SaveDataViewModelListener {

    private final SaveDataViewModel viewModel;
    private SaveDataController controller;

    private final JComboBox<ExportType> formatDropdown;
    private final JButton exportButton;

    private final List<List<String>> currentData = List.of(
            List.of("1", "1"),
            List.of("1", "1")
    );

    // fake photo（100x100 black）
    private final BufferedImage currentImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);

    public ExportView(SaveDataViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this); // listner

        this.setLayout(new FlowLayout());

        formatDropdown = new JComboBox<>(ExportType.values());

        // export bottom
        exportButton = new JButton("Export");
        exportButton.addActionListener(this);

        // add to panel
        this.add(new JLabel("Format:"));
        this.add(formatDropdown);
        this.add(exportButton);
    }

    public void setController(SaveDataController controller) {
        this.controller = controller;
    }

    @Override
    public void actionPerformed(ActionEvent evt) {
        if (evt.getSource().equals(exportButton)) {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                ExportType type = (ExportType) formatDropdown.getSelectedItem();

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