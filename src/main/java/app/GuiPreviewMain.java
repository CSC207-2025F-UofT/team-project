// This is just for checking whether PetGalleryGUI works (temporary testing)

package app;

import entity.Pet;
import frameworks.configuration.ApplicationInitializer;
import frameworks.view.PetGalleryView;
import interface_adapter.filter_pets.FilterPetsController;
import interface_adapter.filter_pets.FilterPetsPresenter;
import interface_adapter.filter_pets.FilterPetsViewModel;
import use_case.filter_pets.FilterPetsDataAccessInterface;
import use_case.filter_pets.FilterPetsInputBoundary;
import use_case.filter_pets.FilterPetsInteractor;
import frameworks.data_access.ApiClient;
import frameworks.data_access.ApiPetDataAccessObject;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GuiPreviewMain {
    public static void main(String[] args) {

// Use local sample data by default for safe GUI testing.
            boolean useApi = Boolean.getBoolean("pet.gallery.preview.useApi");

            List<Pet> samplePets = new CopyOnWriteArrayList<>(List.of(
                    new Pet("001", "Dog A", "Golden Retriever", "Male", "Yes", 2, 28, null),
                    new Pet("002", "Dog B", "Poodle", "Female", "No", 1, 6, null),
                    new Pet("003", "Dog C", "Mixed", "Male", "No", 4, 12, null),
                    new Pet("004", "Dog D", "Husky", "Female", "Yes", 3, 11, null),
                    new Pet("005", "Dog E", "Husky", "Male", "Yes", 5, 26, null)
            ));

            FilterPetsDataAccessInterface petDao;

            if (useApi) {
                    ApiClient apiClient = new ApiClient(
                            "https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev"
                    );
                    petDao = new ApiPetDataAccessObject(apiClient);
            } else {
                    petDao = () -> List.copyOf(samplePets);
            }
        FilterPetsViewModel viewModel = new FilterPetsViewModel("pet gallery");
        FilterPetsPresenter presenter = new FilterPetsPresenter(viewModel);
        FilterPetsInputBoundary interactor = new FilterPetsInteractor(petDao, presenter);
        FilterPetsController controller = new FilterPetsController(interactor);

        JFrame frame = new JFrame("Pet Gallery GUI Testing");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(850, 620);

        PetGalleryView galleryView = new PetGalleryView();
        galleryView.setFilterPetsController(controller);
        galleryView.setFilterPetsViewModel(viewModel);

            // Enable pet removal only when using local sample data.
            if (!useApi) {
                    ApplicationInitializer.connectRemovePet(
                            galleryView,
                            petID -> samplePets.removeIf(pet -> petID.equals(pet.getPetId()))
                    );
            }

        // initial whole list and update view
        controller.execute("Breed", "Size", "Age", "Gender");
        galleryView.reloadViewModel();

        // this is a temporary bottom bar for testing the display for each user (Visitor, Adopter, Admin)
        JPanel roleBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        roleBar.setBackground(new Color(240, 240, 240));
        roleBar.add(new JLabel("GUI Preview Testing:"));

        JButton visitorButton = new JButton("Visitor View");
        JButton adopterButton = new JButton("Adopter View");
        JButton adminButton = new JButton("Admin View");

        // change the display based on the user role
        visitorButton.addActionListener(actionevent -> {
            galleryView.setRole(PetGalleryView.Role.VISITOR);
            galleryView.reloadViewModel();
        });
        adopterButton.addActionListener(actionevent -> {
            galleryView.setRole(PetGalleryView.Role.ADOPTER);
            galleryView.reloadViewModel();
        });
        adminButton.addActionListener(actionevent -> {
            galleryView.setRole(PetGalleryView.Role.ADMIN);
            galleryView.reloadViewModel();
        });

        roleBar.add(visitorButton);
        roleBar.add(adopterButton);
        roleBar.add(adminButton);

        frame.setLayout(new BorderLayout());
        frame.add(galleryView, BorderLayout.CENTER);
        frame.add(roleBar, BorderLayout.SOUTH);

        frame.setVisible(true);
    };
}