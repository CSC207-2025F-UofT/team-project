package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.canvas.CanvasViewModelListener;
import entity.Canvas;
import entity.Image;
import entity.Layer;
import interface_adapter.home.HomeViewModel;
import interface_adapter.import_image.ImportImageController;
import interface_adapter.canvas.CanvasController;
import interface_adapter.free_draw.FreeDrawController;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.import_image.ImportImageController;
import interface_adapter.manage_layers.ManageLayersController;
import interface_adapter.publish_project.PublishProjectController;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CanvasView extends JPanel implements ActionListener, CanvasViewModelListener {

    private ViewManagerModel viewManagerModel = null;
    private final CanvasViewModel canvasViewModel;
    private ImportImageController importImageController = null;
    private PublishProjectController publishProjectController = null;
    private ManageLayersController manageLayersController = null;

    // Main panels
    private final JPanel topPanel = new JPanel();
    private final JPanel toolbarPanel = new JPanel();
    private final JPanel sidebarPanel = new JPanel();
    private final JPanel bottomPanel = new JPanel();
    private final FreeDrawingPanel canvasPanel;

    // Top bar
    private final JButton homeButton = new JButton("Home");
    private final JLabel titleLabel = new JLabel();
    private final JButton undoButton = new JButton("Undo");
    private final JButton redoButton = new JButton("Redo");

    // Toolbar
    private final ButtonGroup toolGroup = new ButtonGroup();
    private final JButton importButton = new JButton("Import");
    private final JButton searchButton = new JButton("Search");
    private final JToggleButton selectButton = new JToggleButton("Select");
    private final JToggleButton drawButton = new JToggleButton("Draw");
    private final JToggleButton shapeButton = new JToggleButton("Shape");
    private final JToggleButton eraserButton = new JToggleButton("Eraser");

    // Sidebar
    private final DefaultListModel<String> layerModel = new DefaultListModel<>();
    private final JList<String> layerList = new JList<>(layerModel);
    private final JPanel paletteColoursPanel = new JPanel();
    private final List<JButton> paletteButtons = new ArrayList<>();
    private final JButton createPaletteButton = new JButton("Create Colour Palette");
    private final JButton toggleVisibilityButton = new JButton("Toggle Visibility");
    private final JButton deleteLayerButton = new JButton("Delete Layer");

    // Bottom bar
    private final JButton exportButton = new JButton("Export");
    private final JButton saveButton = new JButton("Save");
    private final JButton publishButton = new JButton("Publish");


    public CanvasView(CanvasViewModel canvasViewModel, FreeDrawViewModel freeDrawViewModel) {
        this.canvasViewModel = canvasViewModel;
        canvasViewModel.addListener(this);
        this.canvasPanel = new FreeDrawingPanel(canvasViewModel, freeDrawViewModel);
        // Show new drawing layers in the Layers list as soon as they're created
        freeDrawViewModel.addListener(() -> updateLayerList(freeDrawViewModel.getState().getLayerNames()));

        setLayout(new BorderLayout());

        createCenterPanel();
        createTopPanel();
        createToolbarPanel();
        createSidebarPanel();
        createBottomPanel();

        add(topPanel, BorderLayout.NORTH);
        add(toolbarPanel, BorderLayout.WEST);
        JScrollPane canvasScrollPane = new JScrollPane(canvasPanel);
        add(canvasScrollPane, BorderLayout.CENTER);
        add(sidebarPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        initializeActionListeners();
    }

    private void createCenterPanel() {
        final CanvasState currentState = canvasViewModel.getState();
        canvasPanel.setBackground(currentState.getCanvasColour());
        canvasPanel.setPreferredSize(new Dimension(
                currentState.getCanvasWidth(),
                currentState.getCanvasHeight()));
    }

    private void createTopPanel() {
        topPanel.setLayout(new BorderLayout());

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.add(homeButton);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.add(undoButton);
        rightPanel.add(redoButton);

        final CanvasState currentState = canvasViewModel.getState();
        titleLabel.setText(currentState.getTitle());
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        topPanel.add(rightPanel, BorderLayout.EAST);
    }

    private void createToolbarPanel() {
        toolGroup.add(selectButton);
        toolGroup.add(drawButton);
        toolGroup.add(shapeButton);
        toolGroup.add(eraserButton);
        selectButton.setSelected(true);

        toolbarPanel.setLayout(new BoxLayout(toolbarPanel, BoxLayout.Y_AXIS));
        toolbarPanel.add(selectButton);
        toolbarPanel.add(drawButton);
        toolbarPanel.add(shapeButton);
        toolbarPanel.add(eraserButton);
        toolbarPanel.add(importButton);
        toolbarPanel.add(searchButton);
    }

    private void createBottomPanel() {
        bottomPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        bottomPanel.add(exportButton);
        bottomPanel.add(saveButton);
        bottomPanel.add(publishButton);
    }

    private void createSidebarPanel() {
        sidebarPanel.setLayout(new BorderLayout(0, 15));
        sidebarPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JPanel layersPanel = new JPanel(new BorderLayout());
        JLabel layersLabel = new JLabel("Layers");
        layerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        layerList.setDragEnabled(true);
        layerList.setDropMode(DropMode.INSERT);

        JPanel layerButtonsPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        layerButtonsPanel.add(toggleVisibilityButton);
        layerButtonsPanel.add(deleteLayerButton);

        layersPanel.add(layersLabel, BorderLayout.NORTH);
        layersPanel.add(new JScrollPane(layerList), BorderLayout.CENTER);
        layersPanel.add(layerButtonsPanel, BorderLayout.SOUTH);


        JPanel coloursPanel = new JPanel(new BorderLayout(0, 10));
        JLabel paletteLabel = new JLabel("Colour Palette");
        paletteColoursPanel.setLayout(new GridLayout(0, 4, 5, 5));
        for (int i = 0; i < 12; i++) {
            JButton colourButton = new JButton();

            colourButton.setPreferredSize(new Dimension(35, 35));
            colourButton.setBackground(Color.WHITE);
            colourButton.setOpaque(true);
            colourButton.setBorder(BorderFactory.createLineBorder(Color.GRAY));

            paletteButtons.add(colourButton);
            paletteColoursPanel.add(colourButton);
        }

        coloursPanel.add(paletteLabel, BorderLayout.NORTH);
        coloursPanel.add(paletteColoursPanel, BorderLayout.CENTER);
        coloursPanel.add(createPaletteButton, BorderLayout.SOUTH);

        sidebarPanel.add(layersPanel, BorderLayout.CENTER);
        sidebarPanel.add(coloursPanel, BorderLayout.SOUTH);
    }


    private void initializeActionListeners() {
        homeButton.addActionListener(this);
        undoButton.addActionListener(this);
        redoButton.addActionListener(this);
        importButton.addActionListener(this);
        searchButton.addActionListener(this);
        selectButton.addActionListener(this);
        drawButton.addActionListener(this);
        shapeButton.addActionListener(this);
        eraserButton.addActionListener(this);
        exportButton.addActionListener(this);
        saveButton.addActionListener(this);
        publishButton.addActionListener(this);
        createPaletteButton.addActionListener(this);
        toggleVisibilityButton.addActionListener(this);
        deleteLayerButton.addActionListener(this);

        for (JButton colourButton : paletteButtons) {
            colourButton.addActionListener(this);
        }
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == homeButton) {
            // Exit canvas, return to Home view
            if (viewManagerModel != null) {
                viewManagerModel.setState(HomeViewModel.VIEW_NAME);
                viewManagerModel.notifyViewChanged();
            }
        } else if (source == undoButton) {
            // Undo last action
        } else if (source == redoButton) {
            // Redo last action

        } else if (source == importButton) {
            // Import image
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                final CanvasState currentState = canvasViewModel.getState();
                importImageController.execute(selectedFile, currentState.getProjectId());
            }

        } else if (source == searchButton) {
            // Open image search
        } else if (source == selectButton) {
            // Switch to select tool
            canvasPanel.setDrawingEnabled(false);
        } else if (source == drawButton) {
            // Switch to brush tool: the next stroke starts a new drawing layer
            canvasPanel.setDrawingEnabled(true);
            canvasPanel.startNewDrawing();
        } else if (source == shapeButton) {
            // Switch to shape tool
            canvasPanel.setDrawingEnabled(false);
        } else if (source == eraserButton) {
            // Switch to eraser tool
            canvasPanel.setDrawingEnabled(false);
        } else if (source == createPaletteButton) {
            // Open colour palette dialog
        } else if (source == saveButton) {
            // Save project
        } else if (source == exportButton) {
            // Export project
        } else if (source == toggleVisibilityButton) {
            // Toggle visibility of the selected layer
            final int index = layerList.getSelectedIndex();
            if (index >= 0 && manageLayersController != null) {
                manageLayersController.toggleVisibility(canvasViewModel.getState().getProjectId(), index);
            }
        } else if (source == deleteLayerButton) {
            // Delete the selected layer
            final int index = layerList.getSelectedIndex();
            if (index >= 0 && manageLayersController != null) {
                manageLayersController.deleteLayer(canvasViewModel.getState().getProjectId(), index);
            }
        } else if (source == publishButton) {
            // Publish project
            if (publishProjectController == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cannot publish in this preview.",
                        "Error",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            final CanvasState currentState = canvasViewModel.getState();

            PublishProjectDialogView dialog = new PublishProjectDialogView(
                    parentWindow,
                    currentState.getTitle(),
                    createCanvasPreview()
            );
            dialog.setVisible(true);

            if (dialog.isPublished()) {
                publishProjectController.execute(
                        currentState.getProjectId(),
                        dialog.getPublishName(),
                        dialog.getPublishDescription(),
                        currentState.getUserId(),
                        currentState.getDisplayName()
                );
            }
        }
    }

    public void setImportImageController(ImportImageController importImageController) {
        this.importImageController = importImageController;
    }

    public void setPublishProjectController(PublishProjectController publishProjectController) {
        this.publishProjectController = publishProjectController;
    }

    public void setFreeDrawController(FreeDrawController freeDrawController) {
        canvasPanel.setFreeDrawController(freeDrawController);
    }

    public void setManageLayersController(ManageLayersController manageLayersController) {
        this.manageLayersController = manageLayersController;
        layerList.setTransferHandler(new LayerTransferHandler(
                layerList,
                () -> canvasViewModel.getState().getProjectId(),
                manageLayersController));
    }

    @Override
    public void stateChanged() {
        CanvasState canvasState = canvasViewModel.getState();
        updateErrorMessage(canvasState);
        updatePublishMessage(canvasState);
        canvasPanel.repaint();
        updateLayerPanel(canvasState);
    }

    private void updateLayerPanel(CanvasState canvasState) {
        updateLayerList(canvasState.getLayerNames());
        layerList.setSelectedValue(canvasState.getSelectedLayerName(), true);
    }

    private void updateLayerList(List<String> layerNames) {
        layerModel.clear();
        for (String name : layerNames) {
            layerModel.addElement(name);
        }
    }

    private void updateErrorMessage(CanvasState canvasState) {
        if (canvasState.getErrorMessage() != null
                && !canvasState.getErrorMessage().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    canvasState.getErrorMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            canvasState.setErrorMessage("");
        }
    }

    private void updatePublishMessage(CanvasState canvasState) {
        if (canvasState.getPublishMessage() != null
                && !canvasState.getPublishMessage().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    canvasState.getPublishMessage(),
                    "Publish",
                    JOptionPane.INFORMATION_MESSAGE
            );
            canvasState.setPublishMessage("");
        }
    }

    public void setViewManagerModel(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    private JComponent createCanvasPreview() {
        int width = canvasPanel.getWidth();
        int height = canvasPanel.getHeight();
        if (width <= 0 || height <= 0) {
            width = canvasPanel.getPreferredSize().width;
            height = canvasPanel.getPreferredSize().height;
        }

        // convert to image
        BufferedImage snapshot = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = snapshot.createGraphics();
        canvasPanel.paint(g2d);
        g2d.dispose();

        //resize
        double scale = Math.min(380.0 / width, 230.0 / height);
        int scaledWidth = Math.max(1, (int) Math.round(width * scale));
        int scaledHeight = Math.max(1, (int) Math.round(height * scale));
        java.awt.Image scaledImage = snapshot.getScaledInstance(
                scaledWidth, scaledHeight, java.awt.Image.SCALE_SMOOTH
        );

        return new JLabel(new ImageIcon(scaledImage));
    }

private class DrawingPanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        CanvasState currentState = canvasViewModel.getState();
        Canvas canvas = currentState.getCanvas();

        for (Layer layer : canvas.getLayers()) {
            if (layer instanceof Image && layer.isVisible()) {
                Image image = (Image) layer;
                g.drawImage(
                        image.getEditedImage(),
                        image.getX(),
                        image.getY(),
                        image.getEditedImage().getWidth(),
                        image.getEditedImage().getHeight(),
                        this
                );
            }
        }
    }

}
}
