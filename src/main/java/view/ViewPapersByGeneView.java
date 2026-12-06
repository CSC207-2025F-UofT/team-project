package view;

import interface_adapter.view_papers_by_gene.ViewPapersByGeneController;
import interface_adapter.view_papers_by_gene.ViewPapersByGeneViewModel;
import interface_adapter.view_papers_by_gene.ViewPapersByGeneViewModelListener;
import java.awt.BorderLayout;
import java.util.function.Consumer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * Search panel embedded in the right half of My Library.
 */
public class ViewPapersByGeneView extends JPanel implements ViewPapersByGeneViewModelListener {
    private final ViewPapersByGeneViewModel model;
    private final JTextField geneName = new JTextField(16);
    private final JButton search = new JButton("Search");
    private final DefaultListModel<String> papers = new DefaultListModel<>();
    private final JList<String> results = new JList<>(papers);
    private final JLabel message = new JLabel();
    private ViewPapersByGeneController controller;
    private boolean searched;
    private Consumer<String> selectionListener = url -> {
    };

    public ViewPapersByGeneView(ViewPapersByGeneViewModel model) {
        super(new BorderLayout(8, 8));
        this.model = model;
        model.addListener(this);
        final JPanel header = new JPanel(new BorderLayout(8, 8));
        header.add(new JLabel("Gene name:"), BorderLayout.WEST);
        header.add(geneName, BorderLayout.CENTER);
        header.add(search, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(results), BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        search.setEnabled(false);
        search.addActionListener(event -> search());
        geneName.addActionListener(event -> search());
        results.addListSelectionListener(event -> selectionListener.accept(results.getSelectedValue()));
        stateChanged();
    }

    public void setController(ViewPapersByGeneController controller) {
        this.controller = controller;
        search.setEnabled(true);
    }

    private void search() {
        if (controller != null) {
            searched = true;
            controller.execute(geneName.getText());
        }
    }

    public void refreshResults() {
        if (searched) {
            search();
        }
    }

    public void setSelectionListener(Consumer<String> listener) {
        selectionListener = listener;
    }

    public String getSelectedUrl() {
        return results.getSelectedValue();
    }

    public void clearSelection() {
        results.clearSelection();
    }

    @Override
    public void stateChanged() {
        final String selected = results.getSelectedValue();
        papers.clear();
        model.getState().getSavedUrls().forEach(papers::addElement);
        if (selected != null && model.getState().getSavedUrls().contains(selected)) {
            results.setSelectedValue(selected, true);
        }
        message.setText(model.getState().getMessage());
    }
}
