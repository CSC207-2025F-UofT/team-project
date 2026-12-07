package frameworks.configuration;

import frameworks.data_access.ApiClient;
import frameworks.view.PetGalleryView;
import frameworks.view.RemovePetHandler;
import interface_adapter.remove_pet.RemovePetController;
import interface_adapter.remove_pet.RemovePetPresenter;
import interface_adapter.remove_pet.RemovePetViewModel;
import use_case.remove_pet.RemovePetDataAccessInterface;
import use_case.remove_pet.RemovePetInteractor;

public class ApplicationInitializer {
    ApiClient apiClient = new ApiClient(
            "https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev"
    );

    // TODO: Add your constructor that uses an API here
//    PetDataAccessInterface petDataAccess =
//            new PetDataAccessObject(apiClient);
//
//    GetPetsInteractor getPetsInteractor =
//            new GetPetsInteractor(
//                    petDataAccess,
//                    petGalleryPresenter
//            );

    public static void connectRemovePet(PetGalleryView galleryView,
                                        RemovePetDataAccessInterface petDao) {
        final RemovePetViewModel viewModel = new RemovePetViewModel();
        final RemovePetPresenter presenter = new RemovePetPresenter(viewModel);
        final RemovePetInteractor interactor = new RemovePetInteractor(petDao, presenter);
        final RemovePetController controller = new RemovePetController(interactor);
        final RemovePetHandler handler = new RemovePetHandler(controller,
                viewModel,
                galleryView,
                galleryView::removePetFromGallery);
        galleryView.setRemovePetHandler(handler);
    }
}
