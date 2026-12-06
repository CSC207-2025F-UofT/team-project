package view;

import entity.CommentVisibility;
import interface_adapter.comments.CommentsController;
import interface_adapter.comments.CommentsState;
import interface_adapter.comments.CommentsViewModel;
import interface_adapter.comments.PaperDetails;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Predicate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Paper comments and private notes, with distinct saved visibility and author-only editing.
 */
public final class CommentsView extends JPanel {
    private final CommentsViewModel model;
    private final CommentsController controller;
    private final Predicate<String> confirm;
    private final PaperDetails paper;
    private final JComboBox<CommentVisibility> visibility =
            new JComboBox<>(CommentVisibility.values());
    private final JLabel privacy = new JLabel();
    private final DefaultListModel<CommentsState.Entry> rows = new DefaultListModel<>();
    private final JList<CommentsState.Entry> list = new JList<>(rows);
    private final JTextArea editor = new JTextArea(4, 40);
    private final JLabel editing = new JLabel("New comment");
    private final JLabel count = new JLabel("No comments yet.");
    private final JLabel status = new JLabel(" ");
    private final JButton add = new JButton("Add");
    private final JButton save = new JButton("Save changes");
    private final JButton delete = new JButton("Delete");
    private final JButton fresh = new JButton("New");
    private final JButton refresh = new JButton("Refresh");
    private boolean updating;
    private String baseline = "";
    private CommentsState.Entry selected;
    private CommentVisibility currentVisibility = CommentVisibility.PRIVATE;

    /**
     * The confirmation callback lets tests verify cancel/delete without a native dialog.
     */
    public CommentsView(
            CommentsViewModel model,
            CommentsController controller,
            PaperDetails paper,
            Predicate<String> confirm) {
        this.model = model;
        this.controller = controller;
        this.confirm =
                confirm == null
                        ? message ->
                        JOptionPane.showConfirmDialog(
                                this, message, "Paper comments", JOptionPane.YES_NO_OPTION)
                                == JOptionPane.YES_OPTION
                        : confirm;
        this.paper = paper;
        setName("comments.panel");
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(12, 0, 0, 0));
        buildHeader();
        buildList();
        buildEditor();
        bindActions();
        model.addListener(this::stateChanged);
        updatePrivacyDescription();
        updateControls();
        load();
    }

    private void buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Paper comments");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 21f));
        title.setAlignmentX(LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(10));
        JTextArea paperTitle = new JTextArea(paper.getTitle());
        paperTitle.setName("comments.paper");
        paperTitle.getAccessibleContext().setAccessibleName("Paper title");
        JScrollPane titleScroll = wrapPaperText(paperTitle);
        // Measure at the header width so short titles take one line and long titles wrap before packing.
        int headerWidth = 720;
        paperTitle.setSize(headerWidth, Short.MAX_VALUE);
        int titleHeight = Math.min(paperTitle.getPreferredSize().height,
                3 * paperTitle.getFontMetrics(paperTitle.getFont()).getHeight() + paperTitle.getInsets().top
                        + paperTitle.getInsets().bottom);
        titleScroll.setPreferredSize(new Dimension(headerWidth, titleHeight));
        header.add(titleScroll);
        header.add(Box.createVerticalStrut(8));
        JTextArea abstractText = new JTextArea(paper.getAbstractText(), 3, 0);
        abstractText.setName("comments.abstract");
        JScrollPane abstractScroll = wrapPaperText(abstractText);
        abstractScroll.setName("comments.abstractScroll");
        abstractScroll.setPreferredSize(new Dimension(headerWidth, 64));
        abstractScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        abstractScroll.setMinimumSize(new Dimension(0, 64));
        header.add(abstractScroll);
        JPanel mode = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        mode.setAlignmentX(LEFT_ALIGNMENT);
        mode.add(new JLabel("View:  "));
        visibility.setName("comments.visibility");
        visibility.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list, Object value, int index, boolean selected, boolean focus) {
                        super.getListCellRendererComponent(list, value, index, selected, focus);
                        setText(value == CommentVisibility.PRIVATE ? "Private notes" : "Shared comments");
                        return this;
                    }
                });
        mode.add(visibility);
        header.add(mode);
        header.add(Box.createVerticalStrut(8));
        privacy.setAlignmentX(LEFT_ALIGNMENT);
        privacy.setName("comments.privacy");
        privacy.setPreferredSize(new Dimension(720, 24));
        privacy.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        header.add(privacy);
        add(header, BorderLayout.NORTH);
    }

    private JScrollPane wrapPaperText(JTextArea text) {
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setFont(getFont());
        text.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(text, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        return scroll;
    }

    private void buildList() {
        JPanel center = new JPanel(new BorderLayout(0, 5));
        count.setName("comments.count");
        center.add(count, BorderLayout.NORTH);
        list.setName("comments.list");
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellWidth(1);
        list.setFixedCellHeight(82);
        list.setCellRenderer(new CommentRenderer());
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(720, 185));
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private void buildEditor() {
        JPanel bottom = new JPanel(new BorderLayout(0, 7));
        editing.setName("comments.editing");
        bottom.add(editing, BorderLayout.NORTH);
        editor.setName("comments.text");
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        editor.setFont(getFont());
        editor.setBorder(new EmptyBorder(7, 7, 7, 7));
        bottom.add(new JScrollPane(editor), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(0, 6));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton[] actions = {fresh, add, save, delete, refresh};
        String[] names = {"new", "add", "edit", "delete", "refresh"};
        for (int i = 0; i < actions.length; i++) {
            actions[i].setName("comments." + names[i]);
            buttons.add(actions[i]);
        }
        footer.add(buttons, BorderLayout.NORTH);
        status.setName("comments.status");
        status.setPreferredSize(new Dimension(720, 28));
        footer.add(status, BorderLayout.SOUTH);
        bottom.add(footer, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    private void bindActions() {
        visibility.addActionListener(event -> changeContext());
        list.addListSelectionListener(
                event -> {
                    if (event.getValueIsAdjusting() || updating) {
                        return;
                    }
                    CommentsState.Entry next = list.getSelectedValue();
                    if (!discardDraft()) {
                        updating = true;
                        list.setSelectedValue(selected, true);
                        updating = false;
                        return;
                    }
                    select(next);
                });
        fresh.addActionListener(
                event -> {
                    if (discardDraft()) {
                        updating = true;
                        list.clearSelection();
                        updating = false;
                        select(null);
                    }
                });
        refresh.addActionListener(
                event -> {
                    if (discardDraft()) {
                        load();
                    }
                });
        add.addActionListener(
                event -> controller.add(paper.getId(), currentVisibility, editor.getText()));
        save.addActionListener(
                event -> {
                    if (selected != null) {
                        controller.edit(
                                paper.getId(), currentVisibility, selected.getId(), baseline, editor.getText());
                    }
                });
        delete.addActionListener(
                event -> {
                    if (selected != null && confirm.test("Delete this comment? This cannot be undone.")) {
                        controller.delete(paper.getId(), currentVisibility, selected.getId(), baseline);
                    }
                });
    }

    private boolean discardDraft() {
        return baseline.equals(editor.getText())
                || confirm.test("Discard your unsaved comment changes?");
    }

    private void changeContext() {
        if (updating) {
            return;
        }
        if (!discardDraft()) {
            updating = true;
            visibility.setSelectedItem(currentVisibility);
            updating = false;
            return;
        }
        currentVisibility = (CommentVisibility) visibility.getSelectedItem();
        updatePrivacyDescription();
        model.clear();
        load();
    }

    private void updatePrivacyDescription() {
        privacy.setText(
                currentVisibility == CommentVisibility.PRIVATE
                        ? "Only you can see notes in this view."
                        : "All signed-in accounts on this computer can read this view.");
    }

    private void load() {
        controller.view(paper.getId(), currentVisibility);
    }

    private void stateChanged() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        if (model.getError() != null) {
            status.setForeground(new Color(155, 35, 35));
            status.setText(model.getError());
            return;
        }
        CommentsState state = model.getState();
        updating = true;
        rows.clear();
        if (state != null
                && state.getPaperId().equals(paper.getId())
                && state.getVisibility() == currentVisibility) {
            for (CommentsState.Entry entry : state.getEntries()) {
                rows.addElement(entry);
            }
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).getId().equals(state.getSelectedId())) {
                    list.setSelectedIndex(i);
                }
            }
        }
        updating = false;
        select(list.getSelectedValue());
        count.setText(
                rows.isEmpty()
                        ? "No comments in this view yet."
                        : rows.size() + (rows.size() == 1 ? " comment" : " comments"));
        status.setForeground(new Color(35, 100, 55));
        status.setText(state == null || state.getMessage().isEmpty() ? " " : state.getMessage());
    }

    private void select(CommentsState.Entry entry) {
        selected = entry;
        baseline = entry == null ? "" : entry.getText();
        editor.setText(baseline);
        editor.setCaretPosition(0);
        editing.setText(
                entry == null
                        ? "New comment (up to 2000 characters)"
                        : entry.isEditable()
                        ? "Editing your comment"
                        : "Comment by " + entry.getAuthor() + " (read only)");
        updateControls();
    }

    private void updateControls() {
        boolean available = model.getState() != null;
        visibility.setEnabled(available);
        list.setEnabled(available);
        editor.setEditable(available && (selected == null || selected.isEditable()));
        add.setEnabled(available && selected == null);
        save.setEnabled(available && selected != null && selected.isEditable());
        delete.setEnabled(save.isEnabled());
        fresh.setEnabled(available);
        refresh.setEnabled(true);
    }

    private static final class CommentRenderer implements ListCellRenderer<CommentsState.Entry> {
        private final JTextArea textArea = new JTextArea();

        @Override
        public Component getListCellRendererComponent(
                JList<? extends CommentsState.Entry> list,
                CommentsState.Entry entry,
                int index,
                boolean selected,
                boolean focus) {
            textArea.setBorder(new EmptyBorder(9, 10, 9, 10));
            // Keep the exact size: deriveFont(Font.PLAIN) would round a zoomed 19.5 pt font to 20 pt.
            textArea.setFont(list.getFont().deriveFont(Font.PLAIN, list.getFont().getSize2D()));
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setEditable(false);
            textArea.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            textArea.setForeground(selected ? list.getSelectionForeground() : list.getForeground());
            textArea.setText(entry.getRowText());
            return textArea;
        }
    }
}
