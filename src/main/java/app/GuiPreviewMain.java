// This is just for checking whether PetGalleryGUI works (temporary testing)

package app;

import entity.Pet;
import frameworks.configuration.ApplicationInitializer;
import frameworks.view.PetGalleryView;
import interface_adapter.filter_pets.FilterPetsController;
import interface_adapter.filter_pets.FilterPetsPresenter;
import interface_adapter.filter_pets.FilterPetsViewModel;
import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsPresenter;
import use_case.filter_pets.FilterPetsDataAccessInterface;
import use_case.filter_pets.FilterPetsInputBoundary;
import use_case.filter_pets.FilterPetsInteractor;
import use_case.view_pet_details.ViewPetDetailsInteractor;
import frameworks.data_access.ApiClient;
import frameworks.data_access.ApiPetDataAccessObject;
import frameworks.data_access.ApiClient;
import frameworks.data_access.ApiPetDataAccessObject;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import entity.Pet;

public class GuiPreviewMain {
    public static void main(String[] args) {

        ApiClient apiClient = new ApiClient("https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev");

        ApiPetDataAccessObject petDao = new ApiPetDataAccessObject(apiClient);
        FilterPetsViewModel viewModel = new FilterPetsViewModel("pet gallery");
        FilterPetsPresenter presenter = new FilterPetsPresenter(viewModel);
        FilterPetsInputBoundary interactor = new FilterPetsInteractor(petDao, presenter);
        FilterPetsController controller = new FilterPetsController(interactor);

        JFrame frame = new JFrame("Pet Gallery GUI Testing");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(850, 620);

        PetGalleryView galleryView = new PetGalleryView(
                petGalleryViewModel -> new ViewPetDetailsController(
                        new ViewPetDetailsInteractor(
                                petDao,
                                new ViewPetDetailsPresenter(petGalleryViewModel)
                        )
                )
        );
        SwingWorker<List<Pet>, Void> galleryLoader =
                new SwingWorker<List<Pet>, Void>() {

                    @Override
                    protected List<Pet> doInBackground() {
                        return petDao.getAllPets();
                    }

                    @Override
                    protected void done() {

                        try {
                            galleryView.setPets(get());
                        }
                        catch (InterruptedException e) {

                            Thread.currentThread().interrupt();
                        }
                        catch (java.util.concurrent.ExecutionException e) {

                            JOptionPane.showMessageDialog(
                                    galleryView,
                                    "Could not load pets: "
                                            + e.getCause().getMessage()
                            );
                        }
                    }
                };

        galleryLoader.execute();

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