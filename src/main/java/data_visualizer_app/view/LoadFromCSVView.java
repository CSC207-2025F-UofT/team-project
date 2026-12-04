package data_visualizer_app.view;

import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVController;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVViewModel;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoadFromCSVView extends JPanel implements ActionListener, LoadFromCSVViewModelListener
{
    private final LoadFromCSVViewModel loadFromCSVViewModel;
    private LoadFromCSVController loadFromCSVController;

    private final JLabel titleLabel;
    private final JButton chooseFileButton;
    private final JLabel fileChosenLabel;
    private final JButton visualizeButton;

    private String selectedFilePath = "";

    public LoadFromCSVView(LoadFromCSVViewModel loadFromCSVViewModel)
    {
        this.loadFromCSVViewModel = loadFromCSVViewModel;
        this.loadFromCSVViewModel.addListener(this);

        this.setLayout(new BorderLayout(0, 20));

        this.titleLabel = new JLabel("Welcome to DataViz!", SwingConstants.CENTER);
        this.add(this.titleLabel, BorderLayout.NORTH);

        JPanel centrePanel = new JPanel();
        centrePanel.setLayout(new BoxLayout(centrePanel, BoxLayout.Y_AXIS));
        centrePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centrePanel.setOpaque(false);

        chooseFileButton = new JButton("Choose File");
        chooseFileButton.setOpaque(true);
        chooseFileButton.setFocusPainted(false);
        chooseFileButton.addActionListener(this::chooseFile);
        chooseFileButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        fileChosenLabel = new JLabel("File Chosen: (filepath)");
        fileChosenLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        visualizeButton = new JButton("Visualize!");
        visualizeButton.setOpaque(true);
        visualizeButton.setFocusPainted(false);
        visualizeButton.setEnabled(false);
        visualizeButton.addActionListener(e -> {
            this.loadFromCSVController.execute(this.selectedFilePath);
        });
        visualizeButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        centrePanel.add(chooseFileButton);
        centrePanel.add(fileChosenLabel);
        centrePanel.add(visualizeButton);

        this.add(centrePanel);
        this.setPreferredSize(new Dimension(300, 200));
    }

    private void chooseFile(ActionEvent e)
    {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION)
        {
            this.selectedFilePath = chooser.getSelectedFile().getPath();
            fileChosenLabel.setText("File Chosen: " + this.spliceFilePath(this.selectedFilePath));
            this.visualizeButton.setEnabled(true);
        }
    }

    private String spliceFilePath(String filePath)
    {
        StringBuilder splicer = new StringBuilder();
        for (int index = filePath.length() - 1; index >= 0; index--)
        {
            if (filePath.charAt(index) == '/')
                break;

            splicer.insert(0, filePath.charAt(index));
        }
        return splicer.toString();
    }

    @Override
    public void stateChanged()
    {

    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        System.out.println("Functionality not implemented yet!");
    }

    public void setLoadFromCSVController(LoadFromCSVController controller)
    {
        this.loadFromCSVController = controller;
    }
}
