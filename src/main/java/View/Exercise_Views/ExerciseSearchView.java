package View.Exercise_Views;

import interface_adapter.Search_exercise.SearchExerciseController;
import interface_adapter.Search_exercise.SearchExerciseState;
import interface_adapter.Search_exercise.SearchExerciseViewModel;
import interface_adapter.Search_exercise.SearchExerciseViewModelListener;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Reusable name field + autocomplete list. The parent owns form submission. */
public final class ExerciseSearchView extends JPanel implements SearchExerciseViewModelListener {
    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Logger LOGGER = Logger.getLogger(ExerciseSearchView.class.getName());

    private final JTextField searchField;
    private Consumer<String> exerciseSelectedAction = name -> {};
    private final DefaultListModel<String> results = new DefaultListModel<>();
    private final JList<String> resultList = new JList<>(results);
    private final JScrollPane scroll = new JScrollPane(resultList);
    private final JLabel status = new JLabel();
    private final JPanel resultPanel = new JPanel(new BorderLayout(0, 4));
    private final String callerPrefix;
    private SearchExerciseViewModel viewModel;
    private SearchExerciseController controller;
    private long sequence;
    private volatile long session; // changes when the form is dismissed/reset
    private String activeRequest;
    private boolean awaitingResult;
    private boolean silent;

    public ExerciseSearchView(String viewCaller, String label, JTextField searchField) {
        this.searchField = Objects.requireNonNull(searchField);
        callerPrefix = Objects.requireNonNull(viewCaller) + ":" + UUID.randomUUID();
        setLayout(new BorderLayout(0, 4));
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel heading = new JLabel(label);
        heading.setLabelFor(searchField);
        add(heading, BorderLayout.NORTH);
        searchField.putClientProperty("FlatLaf.style", "arc: 12");
        add(searchField, BorderLayout.CENTER);

        resultPanel.setOpaque(false);
        resultPanel.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        status.setFont(status.getFont().deriveFont(11f));
        status.setForeground(new Color(100, 100, 100));
        resultPanel.add(status, BorderLayout.NORTH);
        resultList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultList.setFixedCellHeight(32);
        resultList.setVisibleRowCount(4);
        resultList.getAccessibleContext().setAccessibleName("Exercise search suggestions");
        resultList.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                                                                    int index, boolean selected, boolean focused) {
                JLabel cell = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focused);
                cell.putClientProperty("html.disable", Boolean.TRUE);
                cell.setText(value instanceof String name ? name : "");
                cell.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                cell.setBackground(selected ? new Color(255, 237, 226) : Color.WHITE);
                cell.setForeground(selected ? ACCENT.darker() : new Color(35, 35, 35));
                return cell;
            }
        });
        scroll.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224)));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(32);
        scroll.setPreferredSize(new Dimension(1, 130));
        resultPanel.add(scroll, BorderLayout.CENTER);
        add(resultPanel, BorderLayout.SOUTH);
        resultPanel.setVisible(false);
        scroll.setVisible(false);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { search(); }
            @Override public void removeUpdate(DocumentEvent event) { search(); }
            @Override public void changedUpdate(DocumentEvent event) { search(); }
        });
        resultList.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (!SwingUtilities.isLeftMouseButton(event)) return;
                int index = resultList.locationToIndex(event.getPoint());
                Rectangle bounds = index < 0 ? null : resultList.getCellBounds(index, index);
                if (bounds != null && bounds.contains(event.getPoint())) select(results.get(index));
            }
        });
        resultList.getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "chooseExercise");
        resultList.getActionMap().put("chooseExercise", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                String selected = resultList.getSelectedValue();
                if (selected != null) select(selected);
            }
        });
        searchField.getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "focusSuggestions");
        searchField.getActionMap().put("focusSuggestions", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                if (!results.isEmpty() && resultPanel.isVisible()) {
                    resultList.setSelectedIndex(0);
                    resultList.requestFocusInWindow();
                }
            }
        });
        // CardLayout or ancestor overlays may hide us without explicitly calling close().
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !isShowing()) {
                dismissResults();
            }
        });
    }

    /** Called once by AppBuilder after views and the shared use case exist. */
    public void setSearchExerciseUseCase(SearchExerciseController controller, SearchExerciseViewModel viewModel) {
        Objects.requireNonNull(controller);
        Objects.requireNonNull(viewModel);
        if (this.viewModel != null) {
            if (this.viewModel == viewModel && this.controller == controller) return;
            throw new IllegalStateException("Search use case is already connected.");
        }
        this.controller = controller;
        this.viewModel = viewModel;
        viewModel.addListener(this);
    }

    // BoxLayout can resize this row when suggestions appear or disappear.
    @Override public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private void search() {
        if (silent) return;
        String query = searchField.getText();
        activeRequest = null; awaitingResult = false;
        results.clear(); scroll.setVisible(false);
        if (controller == null || query.isBlank()) {
            resultPanel.setVisible(false); revalidate(); repaint(); return;
        }
        final String request = callerPrefix + ":" + (++sequence);
        final long requestSession = session;
        final SearchExerciseController useCase = controller;
        activeRequest = request; awaitingResult = true;
        showStatus("Searching…", false);
        ExerciseApiWorker.execute(() -> {
            // Don't send queued work belonging to a form that has since closed/reset.
            if (requestSession != session) return;
            try {
                useCase.execute(query, request);
            } catch (RuntimeException exception) {
                LOGGER.log(Level.WARNING, "Exercise search failed", exception);
            } finally {
                // The supplied interactor is synchronous. The presenter queues its
                // publication before this callback when using SwingUtilities::invokeLater.
                SwingUtilities.invokeLater(() -> {
                    if (request.equals(activeRequest) && awaitingResult) {
                        awaitingResult = false;
                        showStatus("Search unavailable. You can still enter a name.", false);
                    }
                });
            }
        });
    }

    @Override public void stateChanged() {
        if (viewModel == null) return;
        SearchExerciseState state = viewModel.getState();
        String request = state.getViewCaller();
        List<String> names = state.getExerciseSearchResults();
        List<String> snapshot = names == null ? List.of() : new java.util.ArrayList<>(names);
        Runnable render = () -> {
            // The same component may have multiple outstanding requests. Match
            // the exact request, not just the name of the parent view.
            if (request == null || !request.equals(activeRequest)) return;
            awaitingResult = false;
            results.clear();
            for (String name : snapshot) {
                if (name != null && !name.isBlank()) results.addElement(name);
            }
            if (results.isEmpty()) {
                showStatus("No matching exercises. You can enter your own.", false);
            } else {
                scroll.setPreferredSize(new Dimension(1, Math.min(4, results.size()) * 32 + 2));
                showStatus("Exercise suggestions", true);
            }
        };
        if (SwingUtilities.isEventDispatchThread()) render.run();
        else SwingUtilities.invokeLater(render);
    }

    private void showStatus(String message, boolean showList) {
        status.setText(message);
        scroll.setVisible(showList);
        resultPanel.setVisible(true);
        revalidate(); repaint();
    }

    /** Optional callback; only fired when the user chooses a suggestion. */
    public void setExerciseSelectedAction(Consumer<String> action) {
        exerciseSelectedAction = Objects.requireNonNull(action);
    }

    private void select(String exerciseName) {
        setSearchTextSilently(exerciseName);
        searchField.requestFocusInWindow();
        searchField.setCaretPosition(searchField.getText().length());
        exerciseSelectedAction.accept(exerciseName);
    }

    /** Used when a parent restores ViewModel state or selects a suggestion. */
    public void setSearchTextSilently(String text) {
        dismissResults();
        silent = true;
        try {
            String value = Objects.toString(text, "");
            if (!value.equals(searchField.getText())) searchField.setText(value);
        } finally { silent = false; }
    }

    /** Cancel presentation of pending searches without changing the typed name. */
    public void dismissResults() {
        session++;
        activeRequest = null; awaitingResult = false;
        results.clear(); scroll.setVisible(false); resultPanel.setVisible(false);
        revalidate(); repaint();
    }
}

