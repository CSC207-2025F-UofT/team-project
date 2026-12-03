package view;

import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** First-use setup delegates name and city operations to the existing controllers. */
public final class WelcomeSetup extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JTextField name = new JTextField(20);
    private final JLabel feedback = new JLabel(" ");
    private final JButton continueButton = new JButton("Enter study room");
    private boolean nameReady;
    private boolean cityReady;
    private String pendingName;

    public WelcomeSetup(boolean needsName, boolean needsCity, CompanionController controller,
            WeatherPanel weather, Runnable finish) {
        super(new BorderLayout(12, 12));
        setBackground(new Color(248, 241, 229));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        nameReady = !needsName;
        cityReady = !needsCity;
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.add(new JLabel("Welcome to your study room"));
        if (needsName) {
            JLabel label = new JLabel("Your name");
            label.setLabelFor(name);
            content.add(label);
            name.setName("welcome-name");
            name.setMaximumSize(new java.awt.Dimension(360, name.getPreferredSize().height));
            content.add(name);
            JButton save = new JButton("Save your name");
            save.setName("welcome-save-name");
            save.addActionListener(event -> {
                pendingName = name.getText().strip();
                controller.setUserName(name.getText());
            });
            content.add(save);
            content.add(feedback);
        }
        if (needsCity) {
            content.add(Box.createVerticalStrut(12));
            content.add(new JLabel("Find and confirm a city, or set it later."));
            content.add(weather);
            JButton later = new JButton("Set city later");
            later.setName("welcome-city-later");
            later.addActionListener(event -> {
                cityReady = true;
                updateContinue();
            });
            content.add(later);
            weather.onCityConfirmed(() -> {
                cityReady = true;
                updateContinue();
            });
        }
        add(content, BorderLayout.CENTER);
        continueButton.setName("welcome-continue");
        continueButton.addActionListener(event -> finish.run());
        add(continueButton, BorderLayout.SOUTH);
        updateContinue();
    }

    public void display(CompanionViewModel model) {
        if (pendingName != null) {
            feedback.setText(model.message);
            if (!pendingName.isEmpty() && pendingName.equals(model.userName)) {
                nameReady = true;
            }
            updateContinue();
        }
    }

    private void updateContinue() {
        continueButton.setEnabled(nameReady && cityReady);
    }
}
