package view;

import entity.Paper;
import interface_adapter.save_paper.SavePaperController;
import interface_adapter.save_paper.SavePaperViewModel;
import interface_adapter.save_paper.SavePaperViewModelListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * Displays the returned papers and asks whether to save the double-clicked paper.
 */
public class SavePaperView extends JPanel implements SavePaperViewModelListener {
    private final SavePaperViewModel viewModel;
    private final DefaultListModel<Paper> papers = new DefaultListModel<>();
    private final JList<Paper> paperList = new JList<>(papers);
    private final JLabel messageField = new JLabel();
    private SavePaperController controller;

    public SavePaperView(SavePaperViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setLayout(new BorderLayout());
        add(new JLabel("Related papers — double-click a paper to save it"), BorderLayout.NORTH);
        paperList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean selected, boolean focused) {
                final Paper paper = (Paper) value;
                return super.getListCellRendererComponent(list,
                        paper.getTitle() + " — " + paper.getUrl(), index, selected, focused);
            }
        });
        paperList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2) {
                    requestSave(event);
                }
            }
        });
        add(new JScrollPane(paperList), BorderLayout.CENTER);
        add(messageField, BorderLayout.SOUTH);
        stateChanged();
    }

    private void requestSave(MouseEvent event) {
        final int row = paperList.locationToIndex(event.getPoint());
        if (row < 0 || !paperList.getCellBounds(row, row).contains(event.getPoint())) {
            return;
        }
        final Paper paper = papers.getElementAt(row);
        // Capture this paper before opening the dialog, even if results later refresh.
        if (confirmSave(paper) == JOptionPane.YES_OPTION) {
            controller.execute(paper.getUrl());
        }
    }

    protected int confirmSave(Paper paper) {
        return JOptionPane.showConfirmDialog(this,
                "Save this paper to your library?\n" + paper.getTitle() + "\n" + paper.getUrl(),
                "Save Paper", JOptionPane.YES_NO_OPTION);
    }

    public void setSavePaperController(SavePaperController controller) {
        this.controller = controller;
    }

    @Override
    public void stateChanged() {
        papers.clear();
        viewModel.getState().getPapers().forEach(papers::addElement);
        final String message = viewModel.getState().getMessage();
        messageField.setText(message.isEmpty() && papers.isEmpty()
                ? "No papers to display." : message);
    }
}
