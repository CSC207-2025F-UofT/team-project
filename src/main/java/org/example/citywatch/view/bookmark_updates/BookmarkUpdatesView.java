package org.example.citywatch.view.bookmark_updates;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListCellRenderer;
import javax.swing.SwingWorker;

import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.interface_adapter.bookmark_updates.BookmarkUpdatesController;
import org.example.citywatch.interface_adapter.bookmark_updates.BookmarkUpdatesViewModel;
import org.example.citywatch.interface_adapter.bookmark_updates.BookmarkUpdatesViewModel.Report;
import org.example.citywatch.interface_adapter.bookmark_updates.BookmarkUpdatesViewModel.UpdateItem;

public class BookmarkUpdatesView extends JPanel {
    static final String PROMPT = "Select a bookmark and click Open to see its updates.";
    private static final Color UNREAD_BACKGROUND = new Color(255, 248, 220);

    private final BookmarkUpdatesController controller;
    private final BookmarkUpdatesViewModel viewModel;

    private final JLabel titleLabel = safeLabel(PROMPT);
    private final JLabel listingLabel = safeLabel(" ");
    private final JTextArea detailsArea = readOnlyArea(4);
    private final JLabel summaryLabel = safeLabel(" ");

    private final DefaultListModel<UpdateItem> listModel = new DefaultListModel<>();
    private final JList<UpdateItem> updates = new JList<>(listModel);

    private final JButton markReviewedButton = new JButton("Mark as reviewed");
    private final JLabel messageLabel = safeLabel(" ");
    private final JTextArea errorArea = readOnlyArea(2);

    private boolean busy;

    public BookmarkUpdatesView(BookmarkUpdatesController controller, BookmarkUpdatesViewModel viewModel) {
        super(new BorderLayout(8, 8));
        this.controller = Objects.requireNonNull(controller);
        this.viewModel = Objects.requireNonNull(viewModel);

        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setPreferredSize(new Dimension(500, 400));

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 15f));
        listingLabel.setForeground(new Color(160, 90, 0));

        //top: title, listing label, details, unread summary, stacked vertically
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        for (JComponent part : new JComponent[] {titleLabel, listingLabel, detailsArea, summaryLabel}) {
            part.setAlignmentX(Component.LEFT_ALIGNMENT);
            header.add(part);
        }
        add(header, BorderLayout.NORTH);

        //middle: the update history
        updates.setCellRenderer(new UpdateRenderer());
        add(new JScrollPane(updates), BorderLayout.CENTER);

        //bottom: button, confirmation message, errors
        errorArea.setForeground(new Color(160, 0, 0));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.add(markReviewedButton);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(messageLabel, BorderLayout.CENTER);
        bottom.add(errorArea, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        //send the newest update on screen, so updates that arrive later stay unread
        markReviewedButton.addActionListener(event ->
                viewModel.getReport().ifPresent(report ->
                        report.newestUpdateId.ifPresent(updateId ->
                                runAsync(() -> controller.markReviewed(
                                        report.source, report.sourceRecordId, updateId)))));

        viewModel.addPropertyChangeListener(event -> {
            if (BookmarkUpdatesViewModel.UPDATES_PROPERTY.equals(event.getPropertyName())) {
                viewModel.getReport().ifPresent(this::render);
            }
            errorArea.setText(viewModel.getError());
            updateControls();
        });

        updateControls();
    }

    /**
     * Shows a bookmark's details and update history. Called when the user opens a bookmark.
     */
    public void open(IncidentSource source, String sourceRecordId) {
        runAsync(() -> controller.open(source, sourceRecordId));
    }

    /**
     * Re-opens the bookmark currently shown, e.g. after a refresh. Does nothing if none is open.
     */
    public void reload() {
        viewModel.getReport().ifPresent(report -> open(report.source, report.sourceRecordId));
    }

    //HELPERS

    private void render(Report report) {
        titleLabel.setText(report.title);
        listingLabel.setText(report.listingText.isEmpty() ? " " : report.listingText);
        detailsArea.setText(String.join("\n", report.detailLines));
        summaryLabel.setText(report.summaryText);
        messageLabel.setText(report.message.isEmpty() ? " " : report.message);
        listModel.clear();
        for (UpdateItem item : report.updates) {
            listModel.addElement(item);
        }
    }

    private void updateControls() {
        boolean canReview = viewModel.getReport().map(report -> report.hasUnread).orElse(false);
        markReviewedButton.setEnabled(!busy && canReview);
    }

    /**
     * Runs a controller call off the Swing thread; ignores the call if one is already running.
     */
    private void runAsync(Runnable action) {
        if (busy) {
            return;
        }
        busy = true;
        updateControls();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                action.run();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    viewModel.showError("Operation interrupted. Please retry.");
                } catch (ExecutionException exception) {
                    viewModel.showError("Unexpected failure. Please retry: "
                            + exception.getCause().getMessage());
                } finally {
                    busy = false;
                    updateControls();
                }
            }
        }.execute();
    }

    /**
     * A label that never interprets its text as HTML, since report text comes from outside feeds.
     */
    private static JLabel safeLabel(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty("html.disable", Boolean.TRUE);
        return label;
    }

    private static JTextArea readOnlyArea(int rows) {
        JTextArea area = new JTextArea(rows, 40);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    /**
     * Draws one update as a heading plus one line per changed field; unread updates are highlighted.
     */
    private static final class UpdateRenderer extends JTextArea implements ListCellRenderer<UpdateItem> {
        UpdateRenderer() {
            setEditable(false);
            setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends UpdateItem> list, UpdateItem item,
                                                      int index, boolean selected, boolean focused) {
            StringBuilder text = new StringBuilder();
            if (item.unread) {
                text.append("NEW  ");
            }
            text.append(item.kindText).append("  |  ").append(item.observedAtText);
            for (String line : item.changeLines) {
                text.append("\n    ").append(line);
            }
            setText(text.toString());
            setFont(list.getFont().deriveFont(item.unread ? Font.BOLD : Font.PLAIN));
            setBackground(item.unread ? UNREAD_BACKGROUND : list.getBackground());
            setForeground(list.getForeground());
            return this;
        }
    }
}
