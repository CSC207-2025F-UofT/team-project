package view;

import interface_adapter.gene.GeneController;
import interface_adapter.gene.GeneInteractionController;
import interface_adapter.gene.GeneInteractionState;
import interface_adapter.gene.GeneInteractionViewModel;
import interface_adapter.gene.GeneState;
import interface_adapter.gene.GeneViewModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import use_case.gene.GeneInteractionOutputData.InteractionInfo;
import use_case.gene.GeneOutputData.GeneInfo;

public class GeneManagementView extends JPanel
        implements PropertyChangeListener {

    private final GeneController geneController;
    private final GeneInteractionController interactionController;

    private final GeneViewModel geneViewModel;
    private final GeneInteractionViewModel interactionViewModel;

    private final DefaultListModel<String> geneListModel =
            new DefaultListModel<>();

    private final DefaultListModel<String> interactionListModel =
            new DefaultListModel<>();

    private final JList<String> geneList =
            new JList<>(geneListModel);

    private final JList<String> interactionList =
            new JList<>(interactionListModel);

    private final JTextField searchField = new JTextField();

    private final JLabel geneStatus = new JLabel(" ");
    private final JLabel interactionStatus = new JLabel(" ");

    private List<GeneInfo> allGenes = List.of();

    public GeneManagementView(
            GeneController geneController,
            GeneInteractionController interactionController,
            GeneViewModel geneViewModel,
            GeneInteractionViewModel interactionViewModel) {

        this.geneController = geneController;
        this.interactionController = interactionController;
        this.geneViewModel = geneViewModel;
        this.interactionViewModel = interactionViewModel;

        setLayout(new GridLayout(1, 2, 12, 0));

        geneList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        interactionList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        add(createGenePanel());
        add(createInteractionPanel());

        geneViewModel.addPropertyChangeListener(this);
        interactionViewModel.addPropertyChangeListener(this);
    }

    // ==================== Gene Panel ====================

    private JPanel createGenePanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder("Genes"));

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        JPanel searchPanel = new JPanel(new BorderLayout());

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel buttons = new JPanel();

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(showAllButton);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(buttons, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);

        panel.add(new JScrollPane(geneList),
                BorderLayout.CENTER);

        panel.add(geneStatus, BorderLayout.SOUTH);

        searchButton.addActionListener(e ->
                geneController.searchGene(searchField.getText()));

        searchField.addActionListener(e ->
                geneController.searchGene(searchField.getText()));

        showAllButton.addActionListener(e -> {
            searchField.setText("");
            geneController.getAllGenes();
        });

        addButton.addActionListener(e ->
                showGeneDialog(null));

        editButton.addActionListener(e -> {

            GeneInfo selected = getSelectedGene();

            if (selected != null) {
                showGeneDialog(selected);
            }
        });

        deleteButton.addActionListener(e ->
                deleteSelectedGene());

        return panel;
    }

    // ==================== Gene Dialog ====================

    private void showGeneDialog(GeneInfo existingGene) {

        JTextField nameField = new JTextField();

        JTextField orthologField = new JTextField();

        if (existingGene != null) {

            nameField.setText(existingGene.getName());

            orthologField.setText(String.join(
                    ", ", existingGene.getOrthologNames()));
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));

        form.add(new JLabel("Gene Name:"));
        form.add(nameField);

        form.add(new JLabel("Orthologs (comma-separated):"));
        form.add(orthologField);

        String title;

        if (existingGene == null) {
            title = "Add Gene";
        } else {
            title = "Edit Gene";
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                title,
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText();

        Set<String> orthologs =
                parseOrthologs(orthologField.getText());

        if (existingGene == null) {

            geneController.addGene(name, orthologs);

        } else {

            geneController.editGene(
                    existingGene.getId(),
                    name,
                    orthologs);
        }
    }

    private Set<String> parseOrthologs(String text) {

        Set<String> orthologs = new HashSet<>();

        for (String name : text.split(",")) {

            if (!name.trim().isEmpty()) {
                orthologs.add(name.trim());
            }
        }

        return orthologs;
    }

    private GeneInfo getSelectedGene() {

        int index = geneList.getSelectedIndex();

        if (index == -1) {

            JOptionPane.showMessageDialog(
                    this, "Please select a gene.");

            return null;
        }

        return geneViewModel.getState()
                .getGenes().get(index);
    }

    private void deleteSelectedGene() {

        GeneInfo selected = getSelectedGene();

        if (selected == null) {
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                "Delete " + selected.getName() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            geneController.deleteGene(selected.getId());
        }
    }

    // ================= Interaction Panel =================

    private JPanel createInteractionPanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Gene Interactions"));

        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        JPanel buttons = new JPanel();

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        panel.add(buttons, BorderLayout.NORTH);

        panel.add(new JScrollPane(interactionList),
                BorderLayout.CENTER);

        panel.add(interactionStatus, BorderLayout.SOUTH);

        addButton.addActionListener(e ->
                showAddInteractionDialog());

        editButton.addActionListener(e ->
                showEditInteractionDialog());

        deleteButton.addActionListener(e ->
                deleteSelectedInteraction());

        return panel;
    }

    // =============== Add Interaction Dialog ===============

    private void showAddInteractionDialog() {

        if (allGenes.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Please create a gene first.");

            return;
        }

        List<GeneInfo> availableGenes = allGenes;

        String[] geneNames = new String[availableGenes.size()];

        for (int i = 0; i < availableGenes.size(); i++) {
            geneNames[i] = availableGenes.get(i).getName();
        }

        JComboBox<String> leftSelector =
                new JComboBox<>(geneNames);

        JComboBox<String> rightSelector =
                new JComboBox<>(geneNames);

        String[] types = {
                "ACTIVATES",
                "INHIBITS",
                "BINDS",
                "CUSTOM"
        };

        JComboBox<String> typeSelector =
                new JComboBox<>(types);

        JTextField customNameField = new JTextField();
        JTextField descriptionField = new JTextField();

        JCheckBox directedBox =
                new JCheckBox("Directed", true);

        customNameField.setEnabled(false);

        typeSelector.addActionListener(e -> {

            String type =
                    (String) typeSelector.getSelectedItem();

            customNameField.setEnabled(
                    "CUSTOM".equals(type));

            directedBox.setSelected(
                    !"BINDS".equals(type));
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));

        form.add(new JLabel("Left Gene:"));
        form.add(leftSelector);

        form.add(new JLabel("Right Gene:"));
        form.add(rightSelector);

        form.add(new JLabel("Relationship Type:"));
        form.add(typeSelector);

        form.add(new JLabel("Custom Name:"));
        form.add(customNameField);

        form.add(new JLabel("Direction:"));
        form.add(directedBox);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add Interaction",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        GeneInfo left = availableGenes.get(
                leftSelector.getSelectedIndex());

        GeneInfo right = availableGenes.get(
                rightSelector.getSelectedIndex());

        interactionController.addInteraction(
                left.getId(),
                right.getId(),
                (String) typeSelector.getSelectedItem(),
                customNameField.getText(),
                directedBox.isSelected(),
                descriptionField.getText());
    }

    // =============== Edit Interaction Dialog ===============

    private void showEditInteractionDialog() {

        InteractionInfo selected = getSelectedInteraction();

        if (selected == null) {
            return;
        }

        JTextField nameField = new JTextField(
                selected.getRelationshipName());

        JCheckBox directedBox = new JCheckBox(
                "Directed", selected.isDirected());

        JTextField descriptionField = new JTextField(
                selected.getDescription());

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));

        form.add(new JLabel("Relationship Name:"));
        form.add(nameField);

        form.add(new JLabel("Direction:"));
        form.add(directedBox);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Edit Interaction",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {

            interactionController.editInteraction(
                    selected.getId(),
                    nameField.getText(),
                    directedBox.isSelected(),
                    descriptionField.getText());
        }
    }

    private InteractionInfo getSelectedInteraction() {

        int index = interactionList.getSelectedIndex();

        if (index == -1) {

            JOptionPane.showMessageDialog(
                    this, "Please select an interaction.");

            return null;
        }

        return interactionViewModel.getState()
                .getInteractions().get(index);
    }

    private void deleteSelectedInteraction() {

        InteractionInfo selected = getSelectedInteraction();

        if (selected == null) {
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                "Delete this interaction?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {

            interactionController.deleteInteraction(
                    selected.getId());
        }
    }

    // ==================== UI Updates ====================

    private void updateGenePanel() {

        GeneState state = geneViewModel.getState();

        geneListModel.clear();

        for (GeneInfo gene : state.getGenes()) {

            String orthologs = String.join(
                    ", ", gene.getOrthologNames());

            geneListModel.addElement(
                    gene.getName() + " | " + orthologs);
        }

        if (!state.getErrorMessage().isEmpty()) {
            geneStatus.setText(state.getErrorMessage());

            JOptionPane.showMessageDialog(
                    this,
                    state.getErrorMessage(),
                    "Operation Failed",
                    JOptionPane.ERROR_MESSAGE);
        } else {
            geneStatus.setText(state.getMessage());
        }
    }

    private void updateInteractionPanel() {

        GeneInteractionState state =
                interactionViewModel.getState();

        interactionListModel.clear();

        for (InteractionInfo interaction :
                state.getInteractions()) {

            String direction;

            if (interaction.isDirected()) {
                direction = " -> ";
            } else {
                direction = " -- ";
            }

            interactionListModel.addElement(
                    interaction.getLeftGeneName()
                            + direction
                            + interaction.getRightGeneName()
                            + " | "
                            + interaction.getRelationshipName());
        }

        if (!state.getErrorMessage().isEmpty()) {

            interactionStatus.setText(
                    state.getErrorMessage());

        } else {

            interactionStatus.setText(state.getMessage());
        }
    }

    // ================= Observer Pattern =================

    @Override
    public void propertyChange(PropertyChangeEvent event) {

        if (event.getSource() == geneViewModel) {

            if (GeneViewModel.STATE_PROPERTY.equals(
                    event.getPropertyName())) {

                updateGenePanel();

            } else if (GeneViewModel.GENE_DATA_CHANGED.equals(
                    event.getPropertyName())) {

                allGenes = geneViewModel.getState().getGenes();

                searchField.setText("");

                interactionController.getAllInteractions();
            }

        } else if (event.getSource() == interactionViewModel) {

            if (GeneInteractionViewModel.STATE_PROPERTY.equals(
                    event.getPropertyName())) {

                updateInteractionPanel();
            }
        }
    }

    public void refreshData() {

        searchField.setText("");

        geneController.getAllGenes();

        allGenes = geneViewModel.getState().getGenes();

        interactionController.getAllInteractions();
    }

    public void detachListeners() {

        geneViewModel.removePropertyChangeListener(this);

        interactionViewModel.removePropertyChangeListener(this);
    }
}