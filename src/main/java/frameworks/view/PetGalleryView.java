package frameworks.view;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import interface_adapter.filter_pets.FilterPetsController;
import interface_adapter.filter_pets.FilterPetsViewModel;
import interface_adapter.filter_pets.FilterPetsState;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;
import interface_adapter.navigation.NavigationController;
import entity.Pet;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Function;
import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsViewModel;

public class PetGalleryView extends JPanel {
    public enum Role { VISITOR, ADOPTER, ADMIN }

    private Role currentRole = Role.VISITOR; // default value

    // 4 dropdowns for each filter category (Breed, Size, Age, Gender)
    private final JComboBox<String> breedFilterDropdown = new JComboBox<>(
            new String[]{"Breed", ""}); // options should change based on all pets' breeds in the Pets database (this will be modified later)
    private final JComboBox<String> sizeFilterDropdown = new JComboBox<>(
            new String[]{"Size","Small", "Medium", "Large"}); // size based on weight
    private final JComboBox<String> ageFilterDropdown = new JComboBox<>(
            new String[]{"Age", "Puppy", "Adult", "Senior"});
    private final JComboBox<String> genderFilterDropdown = new JComboBox<>(
            new String[]{"Gender", "Female", "Male"});
    private final JButton addPetButton = new JButton("+ Add pet"); // for admin
    private final JButton portalButton = new JButton("login/signup"); // for visitors

    private boolean updatingBreedOptions = false;
    private FilterPetsController filterPetsController;
    private FilterPetsViewModel filterPetsViewModel;
    private RemovePetHandler removePetHandler; // handles removal requests from admin pet card

    // the main panel that contains the pets cards, and it is scrollable.
    private final ScrollablePanel petCardsContainer = new ScrollablePanel();

    private List<Pet> displayedPets = new ArrayList<>();

    private final Function<
            ViewPetDetailsViewModel,
            ViewPetDetailsController> detailsControllerFactory;

    public PetGalleryView(
            Function<ViewPetDetailsViewModel,
                    ViewPetDetailsController> detailsControllerFactory) {

        this.detailsControllerFactory = detailsControllerFactory;

        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(12, 16, 12, 16));

        // adding top bar (which contains filter). I created separate method for this since top bar differs for each user
        add(createTopBar(), BorderLayout.NORTH);

        // scrollable panel with cards displayed in it
        petCardsContainer.setLayout(new BoxLayout(petCardsContainer, BoxLayout.Y_AXIS));
        petCardsContainer.setBackground(Color.WHITE);
        petCardsContainer.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scrollPane = new JScrollPane(petCardsContainer);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        add(scrollPane, BorderLayout.CENTER);

        // load pet cards inside this panel
    }

    // top bar of the gallery (different components will be shown depending on user role)
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(new EmptyBorder(0, 0, 5, 0));

        // search filter on the left top corner
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setBackground(Color.WHITE);

        addPetButton.setPreferredSize(new Dimension(105, 30));
        addPetButton.setVisible(false); // this button is hid when user is Visitor or Adopter

        // leftPanel.add(filterDropdown);
        breedFilterDropdown.setPreferredSize(new Dimension(120, 30));
        sizeFilterDropdown.setPreferredSize(new Dimension(110, 30));
        ageFilterDropdown.setPreferredSize(new Dimension(105, 30));
        genderFilterDropdown.setPreferredSize(new Dimension(115, 30));

        leftPanel.add(breedFilterDropdown);
        leftPanel.add(sizeFilterDropdown);
        leftPanel.add(ageFilterDropdown);
        leftPanel.add(genderFilterDropdown);
        leftPanel.add(addPetButton);

        // portal button on the right top corner
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.add(portalButton);

        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);
        attachFilterListeners();
        return topBar;
    }

    // change display depending on user role
    public void setRole(Role role) {
        this.currentRole = role;

        if (role == Role.VISITOR) {
            portalButton.setText("login/signup");
            addPetButton.setVisible(false);
        } else if (role == Role.ADOPTER) {
            portalButton.setText("Adopter Portal");
            addPetButton.setVisible(false);
        } else if (role == Role.ADMIN) {
            portalButton.setText("Admin Portal");
            addPetButton.setVisible(true);
        }

        // cards should be redesigned depending on user role. if user = admin, remove button should be included.
        reloadViewModel();
    }

    private void addCard(PetCardPanel card) {
        petCardsContainer.add(card);
        petCardsContainer.add(Box.createVerticalStrut(12)); // space between cards
    }

    public void setFilterPetsController(FilterPetsController controller) {
        this.filterPetsController = controller;
    }

    public void setFilterPetsViewModel(FilterPetsViewModel viewModel) {
        this.filterPetsViewModel = viewModel;
    }

    public void setRemovePetHandler(RemovePetHandler removePetHandler) {
        this.removePetHandler = removePetHandler;
    }

    public void setPortalButtonAction(ActionListener listener) {
        for (ActionListener existing : portalButton.getActionListeners()) {
            portalButton.removeActionListener(existing);
        }
        if (listener != null) {
            portalButton.addActionListener(listener);
        }
    }

    public void setAddPetButtonAction(ActionListener listener) {
        for (ActionListener existing : addPetButton.getActionListeners()) {
            addPetButton.removeActionListener(existing);
        }
        if (listener != null) {
            addPetButton.addActionListener(listener);
        }
    }

    /**
     * Retrieves the latest available pets using the current filters
     * and refreshes the gallery.
     */
    public void refreshPets() {
        if (filterPetsController != null) {
            filterPetsController.execute(
                    (String) breedFilterDropdown.getSelectedItem(),
                    (String) sizeFilterDropdown.getSelectedItem(),
                    (String) ageFilterDropdown.getSelectedItem(),
                    (String) genderFilterDropdown.getSelectedItem()
            );
        }

        reloadViewModel();
    }

    // recreate pet cards list
    public void reloadViewModel() {

        if (filterPetsViewModel == null
                || filterPetsViewModel.getState() == null) {
            return;
        }

        FilterPetsState state = filterPetsViewModel.getState();

        if (state.getErrorMessage() != null
                && !state.getErrorMessage().isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    state.getErrorMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        updateBreedOptions(state.getBreedOptions());

        // Synchronize gallery with filtered results.
        setPets(state.getPets());
    }

    // connect event to 4 filter dropdowns (breed, size, age, gender), and whenever user changes selection,
    // call controller and update reloadViewModel.
    private void attachFilterListeners() {

        ActionListener selected = event -> {

            if (updatingBreedOptions) {
                return;
            }

            if (((JComboBox<?>) event.getSource())
                    .getSelectedItem() == null) {
                return;
            }

            refreshPets();
        };

        breedFilterDropdown.addActionListener(selected);
        sizeFilterDropdown.addActionListener(selected);
        ageFilterDropdown.addActionListener(selected);
        genderFilterDropdown.addActionListener(selected);
    }


    // based on available breeds from FilterPetsState, update the breed filter dropdown
    private void updateBreedOptions(List<String> breeds) {

        updatingBreedOptions = true;

        try {
            Object currentSelection =
                    breedFilterDropdown.getSelectedItem();

            breedFilterDropdown.removeAllItems();
            breedFilterDropdown.addItem("Breed");
            if (breeds != null) {
                for (String breed : breeds) {
                    breedFilterDropdown.addItem(breed);
                }
            }

            if (currentSelection != null
                    && (currentSelection.equals("Breed")
                    || (breeds != null
                    && breeds.contains(currentSelection)))) {

                breedFilterDropdown.setSelectedItem(
                        currentSelection);

            } else {
                breedFilterDropdown.setSelectedItem("Breed");
            }

        } finally {
            updatingBreedOptions = false;
        }
    }


    private void loadPetCards() {

        petCardsContainer.removeAll();

        boolean isAdmin = currentRole == Role.ADMIN;

        for (Pet pet : displayedPets) {

            ViewPetDetailsViewModel detailsViewModel =
                    new ViewPetDetailsViewModel();

            ViewPetDetailsController detailsController =
                    detailsControllerFactory.apply(
                            detailsViewModel
                    );

            PetCardPanel card = new PetCardPanel(
                    pet.getPetId(),
                    pet.getName(),
                    pet.getBreed(),
                    pet.getImagePath(),
                    isAdmin,
                    detailsController,
                    detailsViewModel
            );

            // Connect removal functionality for admin.
            if (isAdmin && removePetHandler != null) {
                card.setRemovePetAction(
                        removePetHandler::removePet
                );
            }

            addCard(card);
        }

        petCardsContainer.revalidate();
        petCardsContainer.repaint();
    }


    public void setPets(List<Pet> pets) {

        this.displayedPets = new ArrayList<>(pets);

        loadPetCards();
    }

    public void removePetFromGallery(String petId) {

        displayedPets.removeIf(
                pet -> petId.equals(pet.getPetId())
        );

        if (filterPetsViewModel != null
                && filterPetsViewModel.getState() != null) {

            filterPetsViewModel.getState().setPets(
                    new ArrayList<>(displayedPets)
            );
        }

        loadPetCards();
    }




    // this method is for clean display. the cards inside JScrollPane resize horizontally to match the area
    private static class ScrollablePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 16; }
        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) { return 64; }
        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }
        @Override
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}