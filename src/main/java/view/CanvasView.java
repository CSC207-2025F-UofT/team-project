package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.canvas.CanvasViewModelListener;
import interface_adapter.colour_palette.ColourPaletteState;
import interface_adapter.colour_palette.ColourPaletteViewModel;
import interface_adapter.colour_palette.GeneratePaletteController;
import interface_adapter.colour_palette.SavePaletteController;
import interface_adapter.draw_shape.DrawShapeController;
import interface_adapter.draw_shape.DrawShapeViewModel;
import entity.Canvas;
import entity.Image;
import entity.Layer;
import interface_adapter.home.HomeViewModel;
import interface_adapter.import_image.ImportImageController;
import interface_adapter.canvas.CanvasController;
import interface_adapter.free_draw.FreeDrawController;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.manage_layers.ManageLayersController;
import interface_adapter.move_shape.MoveShapeController;
import interface_adapter.move_stroke.MoveStrokeController;
import interface_adapter.publish_project.PublishProjectController;
import interface_adapter.search_for_image.SearchForImageController;
import interface_adapter.search_for_image.SearchForImageViewModel;
import interface_adapter.undo_redo.UndoRedoController;
//import interface_adapter.save_project.SaveProjectController;
import interface_adapter.save_project.SaveProjectController;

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

    // The sidebar always has this width, so the canvas doesn't change in size when layers or colours change
    private static final int SIDEBAR_WIDTH = 240;

    // How many colours a palette has (The Color API is asked for this many)
    private static final int PALETTE_SIZE = 6;

    // The width and height of each palette swatch in the sidebar
    private static final int SWATCH_SIZE = 52;

    // The size of every toolbar button
    private static final Dimension TOOL_BUTTON_SIZE = new Dimension(100, 28);

    // Shape tool options
    private static final String[] SHAPES = {"Circle", "Square", "Star", "Heart"};
    private final JPopupMenu shapeMenu = new JPopupMenu();

    // Width tool option
    private static final int[] WIDTHS = {1, 2, 3, 5, 8, 12, 20};
    private static final int DEFAULT_WIDTH = 3;
    private final JButton widthButton = new JButton();
    private final JPopupMenu widthMenu = new JPopupMenu();

    private ViewManagerModel viewManagerModel = null;
    private final CanvasViewModel canvasViewModel;
    private final SearchForImageViewModel searchViewModel;
    private final FreeDrawViewModel freeDrawViewModel;
    private final DrawShapeViewModel drawShapeViewModel;
    private final ColourPaletteViewModel colourPaletteViewModel;
    private GeneratePaletteController generatePaletteController = null;
    private SavePaletteController savePaletteController = null;
    private ImportImageController importImageController = null;
    private SearchForImageController searchForImageController = null;
    private PublishProjectController publishProjectController = null;
    private UndoRedoController undoRedoController = null;
//    private SaveProjectController saveProjectController = null;
    private UndoRedoController undoRedoController = null;

    // The Create Colour Palette window, while it's open
    private ColourPaletteDialogView paletteDialog;
    private SaveProjectController saveProjectController;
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
    private final JToggleButton shapeButton = new JToggleButton("Shape \u25BE");
    private final JToggleButton eraserButton = new JToggleButton("Eraser");

    // Sidebar
    private final DefaultListModel<String> layerModel = new DefaultListModel<>();
    private final JList<String> layerList = new JList<>(layerModel);
    private final JPanel paletteColoursPanel = new JPanel();
    private final List<ColourSwatchButton> paletteButtons = new ArrayList<>();
    private final JButton createPaletteButton = new JButton("Create Colour Palette");
    private final JButton toggleVisibilityButton = new JButton("Toggle Visibility");
    private final JButton deleteLayerButton = new JButton("Delete Layer");

    // Bottom bar
    private final JButton exportButton = new JButton("Export");
    private final JButton saveButton = new JButton("Save");
    private final JButton publishButton = new JButton("Publish");


    public CanvasView(CanvasViewModel canvas, FreeDrawViewModel free) {
        this(canvas, free, new DrawShapeViewModel(), new ColourPaletteViewModel(), new SearchForImageViewModel());
    }

    public CanvasView(CanvasViewModel canvasViewModel, FreeDrawViewModel freeDrawViewModel,
                      DrawShapeViewModel drawShapeViewModel, ColourPaletteViewModel colourPaletteViewModel,
                      SearchForImageViewModel searchViewModel) {
        this.canvasViewModel = canvasViewModel;
        this.searchViewModel = searchViewModel;
        this.freeDrawViewModel = freeDrawViewModel;
        this.drawShapeViewModel = drawShapeViewModel;
        this.colourPaletteViewModel = colourPaletteViewModel;
        // Show the saved palette in the sidebar as soon as it's saved
        colourPaletteViewModel.addListener(this::updatePaletteSwatches);
        canvasViewModel.addListener(this);
        this.canvasPanel = new FreeDrawingPanel(canvasViewModel, freeDrawViewModel, drawShapeViewModel);
        // Show new drawing and shape layers in the Layers list as soon as they're created
        freeDrawViewModel.addListener(() -> updateLayerList(freeDrawViewModel.getState().getLayerNames()));
        drawShapeViewModel.addListener(() -> updateLayerList(drawShapeViewModel.getState().getLayerNames()));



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

        // stays the same width no matter which shape's name is shown on the Shape button (layout)
        for (AbstractButton button : new AbstractButton[] {
                selectButton, drawButton, shapeButton, eraserButton, importButton, searchButton}) {
            button.setPreferredSize(TOOL_BUTTON_SIZE);
            button.setMinimumSize(TOOL_BUTTON_SIZE);
            button.setMaximumSize(TOOL_BUTTON_SIZE);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            toolbarPanel.add(button);
        }

        // Shape tool options
        for (String shape : SHAPES) {
            JMenuItem item = new JMenuItem(shape);
            item.addActionListener(e -> chooseShape(shape));
            shapeMenu.add(item);
        }
        toolbarPanel.add(Box.createVerticalStrut(10));

        // Width size title
        JLabel widthLabel = new JLabel("Width size");
        widthLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        widthLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 4, 0));
        toolbarPanel.add(widthLabel);

        // Width dropdown, each option shows a line of that thickness
        for (int width : WIDTHS) {
            JMenuItem item = new JMenuItem(width + " px", new LineWidthIcon(width));
            item.addActionListener(e -> chooseWidth(width));
            widthMenu.add(item);
        }
        widthButton.setToolTipText("Line width for Draw and Shape");
        widthButton.setPreferredSize(TOOL_BUTTON_SIZE);
        widthButton.setMinimumSize(TOOL_BUTTON_SIZE);
        widthButton.setMaximumSize(TOOL_BUTTON_SIZE);
        widthButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        toolbarPanel.add(widthButton);
        chooseWidth(DEFAULT_WIDTH);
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
        // A fixed width (a new palette or long layer names will not resize the sidebar)
        sidebarPanel.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        sidebarPanel.setMinimumSize(new Dimension(SIDEBAR_WIDTH, 0));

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
        // 6 colour swatches (in 2 rows of 3)
        paletteColoursPanel.setLayout(new GridLayout(2, 3, 8, 8));
        for (int i = 0; i < PALETTE_SIZE; i++) {
            ColourSwatchButton colourButton = new ColourSwatchButton(SWATCH_SIZE);
            colourButton.setEnabled(false);
            paletteButtons.add(colourButton);
            paletteColoursPanel.add(colourButton);
        }
        JPanel swatchHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        swatchHolder.add(paletteColoursPanel);

        coloursPanel.add(paletteLabel, BorderLayout.NORTH);
        coloursPanel.add(swatchHolder, BorderLayout.CENTER);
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
        widthButton.addActionListener(this);
        eraserButton.addActionListener(this);
        exportButton.addActionListener(this);
        saveButton.addActionListener(this);
        publishButton.addActionListener(this);
        createPaletteButton.addActionListener(this);
        toggleVisibilityButton.addActionListener(this);
        deleteLayerButton.addActionListener(this);

        for (ColourSwatchButton colourButton : paletteButtons) {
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
            // Undo the last edit (only if Undo/Redo is wired up)
            if (undoRedoController != null) {
                undoRedoController.undo();
            }

        } else if (source == redoButton) {
            // Redo the last undone edit (only if Undo/Redo is wired up)
            if (undoRedoController != null) {
                undoRedoController.redo();
            }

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
            SearchForImageDialogView dialog =
                    new SearchForImageDialogView(
                            SwingUtilities.getWindowAncestor(this),
                            searchViewModel,
                            canvasViewModel
                    );
            dialog.setImportController(importImageController);
            dialog.setSearchController(searchForImageController);

            dialog.setVisible(true);


        } else if (source == selectButton) {
            // Switch to select tool
            canvasPanel.setTool(FreeDrawingPanel.Tool.SELECT);
        } else if (source == drawButton) {
            // Switch to brush tool (the next stroke starts a new drawing layer)
            canvasPanel.setTool(FreeDrawingPanel.Tool.DRAW);
            canvasPanel.startNewDrawing();
        } else if (source == shapeButton) {
            // Draws the current shape
            canvasPanel.setTool(FreeDrawingPanel.Tool.SHAPE);
            shapeMenu.show(shapeButton, 0, shapeButton.getHeight());
        } else if (source == widthButton) {
            // Show the dropdown of line widths under the button
            widthMenu.show(widthButton, 0, widthButton.getHeight());
        } else if (source == eraserButton) {
            // Switch to eraser tool
            canvasPanel.setTool(FreeDrawingPanel.Tool.OTHER);
        } else if (source == createPaletteButton) {
            // Open the colour palette window (or bring it to the front if it's already open).
            // It doesn't block the canvas, so the eyedropper can pick colours from it.
            if (paletteDialog != null && paletteDialog.isDisplayable()) {
                paletteDialog.toFront();
            } else {
                paletteDialog = new ColourPaletteDialogView(
                        SwingUtilities.getWindowAncestor(this), colourPaletteViewModel,
                        generatePaletteController,
                        savePaletteController, canvasPanel);
                paletteDialog.setVisible(true);
            }
        } else if (source instanceof ColourSwatchButton && paletteButtons.contains(source)) {
            // Use a saved palette colour for drawing
            selectPaletteColour((ColourSwatchButton) source);
        } else if (source == saveButton) {
            if (saveProjectController == null) {
                JOptionPane.showMessageDialog(
                        this, "Save is not connected yet."
                );
                return;
            }

            saveProjectController.execute(
                    canvasViewModel.getState().getProjectId()
            );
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

            if (dialog.isPublished() && publishProjectController != null) {
                publishProjectController.execute(
                        currentState.getProjectId(),
                        dialog.getPublishName(),
                        dialog.getPublishDescription()
                );
            }
        }
    }

    public void setSaveProjectController(
            SaveProjectController saveProjectController) {
        this.saveProjectController = saveProjectController;
    }

    public void setImportImageController(ImportImageController importImageController) {
        this.importImageController = importImageController;
    }

    public void setSearchForImageController(SearchForImageController searchForImageController) {
        this.searchForImageController = searchForImageController;
    }

    public void setPublishProjectController(PublishProjectController publishProjectController) {
        this.publishProjectController = publishProjectController;
    }

//    public void setSaveProjectController(SaveProjectController saveProjectController) {
//        this.saveProjectController = saveProjectController;
//    }

    public void setGeneratePaletteController(GeneratePaletteController generatePaletteController) {
        this.generatePaletteController = generatePaletteController;
    }

    public void setSavePaletteController(SavePaletteController savePaletteController) {
        this.savePaletteController = savePaletteController;
    }

    /**
     * Fills the sidebar swatches with the saved palette colours.
     */
    private void updatePaletteSwatches() {
        final List<String> colours = colourPaletteViewModel.getState().getSavedColours();
        final String drawingColour = freeDrawViewModel.getState().getCurrentColour();
        for (int i = 0; i < paletteButtons.size(); i++) {
            final ColourSwatchButton button = paletteButtons.get(i);
            if (i < colours.size()) {
                button.setColour(Color.decode(colours.get(i)));
                button.putClientProperty("hex", colours.get(i));
                button.setToolTipText(colours.get(i));
                button.setEnabled(true);
                button.setChosen(colours.get(i).equalsIgnoreCase(drawingColour));
            }
            else {
                button.setColour(null);
                button.putClientProperty("hex", null);
                button.setToolTipText(null);
                button.setEnabled(false);
                button.setChosen(false);
            }
        }
    }

    /**
     * Makes a saved palette colour the drawing colour, and outlines its swatch.
     */
    private void selectPaletteColour(ColourSwatchButton button) {
        final String hex = (String) button.getClientProperty("hex");
        if (hex == null) {
            return;   // empty swatch
        }
        freeDrawViewModel.getState().setCurrentColour(hex);
        drawShapeViewModel.getState().setCurrentColour(hex);   // shapes use the same colour
        for (ColourSwatchButton other : paletteButtons) {
            other.setChosen(other == button);
        }
    }

    /**
     * Picks a shape from the Shape dropdown and switches to the Shape tool.
     */
    private void chooseShape(String shape) {
        drawShapeViewModel.getState().setSelectedShapeType(shape.toUpperCase());
        shapeButton.setText(shape + " \u25BE"); // "\u25BE" represents the down-pointing triangle in dropdown
        shapeButton.setSelected(true);
        canvasPanel.setTool(FreeDrawingPanel.Tool.SHAPE);
    }

    /**
     * Picks a line width from the Width dropdown.
     */
    private void chooseWidth(int width) {
        freeDrawViewModel.getState().setCurrentWidth(width);
        drawShapeViewModel.getState().setCurrentWidth(String.valueOf(width));
        widthButton.setText(width + " px \u25BE"); // "\u25BE" represents the down-pointing triangle in dropdown
    }

    public void setFreeDrawController(FreeDrawController freeDrawController) {
        canvasPanel.setFreeDrawController(freeDrawController);
    }

    public void setDrawShapeController(DrawShapeController drawShapeController) {
        canvasPanel.setDrawShapeController(drawShapeController);
    }

    public void setMoveShapeController(MoveShapeController moveShapeController) {
        canvasPanel.setMoveShapeController(moveShapeController);
    }

    public void setMoveStrokeController(MoveStrokeController moveStrokeController) {
        canvasPanel.setMoveStrokeController(moveStrokeController);
    }

    public void setUndoRedoController(UndoRedoController undoRedoController) {
        this.undoRedoController = undoRedoController;
    }

    public void setManageLayersController(ManageLayersController manageLayersController) {
        this.manageLayersController = manageLayersController;
        layerList.setTransferHandler(new LayerTransferHandler(
                layerList,
                () -> canvasViewModel.getState().getProjectId(),
                manageLayersController));
    }

    public void setUndoRedoController(UndoRedoController controller) {
        this.undoRedoController = controller;
    }

    @Override
    public void stateChanged() {
        CanvasState canvasState = canvasViewModel.getState();
        undoButton.setEnabled(undoRedoController != null && canvasState.getCanUndo());
        redoButton.setEnabled(undoRedoController != null && canvasState.getCanRedo());
        updateErrorMessage(canvasState);

        String message = canvasState.getSaveMessage();

        if (message != null && !message.isEmpty()) {
            canvasState.setSaveMessage("");
            JOptionPane.showMessageDialog(this, message);
        }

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

}
