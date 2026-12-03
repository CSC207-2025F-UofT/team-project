package frameworks.configuration;

import frameworks.data_access.ApiClient;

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

}
