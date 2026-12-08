package app;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.util.function.Function;
import entity.Pet;
import frameworks.view.PetGalleryView;
import frameworks.data_access.ApiAdopterDataAccessObject;
import frameworks.data_access.ApiClient;
import frameworks.data_access.ApiPetDataAccessObject;
import frameworks.data_access.ApiApplicationDataAccessObject;
import frameworks.data_access.Sha256PasswordHasher;
import interface_adapter.filter_pets.FilterPetsController;
import interface_adapter.filter_pets.FilterPetsPresenter;
import interface_adapter.filter_pets.FilterPetsViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_pet.AddPetController;
import interface_adapter.add_pet.AddPetPresenter;
import interface_adapter.add_pet.AddPetViewModel;
import interface_adapter.adopter.AdopterViewModel;
import interface_adapter.adopter_login.AdopterLoginController;
import interface_adapter.adopter_login.AdopterLoginPresenter;
import interface_adapter.adopter_login.AdopterLoginViewModel;
import interface_adapter.adopter_signup.AdopterSignupController;
import interface_adapter.adopter_signup.AdopterSignupPresenter;
import interface_adapter.adopter_signup.AdopterSignupViewModel;
import interface_adapter.admin_login.AdminLoginController;
import interface_adapter.admin_login.AdminLoginPresenter;
import interface_adapter.admin_login.AdminLoginViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.application_form.ApplicationFormViewModel;
import interface_adapter.cancel_application.CancelApplicationController;
import interface_adapter.cancel_application.CancelApplicationPresenter;
import interface_adapter.submit_application.SubmitApplicationController;
import interface_adapter.submit_application.SubmitApplicationPresenter;
import interface_adapter.track_application.TrackApplicationController;
import interface_adapter.track_application.TrackApplicationPresenter;
import interface_adapter.navigation.NavigationController;
import interface_adapter.role_select.RoleSelectViewModel;
import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsPresenter;
import use_case.filter_pets.FilterPetsDataAccessInterface;
import use_case.filter_pets.FilterPetsInputBoundary;
import use_case.filter_pets.FilterPetsInteractor;
import use_case.AdopterDataAccessInterface;
import use_case.PasswordHasher;
import use_case.PetDataAccessInterface;
import use_case.add_pet.AddPetInteractor;
import use_case.adopter_login.AdopterLoginInteractor;
import use_case.adopter_signup.AdopterSignupInteractor;
import use_case.admin_login.AdminLoginInteractor;
import use_case.cancel_application.CancelApplicationInteractor;
import use_case.submit_application.SubmitApplicationInteractor;
import use_case.track_application.TrackApplicationInteractor;
import use_case.view_applications.ViewApplicationsInteractor;
import use_case.review_application.ReviewApplicationInteractor;
import use_case.view_pet_details.ViewPetDetailsDataAccessInterface;
import use_case.view_pet_details.ViewPetDetailsInteractor;
import use_case.admin_login.AdminLoginDataAccessInterface;
import frameworks.view.AddPetView;
import frameworks.view.AdminLoginView;
import frameworks.view.AdopterLoginView;
import frameworks.view.AdopterSignupView;
import frameworks.view.AdopterView;
import frameworks.view.ApplicationFormView;
import frameworks.view.LoggedInView;
import frameworks.view.RoleSelectView;
import frameworks.view.ViewManager;
import frameworks.view.AdminApplicationsView;
import frameworks.configuration.ApplicationInitializer;
import frameworks.data_access.EnvironmentAdminDataAccessObject;
import interface_adapter.view_applications.ViewApplicationsController;
import interface_adapter.view_applications.ViewApplicationsPresenter;
import interface_adapter.view_applications.ViewApplicationsViewModel;
import interface_adapter.review_application.ReviewApplicationController;
import interface_adapter.review_application.ReviewApplicationPresenter;
import interface_adapter.review_application.ReviewApplicationViewModel;
import use_case.view_applications.ViewApplicationsInteractor;
import use_case.review_application.ReviewApplicationInteractor;


/**
 * Builds all the objects and connects them. This is the only class that
 * knows about every layer.
 */
public final class Main {
    private static final String API_BASE_URL =
            "https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev";

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::buildAndShow);
    }


    private static void buildAndShow() {

        // Shared API client
        final ApiClient apiClient =
                new ApiClient(API_BASE_URL);

        // Password hashing
        final PasswordHasher hasher =
                new Sha256PasswordHasher();

        // Adopter account data access
        final AdopterDataAccessInterface adopterDao =
                new ApiAdopterDataAccessObject(apiClient);

        // Admin data access
        final AdminLoginDataAccessInterface adminDao =
                new EnvironmentAdminDataAccessObject();

        // Shared pet data access
        final ApiPetDataAccessObject apiPetDao =
                new ApiPetDataAccessObject(apiClient);

        final PetDataAccessInterface petDao = apiPetDao;

        final FilterPetsDataAccessInterface filterPetsDao =
                petDao;

        final ViewPetDetailsDataAccessInterface detailsDao =
                petDao;

        final Function<String, Pet> petLookup =
                petDao::get;

        // Application data access
        final ApiApplicationDataAccessObject applicationDao =
                new ApiApplicationDataAccessObject(apiClient);

        // View models
        // Keep all your existing code below this point.
        final ViewManagerModel viewManagerModel = new ViewManagerModel();
        final AdopterLoginViewModel loginViewModel = new AdopterLoginViewModel();
        final AdopterSignupViewModel signupViewModel = new AdopterSignupViewModel();
        final AdminLoginViewModel adminLoginViewModel = new AdminLoginViewModel();
        final AdopterViewModel adopterViewModel = new AdopterViewModel();
        final ApplicationFormViewModel applicationFormViewModel = new ApplicationFormViewModel();
        final LoggedInViewModel loggedInViewModel = new LoggedInViewModel();
        final AddPetViewModel addPetViewModel = new AddPetViewModel();
        final NavigationController navigationController = new NavigationController(viewManagerModel);
        final FilterPetsViewModel filterPetsViewModel = new FilterPetsViewModel("pet gallery");
        final ViewApplicationsViewModel viewApplicationsViewModel = new ViewApplicationsViewModel();
        final ReviewApplicationViewModel reviewApplicationViewModel = new ReviewApplicationViewModel();

        // Use cases: presenter -> interactor -> controller
        final AdopterSignupController signupController = new AdopterSignupController(
                new AdopterSignupInteractor(adopterDao,
                        new AdopterSignupPresenter(viewManagerModel, signupViewModel, loginViewModel,
                                loggedInViewModel, adopterViewModel),
                        hasher));
        final AdopterLoginController loginController = new AdopterLoginController(
                new AdopterLoginInteractor(adopterDao,
                        new AdopterLoginPresenter(viewManagerModel, loginViewModel, loggedInViewModel,
                                adopterViewModel), hasher));
        final AdminLoginController adminLoginController =
                new AdminLoginController(
                        new AdminLoginInteractor(
                                adminDao,
                                new AdminLoginPresenter(
                                        viewManagerModel,
                                        adminLoginViewModel,
                                        loggedInViewModel
                                )
                        )
                );
        final AddPetController addPetController = new AddPetController(
                new AddPetInteractor(petDao, new AddPetPresenter(addPetViewModel)));
        final CancelApplicationController cancelApplicationController = new CancelApplicationController(
                new CancelApplicationInteractor(applicationDao,
                        new CancelApplicationPresenter(adopterViewModel)));
        final SubmitApplicationController submitApplicationController = new SubmitApplicationController(
                new SubmitApplicationInteractor(applicationDao,
                        new SubmitApplicationPresenter(applicationFormViewModel, adopterViewModel, viewManagerModel)));
        final TrackApplicationController trackApplicationController = new TrackApplicationController(
                new TrackApplicationInteractor(applicationDao,
                        new TrackApplicationPresenter(adopterViewModel)));
        final FilterPetsPresenter filterPetsPresenter = new FilterPetsPresenter(filterPetsViewModel);
        final FilterPetsInputBoundary filterPetsInteractor = new FilterPetsInteractor(filterPetsDao, filterPetsPresenter);
        final FilterPetsController filterPetsController = new FilterPetsController(filterPetsInteractor);

        // Connects the admin application use cases.
        final ViewApplicationsController viewApplicationsController =
                new ViewApplicationsController(
                        new ViewApplicationsInteractor(
                                applicationDao,
                                new ViewApplicationsPresenter(viewApplicationsViewModel)));

        final ReviewApplicationController reviewApplicationController =
                new ReviewApplicationController(
                        new ReviewApplicationInteractor(
                                applicationDao,
                                new ReviewApplicationPresenter(reviewApplicationViewModel)));

        // Views
        final CardLayout cardLayout = new CardLayout();
        final JPanel cards = new JPanel(cardLayout);

        // Constructing PetGalleryView
        final PetGalleryView petGalleryView =
                new PetGalleryView(
                        viewModel -> new ViewPetDetailsController(
                                new ViewPetDetailsInteractor(
                                        detailsDao,
                                        new ViewPetDetailsPresenter(
                                                viewModel)
                                )
                        )
                );
        petGalleryView.setFilterPetsController(filterPetsController);
        petGalleryView.setFilterPetsViewModel(filterPetsViewModel);
        ApplicationInitializer.connectRemovePet(petGalleryView, petDao);
        petGalleryView.setRole(PetGalleryView.Role.VISITOR);
        // open login screen when clicking login/signup on the visitor gallery.
        petGalleryView.setPortalButtonAction(
                event -> viewManagerModel.switchTo(RoleSelectViewModel.VIEW_NAME));
        petGalleryView.setAddPetButtonAction(
                event -> viewManagerModel.switchTo(AddPetViewModel.VIEW_NAME));
        cards.add(petGalleryView, filterPetsViewModel.getViewName());

        // Creates and registers the admin applications view.
        final AdminApplicationsView adminApplicationsView =
                new AdminApplicationsView(
                        viewApplicationsController,
                        viewApplicationsViewModel,
                        reviewApplicationController,
                        reviewApplicationViewModel);

        adminApplicationsView.setPetImagePathProvider(petID -> {
            final Pet pet = petLookup.apply(petID);
            return pet == null ? null : pet.getImagePath();
        });

        adminApplicationsView.setBackAction(
                () -> viewManagerModel.switchTo(filterPetsViewModel.getViewName()));

        cards.add(adminApplicationsView, ViewApplicationsViewModel.VIEW_NAME);

        final RoleSelectView roleSelectView = new RoleSelectView(navigationController);
        // "Back to Pet Gallery": browse pets as a visitor (not logged in).
        roleSelectView.setBackToGalleryAction(event -> {
            petGalleryView.setRole(PetGalleryView.Role.VISITOR);
            petGalleryView.setPortalButtonAction(
                    e -> viewManagerModel.switchTo(RoleSelectViewModel.VIEW_NAME));
            filterPetsController.execute("Breed", "Size", "Age", "Gender");
            petGalleryView.reloadViewModel();
            viewManagerModel.switchTo(filterPetsViewModel.getViewName());
        });
        cards.add(roleSelectView, RoleSelectViewModel.VIEW_NAME);
        cards.add(
                new AdopterLoginView(loginViewModel, loginController, navigationController),
                AdopterLoginViewModel.VIEW_NAME
        );
        cards.add(
                new AdminLoginView(
                        adminLoginViewModel,
                        adminLoginController,
                        navigationController
                ),
                AdminLoginViewModel.VIEW_NAME
        );
        cards.add(
                new AdopterSignupView(signupViewModel, signupController, navigationController),
                AdopterSignupViewModel.VIEW_NAME
        );
        cards.add(
                new AddPetView(addPetViewModel, addPetController, navigationController),
                AddPetViewModel.VIEW_NAME
        );
        cards.add(
                new LoggedInView(loggedInViewModel, navigationController),
                LoggedInViewModel.VIEW_NAME
        );
        final AdopterView adopterView =
                new AdopterView(adopterViewModel, applicationFormViewModel, viewManagerModel);
        adopterView.setTrackApplicationController(trackApplicationController);
        adopterView.setCancelApplicationController(cancelApplicationController);

        adopterView.setPetGalleryButtonAction(event -> {

            petGalleryView.setRole(PetGalleryView.Role.ADOPTER);

            petGalleryView.setPortalButtonAction(e ->
                    viewManagerModel.switchTo(
                            adopterViewModel.getViewName()));

            filterPetsController.execute(
                    "Breed", "Size", "Age", "Gender");

            viewManagerModel.switchTo(
                    filterPetsViewModel.getViewName());
        });

        cards.add(adopterView, adopterViewModel.getViewName());
        final ApplicationFormView applicationFormView = new ApplicationFormView(applicationFormViewModel,
                adopterViewModel, viewManagerModel);
        applicationFormView.setSubmitApplicationController(submitApplicationController);
        cards.add(applicationFormView, applicationFormViewModel.getViewName());
        new ViewManager(cards, cardLayout, viewManagerModel);

        // initial gallery load for user role = visitor
        filterPetsController.execute("Breed", "Size", "Age", "Gender");
        petGalleryView.reloadViewModel();


        viewManagerModel.addPropertyChangeListener(evt -> {
            final Object newValue = evt.getNewValue();

            // when login admin is done successfully, direct it to admin pet gallery view
            if (loggedInViewModel.getViewName().equals(newValue)
                    && LoggedInState.ROLE_ADMIN.equals(loggedInViewModel.getState().getRole())) {
                petGalleryView.setRole(PetGalleryView.Role.ADMIN);

                // Opens the admin applications page from the admin gallery.
                petGalleryView.setPortalButtonAction(event -> {
                    if (LoggedInState.ROLE_ADMIN.equals(
                            loggedInViewModel.getState().getRole())) {
                        viewManagerModel.switchTo(ViewApplicationsViewModel.VIEW_NAME);
                        adminApplicationsView.refreshApplications();
                    }
                });

                if (filterPetsController != null) {
                    filterPetsController.execute("Breed", "Size", "Age", "Gender");
                }
                petGalleryView.reloadViewModel();
                viewManagerModel.setState(filterPetsViewModel.getViewName());
                viewManagerModel.firePropertyChanged();
            } else if (loggedInViewModel.getViewName().equals(newValue)
                    && LoggedInState.ROLE_ADOPTER.equals(loggedInViewModel.getState().getRole())) {
                // when adopter signs up or logs in successfully, go straight to the pet gallery
                petGalleryView.setRole(PetGalleryView.Role.ADOPTER);

                // "Adopter Portal" opens the adopter's own page (their applications).
                petGalleryView.setPortalButtonAction(
                        event -> viewManagerModel.switchTo(adopterViewModel.getViewName()));

                if (filterPetsController != null) {
                    filterPetsController.execute("Breed", "Size", "Age", "Gender");
                }
                petGalleryView.reloadViewModel();
                viewManagerModel.setState(filterPetsViewModel.getViewName());
                viewManagerModel.firePropertyChanged();
            } else if (adopterViewModel.getViewName().equals(newValue)) {
                adopterView.refreshApplications();
            } else if (filterPetsViewModel.getViewName().equals(newValue)) {
                // Retrieve the latest pet data when returning to the gallery.
                petGalleryView.refreshPets();
            }
        });

        final JFrame frame = new JFrame("Pet Adoption");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(cards);
        frame.setSize(850, 620);
        // frame.setSize(420, 360);
        frame.setLocationRelativeTo(null);
        viewManagerModel.switchTo(filterPetsViewModel.getViewName());
        frame.setVisible(true);
    }
}
