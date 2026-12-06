
package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import data_access.InMemoryPetDataAccessObject;
import frameworks.view.PetGalleryView;

import interface_adapter.filter_pets.FilterPetsController;
import interface_adapter.filter_pets.FilterPetsPresenter;
import interface_adapter.filter_pets.FilterPetsViewModel;

import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsPresenter;

import use_case.filter_pets.FilterPetsInteractor;
import use_case.view_pet_details.ViewPetDetailsInteractor;

public class PetGalleryTestMain {

  public static void main(String[] args) {
    SwingUtilities.invokeLater(
            PetGalleryTestMain::buildAndShow);
  }

  private static void buildAndShow() {

    // Temporary database
    final InMemoryPetDataAccessObject petDao =
            new InMemoryPetDataAccessObject();

    // Filtering use case
    final FilterPetsViewModel filterPetsViewModel =
            new FilterPetsViewModel("pet gallery");

    final FilterPetsPresenter filterPetsPresenter =
            new FilterPetsPresenter(filterPetsViewModel);

    final FilterPetsInteractor filterPetsInteractor =
            new FilterPetsInteractor(
                    petDao,
                    filterPetsPresenter);

    final FilterPetsController filterPetsController =
            new FilterPetsController(filterPetsInteractor);

    // Pet gallery and details use case
    final PetGalleryView galleryView =
            new PetGalleryView(
                    viewModel -> new ViewPetDetailsController(
                            new ViewPetDetailsInteractor(
                                    petDao,
                                    new ViewPetDetailsPresenter(
                                            viewModel)
                            )
                    )
            );

    galleryView.setFilterPetsController(
            filterPetsController);

    galleryView.setFilterPetsViewModel(
            filterPetsViewModel);

    galleryView.setRole(
            PetGalleryView.Role.VISITOR);

    // Directly load sample pets
    galleryView.setPets(petDao.getAll());

    // Create test window
    final JFrame frame =
            new JFrame("Pet Gallery - In-Memory Test");

    frame.setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE);

    frame.add(galleryView);
    frame.setSize(850, 620);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}
