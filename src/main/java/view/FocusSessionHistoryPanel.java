
package view;

import entity.FocusSession;
import use_case.focus.FocusTimerInputBoundary;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FocusSessionHistoryPanel extends JPanel {

    private final FocusTimerInputBoundary service;

    private final DefaultListModel<String> listModel =
            new DefaultListModel<>();

    private final JList<String> sessionList =
            new JList<>(listModel);

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm:ss");

    public FocusSessionHistoryPanel(
            FocusTimerInputBoundary service) {

        this.service = service;

        setLayout(new BorderLayout(5, 5));

        setBorder(BorderFactory.createTitledBorder(
                "Completed Focus Sessions"));

        JScrollPane scrollPane =
                new JScrollPane(sessionList);

        scrollPane.setPreferredSize(
                new Dimension(450, 130));

        add(scrollPane, BorderLayout.CENTER);

        refreshHistory();
    }

    public void refreshHistory() {

        listModel.clear();

        List<FocusSession> sessions =
                service.getSessions();

        if (sessions.isEmpty()) {

            listModel.addElement(
                    "No completed focus sessions yet.");

            return;
        }

        for (int i = sessions.size() - 1; i >= 0; i--) {

            FocusSession session = sessions.get(i);

            int minutes =
                    session.getDurationSeconds() / 60;

            String completedTime =
                    session.getCompletedAt()
                            .format(formatter);

            String record =
                    minutes + " minutes - "
                            + completedTime;

            listModel.addElement(record);
        }
    }
}
