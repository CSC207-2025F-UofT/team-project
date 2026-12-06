package view;

import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.remove_paper.RemovePaperViewModelListener;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * The View for removing a saved paper from the personal library.
 */
public class RemovePaperView extends JPanel implements RemovePaperViewModelListener {
    private final DefaultListModel<String> papers = new DefaultListModel<>();
    private final JList<String> paperList = new JList<>(papers);
    private RemovePaperController controller;
    private final RemovePaperViewModel viewModel;
    private final Supplier<List<String>> loadSavedUrls;

    public RemovePaperView(RemovePaperViewModel viewModel,
                           Supplier<List<String>> loadSavedUrls) {
        this.viewModel = viewModel;
        this.loadSavedUrls = loadSavedUrls;
        viewModel.addListener(this);
        setLayout(new BorderLayout());
        add(new JScrollPane(paperList), BorderLayout.CENTER);
        refreshPapers();
        paperList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2) {
                    requestRemoval(event);
                }
            }
        });
    }

    private void requestRemoval(MouseEvent event) {
        int row = paperList.locationToIndex(event.getPoint());
        if (row < 0 || !paperList.getCellBounds(row, row).contains(event.getPoint())) {
            return;
        }

        String url = papers.getElementAt(row);
        if (!controller.canRemove(url)) {
            refreshPapers();
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Remove this paper from your library?\n" + url,
                "Remove Paper", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            controller.execute(url);

        }
    }

    public void setRemovePaperController(RemovePaperController controller) {
        this.controller = controller;
    }

    @Override
    public void stateChanged() {
        refreshPapers();
        JOptionPane.showMessageDialog(this, viewModel.getState().getMessage());
    }

    public void refreshPapers() {
        papers.clear();
        loadSavedUrls.get().forEach(papers::addElement);
    }
}
