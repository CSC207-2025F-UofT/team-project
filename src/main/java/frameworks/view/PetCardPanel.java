package frameworks.view;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsViewModel;
import interface_adapter.view_pet_details.ViewPetDetailsState;
import use_case.view_pet_details.ViewPetDetailsOutputData;
import java.util.function.Consumer;

public class PetCardPanel extends JPanel {
    // expandable panel with pet details (you can expand and collapse this panel by clicking the button)
    private final JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 10, 6));
    private final JButton expandButton = new JButton("+");
    private final JButton removeButton = new JButton("-");
    private boolean isExpanded = false;
    private final String petId;
    private final ViewPetDetailsController detailsController;
    private final ViewPetDetailsViewModel detailsViewModel;
    private Consumer<String> removePetAction;

    // the pet card panel consists of two main components, and I will call them:
    // 1. main row: row with image, animal type, name
    // 2. detail panel: this is the expandable panel that contains detailed info about pets

    public PetCardPanel(String petID,
                        String name,
                        String breed,
                        String imagePath,
                        boolean isAdmin,
                        ViewPetDetailsController detailsController,
                        ViewPetDetailsViewModel detailsViewModel) {
        petId = petID;
        this.detailsController = detailsController;
        this.detailsViewModel = detailsViewModel;

        // setup for the whole pet card (main row and expandable panel)
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new LineBorder(Color.BLACK, 1));


        // ===== 1. main row ================================================================

        // the main row of the pet card (which contains image, animal type, name)
        JPanel mainRow = new JPanel(new BorderLayout(15, 0));
        mainRow.setBackground(Color.WHITE);
        mainRow.setBorder(new EmptyBorder(12, 12, 12, 12));

        // the image will be placed here
        JLabel petImage = new JLabel("Pet Image", SwingConstants.CENTER);
        petImage.setPreferredSize(new Dimension(130, 120));
        petImage.setOpaque(true); // make the label transparent to show the background color
        petImage.setBackground(new Color(235, 238, 242));
        petImage.setBorder(new LineBorder(new Color(200, 205, 210)));
        applyPetImage(petImage, imagePath);

        // animal type (breed) and name
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS)); // display the texts vertically
        textPanel.setBackground(Color.WHITE);
        textPanel.setBorder(new EmptyBorder(40, 5, 10, 5));

        JLabel typeLabel = new JLabel("Animal Type: " + breed);
        typeLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JLabel nameLabel = new JLabel("Name: " + name);
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        textPanel.add(typeLabel);
        textPanel.add(Box.createVerticalStrut(8)); // space between the two labels
        textPanel.add(nameLabel);

        // remove button (-) on the pet card is shown when the user is admin
        JPanel rightTopPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); // arrange to the right side
        rightTopPanel.setBackground(Color.WHITE);
        removeButton.setPreferredSize(new Dimension(34, 28));
        removeButton.setVisible(isAdmin); // remove button is shown only when isAdmin is true
        removeButton.setEnabled(false); // disable the remove button until the removal action is connected.
        removeButton.addActionListener(e -> {
            if (isAdmin && removePetAction != null) {
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to remove " + name
                        + " (ID: " + petID + ")?",
                        "Confirm Removal",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );
                // only execute the removal action if the admin confirms the removal
                if (choice == JOptionPane.YES_OPTION) {
                    removePetAction.accept(petID);
                }
            }
        });
        rightTopPanel.add(removeButton);

        mainRow.add(petImage, BorderLayout.WEST);
        mainRow.add(textPanel, BorderLayout.CENTER);
        mainRow.add(rightTopPanel, BorderLayout.EAST);


        // =====2. detail panel ==================================================================


        // expandable panel (+)
        JPanel bottomSection = new JPanel(new BorderLayout());
        bottomSection.setBackground(Color.WHITE);

        // + button for expansion
        expandButton.setBackground(new Color(225, 228, 232));
        expandButton.setOpaque(true);
        expandButton.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.BLACK));
        expandButton.setPreferredSize(new Dimension(0, 26));

        // detailed info panel (when the panel is expanded)
        detailsPanel.setBackground(new Color(248, 249, 250));
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                new EmptyBorder(10, 15, 10, 15)
        ));
        detailsPanel.setVisible(false); // this panel is invisible at the start

        detailsViewModel.addPropertyChangeListener(event -> {

            ViewPetDetailsState state =
                    (ViewPetDetailsState) event.getNewValue();

            SwingUtilities.invokeLater(() -> updateDetails(state));
        });

        // when expand button is clicked, it calls the displayDetails (either expanding or collapsing the detail panel)
        // here, displayDetails method does not require any event info(action event), so just used action event for name
        expandButton.addActionListener(actionevent -> displayDetails());

        bottomSection.add(expandButton, BorderLayout.NORTH);
        bottomSection.add(detailsPanel, BorderLayout.CENTER);

        // arranging the two main components
        add(mainRow, BorderLayout.CENTER);
        add(bottomSection, BorderLayout.SOUTH);
    }

    // sets the removal action for this pet card and enables the remove button
    //only when a removal action is available.
    public void setRemovePetAction(Consumer<String> removePetAction) {
        this.removePetAction = removePetAction;
        removeButton.setEnabled(removePetAction != null);
    }

    // method for showing pet images on the pet cards
    private void applyPetImage(JLabel label, String imagePath) {
        // when the image path is null or blank, just set is as the text 'pet image'
        if (imagePath == null || imagePath.isBlank()) {
            label.setText("Pet Image");
            label.setIcon(null);
            return;
        }

        try {
            ImageIcon imageIcon;
            // for external image url
            if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                imageIcon = new ImageIcon(java.net.URI.create(imagePath).toURL());
            } else {
                imageIcon = new ImageIcon(imagePath);
            }

            // if the image is not in a valid form, set it as the default text 'Pet image'
            if (imageIcon.getIconWidth() <= 0 || imageIcon.getIconHeight() <= 0) {
                label.setIcon(null);
                label.setText("Pet Image");
                return;
            }
            // otherwise, delete text 'Pet image' and put the resized image into the image icon.

            // resizing the image to fit in to the image area
            double scale = Math.min(
                    125.0 / imageIcon.getIconWidth(),
                    115.0 / imageIcon.getIconHeight());
            int width = Math.max(1, (int) (imageIcon.getIconWidth() * scale)); // return the new width that is calculated
            int height = Math.max(1, (int) (imageIcon.getIconHeight() * scale));

            // applying the resized image
            Image resized = imageIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            label.setText(null);
            label.setIcon(new ImageIcon(resized));

        // when exception occurs, just recover the default state 'Pet image' text
        } catch (Exception e) {
            label.setText("Pet Image");
            label.setIcon(null);
        }
    }

    // method that is called when expand button is clicked
    private void displayDetails() {

        if (isExpanded) {

            isExpanded = false;

            detailsPanel.setVisible(false);
            expandButton.setText("+");

            revalidate();
            repaint();

            return;
        }

        isExpanded = true;

        detailsPanel.removeAll();
        detailsPanel.add(new JLabel("Loading pet details..."));
        detailsPanel.setVisible(true);

        expandButton.setText("Loading...");
        expandButton.setEnabled(false);

        revalidate();
        repaint();

        SwingWorker<Void, Void> worker =
                new SwingWorker<Void, Void>() {

                    @Override
                    protected Void doInBackground() {

                        detailsController.execute(petId);
                        return null;
                    }

                    @Override
                    protected void done() {

                        try {
                            get();
                        }
                        catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            showLoadingError();
                        }
                        catch (java.util.concurrent.ExecutionException e) {
                            showLoadingError();
                        }
                        finally {
                            expandButton.setEnabled(true);
                            expandButton.setText("-");
                        }
                    }
                };

        worker.execute();
    }

    // HELPER METHOD
    private void showLoadingError() {

        detailsPanel.removeAll();

        detailsPanel.add(
                new JLabel("Unable to load pet details."));

        revalidate();
        repaint();
    }


    private void updateDetails(ViewPetDetailsState state) {

        if (!isExpanded) {
            return;
        }

        detailsPanel.removeAll();

        if (state.getErrorMessage() != null) {

            JLabel errorLabel =
                    new JLabel(state.getErrorMessage());

            errorLabel.setForeground(Color.RED);

            detailsPanel.add(errorLabel);
        }
        else {

            ViewPetDetailsOutputData pet =
                    state.getPetDetails();

            if (pet == null) {
                return;
            }

            detailsPanel.add(new JLabel(
                    "Pet ID: " + pet.getPetId()));

            detailsPanel.add(new JLabel(
                    "Name: " + pet.getName()));

            detailsPanel.add(new JLabel(
                    "Breed: " + pet.getBreed()));

            detailsPanel.add(new JLabel(
                    "Gender: " + pet.getGender()));

            detailsPanel.add(new JLabel(
                    "Age: " + pet.getAge() + " yrs"));

            detailsPanel.add(new JLabel(
                    "Weight: " + pet.getWeight() + " kg"));

            detailsPanel.add(new JLabel(
                    "Vaccinated: "
                            + (pet.isVaccinated() ? "Yes" : "No")));

            detailsPanel.add(new JLabel(
                    "Image: "
                            + (pet.getImagePath().isBlank()
                            ? "Not available"
                            : pet.getImagePath())));
        }

        detailsPanel.setVisible(true);

        revalidate();
        repaint();
    }


}