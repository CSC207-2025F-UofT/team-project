package view;

import interface_adapter.ViewNames;
import interface_adapter.welcome.WelcomeController;
import interface_adapter.welcome.WelcomeState;
import interface_adapter.welcome.WelcomeViewModel;
//import interface_adapter.algorithm.AlgorithmController;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
/** buttons for My Profile, Add Item and My Closet */

public class WelcomeView extends JPanel implements PropertyChangeListener {
    private static final Color MUTED = new Color(0x4A, 0x4F, 0x5C);
    private static final int GAP = 12;

    private final WelcomeViewModel viewModel;
    private WelcomeController controller;
//    private AlgorithmController algorithmController;

    private final JLabel helloLabel = new JLabel("Hello!", SwingConstants.CENTER);
    private final JLabel temperatureLabel = new JLabel("--", SwingConstants.CENTER);
    private final JLabel descriptionLabel = new JLabel("", SwingConstants.LEFT);
    private final JLabel locationLabel = new JLabel("", SwingConstants.LEFT);

    private final JButton profileButton = new JButton("My Profile");
    private final JButton addItemButton = new JButton("Add Item +");
    private final JButton closetButton = new JButton("My Closet");
    private final JButton personalizeOutfitGeneratorButton = new JButton("Personalized Outfit");
    private final JButton randomOutfitGenerateButton = new JButton("Random Outfit");

    /**
     * Builds the screen.
     *
     * @param viewModel this screen's ViewModel
     */
    public WelcomeView(WelcomeViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));

        helloLabel.setFont(helloLabel.getFont().deriveFont(Font.BOLD, 28f));
        add(centered(helloLabel));
        add(Box.createVerticalStrut(24));

        add(centered(sectionLabel("Weather Today")));
        add(Box.createVerticalStrut(6));
        add(centered(buildWeatherBox()));
        add(Box.createVerticalStrut(24));

        add(centered(sectionLabel("Quick Actions")));
        add(Box.createVerticalStrut(8));
        add(centered(buildButtons()));

        profileButton.addActionListener(e -> controller.switchTo(ViewNames.PROFILE));
        addItemButton.addActionListener(e -> controller.switchTo(ViewNames.ADD_CLOTHING));
        closetButton.addActionListener(e -> controller.switchTo(ViewNames.CLOSET));
        personalizeOutfitGeneratorButton.addActionListener(e->controller.switchTo(ViewNames.QUESTIONNAIRE));
        randomOutfitGenerateButton.addActionListener(e->controller.switchTo(ViewNames.OUTFIT));
//        randomOutfitGenerateButton.addActionListener(e -> algorithmController.generateRandom());

        refresh(viewModel.getState());
    }

    public void setWelcomeController(WelcomeController controller) {
        this.controller = controller;
    }

    public String getViewName() {
        return viewModel.getViewName();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        refresh(viewModel.getState());
    }

    private void refresh(WelcomeState state) {
        final String name = state.getName();
        if (name == null || name.isEmpty()) {
            helloLabel.setText("Hello!");
        }
        else {
            helloLabel.setText("Hello, " + name + "!");
        }
        temperatureLabel.setText(state.getTemperature());
        descriptionLabel.setText(state.getDescription());
        locationLabel.setText(state.getLocation());
    }

    private JPanel buildWeatherBox() {
        final JPanel box = new JPanel(new BorderLayout(16, 0));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC2, 0xC7, 0xD0), 1, true),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        temperatureLabel.setFont(temperatureLabel.getFont().deriveFont(Font.BOLD, 24f));
        box.add(temperatureLabel, BorderLayout.WEST);

        final JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(descriptionLabel);
        locationLabel.setForeground(MUTED);
        text.add(locationLabel);
        box.add(text, BorderLayout.CENTER);

        box.setMaximumSize(new Dimension(320, 80));
        return box;
    }
//    public void setAlgorithmController(AlgorithmController algorithmController) {
//    this.algorithmController = algorithmController;
//}

    private JPanel buildButtons() {
        final JPanel panel = new JPanel(new BorderLayout(0, GAP));
        panel.setOpaque(false);
        panel.add(profileButton, BorderLayout.NORTH);

        final JPanel grid1 = new JPanel(new GridLayout(1, 2, GAP, GAP));
        grid1.setOpaque(false);
        grid1.add(addItemButton);
        grid1.add(closetButton);
        panel.add(grid1, BorderLayout.CENTER);

        final JPanel grid2 = new JPanel(new GridLayout(1, 2, GAP, GAP));
        grid2.setOpaque(false);
        grid2.add(randomOutfitGenerateButton);
        grid2.add(personalizeOutfitGeneratorButton);
        panel.add(grid2, BorderLayout.SOUTH);


        for (JButton button : new JButton[] {profileButton, addItemButton, closetButton, randomOutfitGenerateButton, personalizeOutfitGeneratorButton}) {
            button.setPreferredSize(new Dimension(150, 44));
        }
        panel.setMaximumSize(new Dimension(320, 160));
        return panel;
    }

    private static JLabel sectionLabel(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        label.setForeground(MUTED);
        return label;
    }

    private static Component centered(javax.swing.JComponent component) {
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
        return component;
    }
}
