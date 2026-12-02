package view;

import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.canvas.CanvasViewModelListener;
import interface_adapter.import_image.ImportImageController;
import interface_adapter.search_for_image.SearchForImageController;
import interface_adapter.search_for_image.SearchForImageState;
import interface_adapter.search_for_image.SearchForImageViewModel;
import interface_adapter.search_for_image.SearchForImageViewModelListener;
import use_case.search_for_image.SearchImageResult;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class SearchForImageDialogView extends JDialog implements ActionListener, SearchForImageViewModelListener,
        CanvasViewModelListener {
    private final SearchForImageViewModel viewModel;
    private final CanvasViewModel canvasViewModel;
    private SearchForImageController searchController = null;
    private ImportImageController importController = null;


    private final JTextField searchField = new JTextField(30);
    private final JButton searchButton = new JButton("Go");
    private final JButton importButton = new JButton("Import");

    private final JPanel resultsPanel = new JPanel(new GridLayout(2, 5, 15, 15));

    private final ButtonGroup imageButtonGroup = new ButtonGroup();
    private final List<JToggleButton> imageButtons = new ArrayList<>();

    private List<SearchImageResult> displayedResults = new ArrayList<>();

    public SearchForImageDialogView(Window parent, SearchForImageViewModel viewModel,
                                    CanvasViewModel canvasViewModel) {
        super(parent, "Search For Images", Dialog.ModalityType.APPLICATION_MODAL);
        this.viewModel = viewModel;
        this.canvasViewModel = canvasViewModel;
        viewModel.addListener(this);
        canvasViewModel.addListener(this);

        add(createSearchPanel(), BorderLayout.NORTH);
        add(createResultsPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        initializeActionListeners();

        setSize(900, 650);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        importButton.setEnabled(false);

    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        panel.add(new JLabel("Search:"));
        panel.add(searchField);
        panel.add(searchButton);
        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        JLabel title = new JLabel("Photos by Unsplash");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        container.add(title, BorderLayout.NORTH);
        container.add(resultsPanel, BorderLayout.CENTER);
        container.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return container;
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        panel.add(importButton);
        return panel;
    }

    private void displayResults(List<SearchImageResult> results) {

        resultsPanel.removeAll();
        imageButtons.clear();

        for (int i = 0; i < results.size(); i++) {

            SearchImageResult result = results.get(i);

            JPanel imagePanel = new JPanel(new BorderLayout(5, 5));

            // Image selection button
            JToggleButton imageButton = new JToggleButton();

            ImageIcon icon = new ImageIcon(result.getPreviewImage());
            BufferedImage preview = result.getPreviewImage();

            int originalWidth = preview.getWidth();
            int originalHeight = preview.getHeight();

            double scale = Math.min(
                    130.0 / originalWidth,
                    110.0 / originalHeight
            );

            int scaledWidth = (int) (originalWidth * scale);
            int scaledHeight = (int) (originalHeight * scale);

            Image scaledImage = preview.getScaledInstance(
                    scaledWidth,
                    scaledHeight,
                    Image.SCALE_SMOOTH
            );


            imageButton.setIcon(new ImageIcon(scaledImage));
            imageButton.setPreferredSize(new Dimension(140, 120));

            imageButton.setActionCommand(String.valueOf(i));
            imageButton.addActionListener(this);

            imageButtonGroup.add(imageButton);
            imageButtons.add(imageButton);

            // Photographer name
            JLabel photographer = new JLabel(
                    result.getPhotographerName()
            );

            // Photographer profile link
            JLabel profileLink = new JLabel(
                    "<html><a href=''>" + "View profile" + "</a></html>"
            );

            profileLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            profileLink.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    try {
                        Desktop.getDesktop().browse(
                                new URI(result.getPhotographerProfileUrl())
                        );
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                                SearchForImageDialogView.this,
                                "Unable to open photographer profile."
                        );
                    }
                }
            });
            profileLink.setForeground(Color.BLUE);

            imagePanel.add(imageButton, BorderLayout.CENTER);

            JPanel detailsPanel = new JPanel(new GridLayout(2, 1));
            detailsPanel.add(photographer);
            detailsPanel.add(profileLink);

            imagePanel.add(detailsPanel, BorderLayout.SOUTH);

            resultsPanel.add(imagePanel);
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private void initializeActionListeners() {
        searchButton.addActionListener(this);
        importButton.addActionListener(this);
    }


    @Override
    public void stateChanged() {
        SearchForImageState state = viewModel.getState();

        if (displayedResults != state.getResults()) {
            displayedResults = state.getResults();
            displayResults(displayedResults);
        }

        importButton.setEnabled(state.getSelectedResult() != null);

        if (state.getErrorMessage() != null && !state.getErrorMessage().isEmpty() ) {
            JOptionPane.showMessageDialog(this, state.getErrorMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == searchButton) {
            String query = searchField.getText().trim();

            if (!query.isEmpty()) {
                searchController.execute(query);
            }

        } else if (source == importButton) {
            SearchImageResult selectedResult = viewModel.getState().getSelectedResult();
            if (selectedResult != null) {
                try {
                    importController.execute(selectedResult.getPhotoId(), canvasViewModel.getState().getProjectId());
                    dispose();
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(this, "Unable to import image.");
                }
            }

        } else { // Image thumbnail selected
            String command = e.getActionCommand();
            int index = Integer.parseInt(command);
            SearchForImageState state = viewModel.getState();

            SearchImageResult selectedResult = state.getResults().get(index);
            state.setSelectedResult(selectedResult);
            viewModel.setState(state);

            importButton.setEnabled(true);

        }
    }

    public void setSearchController(SearchForImageController searchController) {
        this.searchController = searchController;
    }

    public void setImportController(ImportImageController importController) {
        this.importController = importController;
    }

}
