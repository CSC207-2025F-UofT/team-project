package view;

import javax.swing.*;
import java.util.ArrayList;

public class TutorProfilePanel extends JPanel {
    private final JLabel nameLabel = new JLabel();
    private final JLabel programLabel = new JLabel();
    private final JLabel yearLabel = new JLabel();
    private final JLabel priceLabel = new JLabel();
    private final JLabel coursesLabel = new JLabel();
    private final JTextArea descriptionArea = new JTextArea(10, 10);
    private final JLabel contactLabel = new JLabel();

    public TutorProfilePanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        add(nameLabel);
        add(programLabel);
        add(yearLabel);
        add(priceLabel);
        add(coursesLabel);
        add(new JLabel("Description:"));
        add(new JScrollPane(descriptionArea));
        add(contactLabel);
    }

    public void showProfile(String name, ArrayList<String> program, int year, int price,
                            ArrayList<String> courses, String description, String contact) {
        nameLabel.setText("Name: " + name);
        programLabel.setText("Program: " + String.join(", ", program));
        yearLabel.setText("Year: " + year);
        priceLabel.setText("Charge/Hour: $" + price + " CAD");
        coursesLabel.setText("Courses: " + String.join(", ", courses));
        descriptionArea.setText(description);
        contactLabel.setText("Contact: " + contact);
    }
}