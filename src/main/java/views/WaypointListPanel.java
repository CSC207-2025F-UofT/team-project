package views;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.BiConsumer;

// The ordered list of main waypoints beside the map; dragging a row reorders the route.
// Below it: error messages, the save message and the "Save route" button.
class WaypointListPanel extends JPanel {

    private final DefaultListModel<String> rows = new DefaultListModel<>();
    private final JList<String> list = new JList<>(rows);
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel saveStatusLabel = new JLabel(" ");
    private int draggedRow = -1;

    // onMove is called with (fromIndex, toIndex) each time the dragged row passes over another row;
    // onSave when the "Save route" button is pressed.
    WaypointListPanel(BiConsumer<Integer, Integer> onMove, Runnable onSave) {
        super(new BorderLayout());

        final MouseAdapter dragToReorder = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                draggedRow = list.locationToIndex(e.getPoint());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                final int rowUnderMouse = list.locationToIndex(e.getPoint());
                if (draggedRow >= 0 && rowUnderMouse >= 0 && rowUnderMouse != draggedRow) {
                    onMove.accept(draggedRow, rowUnderMouse);
                    draggedRow = rowUnderMouse;
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedRow = -1;
            }
        };
        list.addMouseListener(dragToReorder);
        list.addMouseMotionListener(dragToReorder);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        errorLabel.setForeground(Color.RED);

        final JButton saveButton = new JButton("Save route");
        saveButton.addActionListener(e -> onSave.run());
        final JPanel bottom = new JPanel(new GridLayout(0, 1));
        bottom.add(errorLabel);
        bottom.add(saveStatusLabel);
        bottom.add(saveButton);

        add(new JLabel(" Route plan (drag to reorder)"), BorderLayout.NORTH);
        add(new JScrollPane(list), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(260, 0));
    }

    void display(List<String> labels, String error, String saveStatus) {
        rows.clear();
        labels.forEach(rows::addElement);
        if (draggedRow >= 0) {
            list.setSelectedIndex(draggedRow);
        }
        errorLabel.setText(error == null ? " " : error);
        saveStatusLabel.setText(saveStatus == null ? " " : saveStatus);
    }
}
