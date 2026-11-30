package view;

import interface_adapter.organize_paper.OrganizePaperController;
import interface_adapter.organize_paper.OrganizePaperState;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import interface_adapter.organize_paper.OrganizePaperViewModelListener;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Select a saved paper, check existing genes, then explicitly add the tags. */
public class OrganizePaperView extends JPanel implements OrganizePaperViewModelListener {
    private final OrganizePaperViewModel viewModel;
    private final DefaultListModel<String> papers = new DefaultListModel<>();
    private final JList<String> paperList = new JList<>(papers);
    private final JPanel genePanel = new JPanel();
    private final Map<String, JCheckBox> geneChoices = new LinkedHashMap<>();
    private final JLabel currentTags = new JLabel("Select a saved paper.");
    private final JLabel message = new JLabel();
    private final JButton addTags = new JButton("Add gene tags");
    private OrganizePaperController controller;

    public OrganizePaperView(OrganizePaperViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setLayout(new BorderLayout(8, 8));
        add(new JLabel("Select a saved paper and one or more existing genes."), BorderLayout.NORTH);
        paperList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        genePanel.setLayout(new BoxLayout(genePanel, BoxLayout.Y_AXIS));
        final JPanel lists = new JPanel(new GridLayout(1, 2, 8, 0));
        lists.add(new JScrollPane(paperList));
        lists.add(new JScrollPane(genePanel));
        add(lists, BorderLayout.CENTER);
        final JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.add(currentTags);
        footer.add(message);
        final JPanel buttons = new JPanel();
        final JButton refresh = new JButton("Refresh");
        buttons.add(addTags);
        buttons.add(refresh);
        footer.add(buttons);
        add(footer, BorderLayout.SOUTH);
        paperList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                geneChoices.values().forEach(choice -> choice.setSelected(false));
                showCurrentTags();
            }
        });
        addTags.addActionListener(event -> addSelectedTags());
        refresh.addActionListener(event -> controller.load());
        stateChanged();
    }

    public void setOrganizePaperController(OrganizePaperController controller) {
        this.controller = controller;
    }

    private void addSelectedTags() {
        final List<String> selectedIds = new ArrayList<>();
        geneChoices.forEach((id, choice) -> {
            if (choice.isSelected()) {
                selectedIds.add(id);
            }
        });
        controller.execute(paperList.getSelectedValue(), selectedIds);
    }

    @Override
    public void stateChanged() {
        final String selectedUrl = paperList.getSelectedValue();
        final OrganizePaperState state = viewModel.getState();
        papers.clear();
        state.getPaperTags().keySet().forEach(papers::addElement);
        geneChoices.clear();
        genePanel.removeAll();
        state.getGeneNames().forEach((id, name) -> {
            final JCheckBox choice = new JCheckBox(name);
            geneChoices.put(id, choice);
            genePanel.add(choice);
        });
        if (geneChoices.isEmpty()) {
            genePanel.add(new JLabel("Add genes to your collection first."));
        }
        paperList.setSelectedValue(selectedUrl, true);
        message.setText(state.getMessage().isEmpty() && papers.isEmpty()
                ? "Save a paper to your library first." : state.getMessage());
        showCurrentTags();
        genePanel.revalidate();
        genePanel.repaint();
    }

    private void showCurrentTags() {
        final String url = paperList.getSelectedValue();
        addTags.setEnabled(url != null && !geneChoices.isEmpty());
        if (url == null) {
            currentTags.setText("Select a saved paper.");
            return;
        }
        final OrganizePaperState state = viewModel.getState();
        final List<String> names = new ArrayList<>();
        for (String id : state.getPaperTags().getOrDefault(url, List.of())) {
            names.add(state.getGeneNames().getOrDefault(id, "Unavailable gene"));
        }
        currentTags.setText("Current tags: " + (names.isEmpty() ? "None" : String.join(", ", names)));
    }
}
