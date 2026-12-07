package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import frameworks.data_access.ApiClient;
import frameworks.data_access.ApiPetDataAccessObject;
import data_access.InMemoryPetDataAccessObject;
import frameworks.view.PetGalleryView;

import interface_adapter.filter_pets.FilterPetsController;
import interface_adapter.filter_pets.FilterPetsPresenter;
import interface_adapter.filter_pets.FilterPetsViewModel;

import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsPresenter;

import use_case.filter_pets.FilterPetsInteractor;
import use_case.filter_pets.FilterPetsDataAccessInterface;

import use_case.view_pet_details.ViewPetDetailsInteractor;
import use_case.view_pet_details.ViewPetDetailsDataAccessInterface;

public class PetGalleryTestMain {

  private static final boolean USE_REAL_API = true;

  private static final String API_BASE_URL =
          "https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev";

  public static void main(String[] args) {

    SwingUtilities.invokeLater(
            PetGalleryTestMain::buildAndShow
    );
  }

  private static void buildAndShow() {

    // 1. Select data source

    final FilterPetsDataAccessInterface filterDao;
    final ViewPetDetailsDataAccessInterface detailsDao;

    if (USE_REAL_API) {

      final ApiClient apiClient =
              new ApiClient(API_BASE_URL);

      final ApiPetDataAccessObject apiPetDao =
              new ApiPetDataAccessObject(apiClient);

      filterDao = apiPetDao;
      detailsDao = apiPetDao;

      System.out.println("[TEST MODE] AWS API");

    } else {

      final InMemoryPetDataAccessObject memoryDao =
              new InMemoryPetDataAccessObject();

      filterDao = memoryDao;
      detailsDao = memoryDao;

      System.out.println("[TEST MODE] In-memory");
    }

    // 2. Filtering use case

    final FilterPetsViewModel filterPetsViewModel =
            new FilterPetsViewModel("pet gallery");

    final FilterPetsPresenter filterPetsPresenter =
            new FilterPetsPresenter(filterPetsViewModel);

    final FilterPetsInteractor filterPetsInteractor =
            new FilterPetsInteractor(
                    filterDao,
                    filterPetsPresenter
            );

    final FilterPetsController filterPetsController =
            new FilterPetsController(filterPetsInteractor);

    // 3. Gallery and pet details use case

    final PetGalleryView galleryView =
            new PetGalleryView(
                    viewModel -> new ViewPetDetailsController(
                            new ViewPetDetailsInteractor(
                                    detailsDao,
                                    new ViewPetDetailsPresenter(
                                            viewModel)
                            )
                    )
            );

    // 4. Connect filtering

    galleryView.setFilterPetsController(
            filterPetsController
    );

    galleryView.setFilterPetsViewModel(
            filterPetsViewModel
    );

    galleryView.setRole(
            PetGalleryView.Role.VISITOR
    );

    // 5. Load pets directly from selected DAO

    filterPetsController.execute(
            "Breed",
            "Size",
            "Age",
            "Gender"
    );

    galleryView.reloadViewModel();

    // 6. Create test window

    final JFrame frame = new JFrame(
            USE_REAL_API
                    ? "Pet Gallery - AWS API Test"
                    : "Pet Gallery - In-Memory Test"
    );

    frame.setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE
    );

    frame.add(galleryView);
    frame.setSize(850, 620);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}
