package view;

import javax.swing.*;
import javax.swing.JLabel;
import java.awt.*;
import java.util.Objects;
import interface_adapter.ViewNames;
import interface_adapter.generate_outfit.GenerateOutfitController;
import interface_adapter.algorithm.AlgorithmController;
import interface_adapter.generate_outfit.GenerateOutfitViewModel;

/**
 * The Swing screen for checking the weather and picking a valid outfit (random or personalized).
 * The main dashboard: city box, weather display, Personalized / Random buttons,
 * and the outfit pictures. Also holds the Save and Regenerate buttons (Issue #4).
 * Only shows things and passes clicks to the Controller; no logic here.
 */
public class GenerateOutfitView {

    private final GenerateOutfitViewModel viewModel;
    public GenerateOutfitView(GenerateOutfitViewModel viewModel) {
        this.viewModel = viewModel;
    }

    private GenerateOutfitController controller;
    public void setController(GenerateOutfitController controller) {
        this.controller = controller;
    }
    private final Color darkest = Color.decode("#d45776");
    private final Color lightest = Color.decode("#fffcfd");

    private AlgorithmController algorithmController;
    public void setAlgorithmController(AlgorithmController controller) {this.algorithmController = controller;}

    public JPanel GeneratePage() {


        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel("~ Outfit Questionnaire ~");
        titleLabel.setFont(new Font("Apple Chancery", Font.BOLD, 30));
        titleLabel.setForeground(darkest);
        titleLabel.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        titlePanel.add(titleLabel);
        titlePanel.setOpaque(false);

        JPanel colorPanel = new JPanel();
        colorPanel.setLayout(new BoxLayout(colorPanel, BoxLayout.Y_AXIS));
        JLabel colorLabel = new JLabel("Which color are you feeling today?");
        JPanel colorRow = new JPanel();
        JComboBox<String> topDropdown = new JComboBox<>();
        JComboBox<String> bottomDropdown = new JComboBox<>();
        colorRow.add(topDropdown);
        colorRow.add(bottomDropdown);
        colorRow.setBackground(lightest);
        colorLabel.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        colorRow.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        colorPanel.add(colorLabel);
        colorPanel.add(Box.createVerticalStrut(10));
        colorPanel.add(colorRow);
        colorPanel.setBackground(lightest);

        JPanel stylePanel = new JPanel();
        stylePanel.setLayout(new BoxLayout(stylePanel, BoxLayout.Y_AXIS));
        JLabel styleLabel = new JLabel("Which style do you prefer to wear today?");
        JComboBox<String> styleDropdown = new JComboBox<>();
        styleLabel.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        styleDropdown.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        java.awt.Dimension dropdownSize = new java.awt.Dimension(294, 30);
        styleDropdown.setPreferredSize(dropdownSize);
        styleDropdown.setMaximumSize(dropdownSize);
        stylePanel.add(Box.createVerticalStrut(20));
        stylePanel.add(styleLabel);
        stylePanel.add(Box.createVerticalStrut(10));
        stylePanel.add(styleDropdown);
        stylePanel.setBackground(lightest);

        JPanel layeredPanel = new JPanel();
        layeredPanel.setLayout(new BoxLayout(layeredPanel, BoxLayout.Y_AXIS));
        JLabel layeredLabel = new JLabel("Do you want a layered outfit?");
        JPanel layeredRow =  new JPanel(new java.awt.FlowLayout(
                java.awt.FlowLayout.CENTER, -3, 5));
        JToggleButton yes = new JToggleButton("Yes");
        JToggleButton no = new JToggleButton("No");
        JToggleButton chooseForMe = new JToggleButton("Choose for me ;p");
        layeredRow.setBackground(lightest);
        ButtonGroup group = new ButtonGroup();
        for (JToggleButton button : new JToggleButton[]{yes, no, chooseForMe}) {
            group.add(button);
            layeredRow.add(button);

            java.awt.Color defaultColor = button.getForeground();
            button.addItemListener(event -> {
                if (button.isSelected()) {
                    button.setForeground(darkest);
                } else {
                    button.setForeground(darkest);
                }
            });
        }
        layeredLabel.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        layeredRow.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        layeredPanel.add(Box.createVerticalStrut(20));
        layeredPanel.add(layeredLabel);
        layeredPanel.add(Box.createVerticalStrut(10));
        layeredPanel.add(layeredRow);
        layeredPanel.setBackground(lightest);

        JPanel submitPanel = new JPanel();
        submitPanel.setLayout(new BoxLayout(submitPanel, BoxLayout.Y_AXIS));
        JButton submitButton = new JButton("Work the magic !!!");
        submitButton.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        java.awt.Dimension submitSize = new java.awt.Dimension(294, 30);
        submitButton.setPreferredSize(submitSize);
        submitButton.setMaximumSize(submitSize);
        submitPanel.add(Box.createVerticalStrut(30));
        submitPanel.add(submitButton);
        submitPanel.setOpaque(false);

        JPanel directoryPanel = new JPanel();
        directoryPanel.setLayout(new BoxLayout(directoryPanel ,BoxLayout.X_AXIS));
        JButton homeButton = new JButton("Home Page");
        JButton closetButton = new JButton("Go to My Closet");
        Dimension buttonSize = new Dimension(140, 30);
        homeButton.setPreferredSize(buttonSize);
        homeButton.setMaximumSize(buttonSize);
        closetButton.setPreferredSize(buttonSize);
        closetButton.setMaximumSize(buttonSize);
        homeButton.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        closetButton.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        directoryPanel.add(Box.createVerticalStrut(230));
        directoryPanel.add(Box.createHorizontalGlue());
        directoryPanel.add(homeButton);
        directoryPanel.add(Box.createRigidArea(new Dimension(145, 0)));
        directoryPanel.add(closetButton);
        directoryPanel.add(Box.createHorizontalGlue());

        homeButton.setForeground(darkest);
        closetButton.setForeground(darkest);
        submitButton.setForeground(darkest);
        topDropdown.setForeground(darkest);
        bottomDropdown.setForeground(darkest);
        yes.setForeground(darkest);
        no.setForeground(darkest);
        chooseForMe.setForeground(darkest);
        styleDropdown.setForeground(darkest);
        colorLabel.setForeground(darkest);
        styleLabel.setForeground(darkest);
        layeredLabel.setForeground(darkest);
        directoryPanel.setOpaque(false);

        JLabel errorLabel = new JLabel("You missed a button! Please select all options!");
        errorLabel.setForeground(Color.red);
        errorLabel.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        errorLabel.setVisible(false);

        submitButton.addActionListener( e  -> {
            errorLabel.setVisible(topDropdown.getSelectedIndex() == 0 || bottomDropdown.getSelectedIndex() == 0
                    || styleDropdown.getSelectedIndex() == 0 || (!yes.isSelected() && !no.isSelected()
                    && !chooseForMe.isSelected()));

            if (!errorLabel.isVisible()) {
                String top = Objects.requireNonNull(topDropdown.getSelectedItem()).toString();
                String bottom = Objects.requireNonNull(bottomDropdown.getSelectedItem()).toString();
                String style = Objects.requireNonNull(styleDropdown.getSelectedItem()).toString();
                String layered;
                if (yes.isSelected()) {
                    layered = "yes";
                } else if (no.isSelected()) {
                    layered = "no";
                } else {
                    layered = "either";
                }
                algorithmController.execute(top, bottom, style, layered);
            }
        });

        homeButton.addActionListener(e -> controller.switchTo(ViewNames.WELCOME));
        closetButton.addActionListener(e -> controller.switchTo(ViewNames.CLOSET));

        JPanel questionnairePanel = new JPanel();
        questionnairePanel.setLayout(new BoxLayout(questionnairePanel, BoxLayout.Y_AXIS));
        Dimension questionnaireSize = new Dimension(375, 400);
        questionnairePanel.setPreferredSize(questionnaireSize);
        questionnairePanel.setMaximumSize(questionnaireSize);
        questionnairePanel.add(Box.createVerticalStrut(20));
        questionnairePanel.add(colorPanel);
        questionnairePanel.add(stylePanel);
        questionnairePanel.add(layeredPanel);
        questionnairePanel.add(errorLabel);
        questionnairePanel.add(Box.createVerticalStrut(10));
        questionnairePanel.setBackground(lightest);
        questionnairePanel.setBorder(BorderFactory.createLineBorder(darkest, 3, true));

        colorPanel.setMaximumSize(new java.awt.Dimension(
                Integer.MAX_VALUE, colorPanel.getPreferredSize().height));
        stylePanel.setMaximumSize(new java.awt.Dimension(
                Integer.MAX_VALUE, stylePanel.getPreferredSize().height));
        layeredPanel.setMaximumSize(new java.awt.Dimension(
                Integer.MAX_VALUE, layeredPanel.getPreferredSize().height));
        submitPanel.setMaximumSize(new java.awt.Dimension(
                Integer.MAX_VALUE, submitPanel.getPreferredSize().height));
        directoryPanel.setMaximumSize(new java.awt.Dimension(
                Integer.MAX_VALUE, directoryPanel.getPreferredSize().height));
        titlePanel.setMaximumSize(new java.awt.Dimension(
                Integer.MAX_VALUE, titlePanel.getPreferredSize().height));

        Image background = new ImageIcon(
                Objects.requireNonNull(getClass().getResource("/background.JPEG"))
        ).getImage();

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
            }
        };
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.add(Box.createVerticalStrut(40));
        mainPanel.add(titlePanel);
        mainPanel.add(Box.createVerticalStrut(25));
        mainPanel.add(questionnairePanel);
        mainPanel.add(submitPanel);
        mainPanel.add(directoryPanel);
        mainPanel.setOpaque(false);

        mainPanel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                controller.reloadOptions();

                topDropdown.removeAllItems();
                topDropdown.addItem("Choose Top!");
                for (String top : viewModel.getState().getAvailableTops()) {
                    topDropdown.addItem(top);
                }

                bottomDropdown.removeAllItems();
                bottomDropdown.addItem("Choose Bottom!");
                for (String bottom : viewModel.getState().getAvailableBottoms()) {
                    bottomDropdown.addItem(bottom);
                }

                styleDropdown.removeAllItems();
                styleDropdown.addItem("Choose!");
                for (String style : viewModel.getState().getAvailableStyles()) {
                    styleDropdown.addItem(style);
                }
            }
        });

        mainPanel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                controller.reloadOptions();
            }
        });

        viewModel.addPropertyChangeListener(evt -> {

            topDropdown.removeAllItems();
            topDropdown.addItem("Choose Top!");

            for (String color : viewModel.getState().getAvailableTops()) {
                topDropdown.addItem(color);
            }

            bottomDropdown.removeAllItems();
            bottomDropdown.addItem("Choose Bottom!");

            for (String color : viewModel.getState().getAvailableBottoms()) {
                bottomDropdown.addItem(color);
            }

            styleDropdown.removeAllItems();
            styleDropdown.addItem("Choose!");

            for (String style : viewModel.getState().getAvailableStyles()) {
                styleDropdown.addItem(style);
            }
        });

        return mainPanel;
    }
}