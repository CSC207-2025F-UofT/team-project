package View;

import interface_adapter.MasterViewManager;

import javax.swing.*;
import java.awt.*;

public class RoutineAddExerciseView extends JPanel {

    public RoutineAddExerciseView(
            MasterViewManager masterViewManager) {

        setLayout(new BorderLayout(0, 20));

        setBorder(BorderFactory.createEmptyBorder(
                24, 24, 24, 24
        ));

        setBackground(new Color(248, 248, 248));

        JLabel heading = new JLabel("Routine Editor");
        heading.setFont(
                heading.getFont().deriveFont(Font.BOLD, 28f)
        );

        JLabel placeholder = new JLabel(
                "Routine successfully created!",
                SwingConstants.CENTER
        );

        JButton backButton = new JButton("Back to Routines");

        backButton.setPreferredSize(new Dimension(200, 48));
        backButton.setBackground(new Color(252, 82, 0));
        backButton.setForeground(Color.WHITE);

        backButton.addActionListener(event -> {
            masterViewManager.setState(RoutineAccessView.VIEW_NAME);
            masterViewManager.notifyViewChanged();
        });

        add(heading, BorderLayout.NORTH);
        add(placeholder, BorderLayout.CENTER);
        add(backButton, BorderLayout.SOUTH);
    }
}
