package frameworks_and_drivers.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import entities.EventCategory;
import interface_adapters.calendar.CalendarController;
import interface_adapters.calendar.CalendarState;
import interface_adapters.calendar.CalendarViewModel;
import interface_adapters.calendar.CalendarViewModelListener;
import interface_adapters.calendar.CourseDisplay;
import interface_adapters.calendar.EventDisplay;
import use_cases.common.EventFields;

/** Swing workspace showing the month grid and event table from the same calendar state. */
public final class CalendarWorkspaceView extends JPanel implements CalendarViewModelListener {
    private static final String ALL_CATEGORIES = "All categories";
    private static final String PERSONAL_ID = "ID-Personal";

    private final CalendarViewModel viewModel;
    private final CalendarController controller;
    private final CalendarView calendarView;
    private final JPanel courseFilters = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JComboBox<Object> categoryFilter = new JComboBox<>();
    private final JTextField searchField = new JTextField(18);
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Event", "Date", "Course", "Categories", "Grade"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable eventTable = new JTable(tableModel);
    private final Set<String> visibleCourseIds = new LinkedHashSet<>();
    private String selectedDate;

    /**
     * Creates the calendar/table workspace.
     *
     * @param viewModel shared display state
     * @param controller event use-case controller
     */
    public CalendarWorkspaceView(CalendarViewModel viewModel, CalendarController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.calendarView = new CalendarView(viewModel);
        this.selectedDate = java.time.LocalDate.now().toString();
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildToolbar(), BorderLayout.NORTH);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventTable.setRowHeight(24);
        eventTable.setAutoCreateRowSorter(true);
        final JSplitPane content = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(calendarView.getGrid()), new JScrollPane(eventTable));
        content.setResizeWeight(0.52);
        add(content, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        categoryFilter.addActionListener(event -> applyFilter());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent event) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent event) { applyFilter(); }
        });
        calendarView.setDateActions(date -> {
            selectedDate = date;
            showEventDialog(null);
        }, this::deleteFirstEventOnDate);
        viewModel.addListener(this);
        controller.load();
    }

    private JPanel buildToolbar() {
        final JPanel toolbar = new JPanel(new BorderLayout(6, 6));
        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        final JButton add = new JButton("Add event");
        add.addActionListener(event -> showEventDialog(null));
        final JButton edit = new JButton("Edit selected");
        edit.addActionListener(event -> editSelectedEvent());
        final JButton delete = new JButton("Delete selected");
        delete.addActionListener(event -> deleteSelectedEvent());
        eventTable.getSelectionModel().addListSelectionListener(event -> {
            final boolean selected = eventTable.getSelectedRow() >= 0;
            edit.setEnabled(selected);
            delete.setEnabled(selected);
        });
        edit.setEnabled(false);
        delete.setEnabled(false);
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(new JLabel("Category:"));
        categoryFilter.addItem(ALL_CATEGORIES);
        for (EventCategory category : EventCategory.values()) {
            categoryFilter.addItem(category);
        }
        actions.add(categoryFilter);
        actions.add(new JLabel("Search:"));
        actions.add(searchField);
        toolbar.add(actions, BorderLayout.NORTH);
        toolbar.add(courseFilters, BorderLayout.SOUTH);
        return toolbar;
    }

    @Override
    public void calendarChanged() {
        final CalendarState state = viewModel.getState();
        ensureCourseFilters(state.getCourses());
        tableModel.setRowCount(0);
        for (EventDisplay event : state.getEvents()) {
            tableModel.addRow(new Object[]{event.name(), event.date(), event.courseCode(),
                    String.join(", ", event.categories()), event.gradeSummary()});
        }
        calendarView.refreshEvents();
        status.setText(state.getError() != null ? state.getError()
                : state.getMessage().isBlank() ? "Showing " + state.getEvents().size() + " of "
                + state.getTotalEventCount() + " events" : state.getMessage());
        if (state.getError() != null) {
            status.setToolTipText(state.getError());
        } else {
            status.setToolTipText(null);
        }
    }

    private void ensureCourseFilters(List<CourseDisplay> courses) {
        final Set<String> knownIds = new LinkedHashSet<>();
        knownIds.add(PERSONAL_ID);
        courses.forEach(course -> knownIds.add(course.id()));
        if (visibleCourseIds.isEmpty()) {
            visibleCourseIds.addAll(knownIds);
        } else {
            visibleCourseIds.retainAll(knownIds);
            visibleCourseIds.addAll(knownIds);
        }
        courseFilters.removeAll();
        courseFilters.add(new JLabel("Courses:"));
        addCourseCheckbox(PERSONAL_ID, "Personal");
        for (CourseDisplay course : courses) {
            addCourseCheckbox(course.id(), course.code());
        }
        courseFilters.revalidate();
        courseFilters.repaint();
    }

    private void addCourseCheckbox(String courseId, String label) {
        final JCheckBox checkBox = new JCheckBox(label, visibleCourseIds.contains(courseId));
        checkBox.addActionListener(event -> {
            if (checkBox.isSelected()) {
                visibleCourseIds.add(courseId);
            } else {
                visibleCourseIds.remove(courseId);
            }
            applyFilter();
        });
        courseFilters.add(checkBox);
    }

    private void applyFilter() {
        if (categoryFilter.getSelectedItem() == null) {
            return;
        }
        final Object selected = categoryFilter.getSelectedItem();
        final EventCategory category = selected instanceof EventCategory value ? value : null;
        controller.filter(Set.copyOf(visibleCourseIds), category, searchField.getText());
    }

    private void editSelectedEvent() {
        final int viewRow = eventTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        final int modelRow = eventTable.convertRowIndexToModel(viewRow);
        if (modelRow < viewModel.getState().getEvents().size()) {
            final EventDisplay event = viewModel.getState().getEvents().get(modelRow);
            showEventDialog(event);
        }
    }

    private void deleteSelectedEvent() {
        final EventDisplay selected = selectedEvent();
        if (selected == null) {
            return;
        }
        final int choice = JOptionPane.showConfirmDialog(this,
                "Delete “" + selected.name() + "”?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            controller.delete(selected.id());
        }
    }

    private EventDisplay selectedEvent() {
        final int viewRow = eventTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        final int modelRow = eventTable.convertRowIndexToModel(viewRow);
        return modelRow < viewModel.getState().getEvents().size()
                ? viewModel.getState().getEvents().get(modelRow) : null;
    }

    private void deleteFirstEventOnDate(String date) {
        final EventDisplay event = viewModel.getState().getEvents().stream()
                .filter(candidate -> candidate.date().equals(date)).findFirst().orElse(null);
        if (event != null && JOptionPane.showConfirmDialog(this,
                "Delete “" + event.name() + "”?", "Confirm delete", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {
            controller.delete(event.id());
        }
    }

    private void showEventDialog(EventDisplay existing) {
        final JTextField name = new JTextField(existing == null ? "" : existing.name(), 24);
        final JTextField date = new JTextField(existing == null ? selectedDate : existing.date(), 12);
        final JComboBox<CourseChoice> course = new JComboBox<>();
        course.addItem(new CourseChoice(PERSONAL_ID, "Personal"));
        for (CourseDisplay item : viewModel.getState().getCourses()) {
            course.addItem(new CourseChoice(item.id(), item.code()));
        }
        if (existing != null) {
            selectCourse(course, existing.courseId());
        }
        final JCheckBox graded = new JCheckBox("Graded assessment", existing != null && existing.graded());
        final JCheckBox completed = new JCheckBox("Completed", existing != null && existing.completed());
        final JTextField weight = new JTextField(existing != null && existing.weight() != null
                ? existing.weight().toString() : "", 6);
        final JTextField total = new JTextField(existing != null && existing.total() != null
                ? existing.total().toString() : "100", 6);
        final JTextField earned = new JTextField(existing != null && existing.earned() != null
                ? existing.earned().toString() : "", 6);
        final JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Title")); form.add(name);
        form.add(new JLabel("Date (YYYY-MM-DD)")); form.add(date);
        form.add(new JLabel("Course")); form.add(course);
        form.add(new JLabel("")); form.add(graded);
        form.add(new JLabel("")); form.add(completed);
        form.add(new JLabel("Weight (%)")); form.add(weight);
        form.add(new JLabel("Total marks")); form.add(total);
        form.add(new JLabel("Earned marks (blank if unmarked)")); form.add(earned);
        final int choice = JOptionPane.showConfirmDialog(this, form,
                existing == null ? "Add event" : "Edit event", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        final CourseChoice selectedCourse = (CourseChoice) course.getSelectedItem();
        final EventFields fields;
        try {
            fields = new EventFields(name.getText(), date.getText(),
                    selectedCourse == null || PERSONAL_ID.equals(selectedCourse.id()) ? null : selectedCourse.id(),
                    graded.isSelected(), numberOrNull(weight.getText()), numberOrNull(total.getText()),
                    numberOrNull(earned.getText()), completed.isSelected());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid value", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (existing == null) {
            controller.add(fields);
        } else {
            controller.edit(existing.id(), fields);
        }
    }

    private static void selectCourse(JComboBox<CourseChoice> courses, String courseId) {
        for (int i = 0; i < courses.getItemCount(); i++) {
            if (courses.getItemAt(i).id().equals(courseId)) {
                courses.setSelectedIndex(i);
                return;
            }
        }
    }

    private static Double numberOrNull(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid number or leave the field blank.", ex);
        }
    }

    private record CourseChoice(String id, String label) {
        @Override public String toString() { return label; }
    }
}
