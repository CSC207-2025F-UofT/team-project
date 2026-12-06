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
import frameworks.data_access.FileAdminDataAccessObject;
import frameworks.data_access.FileAdopterDataAccessObject;
import frameworks.data_access.FilePetDataAccessObject;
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
import use_case.filter_pets.FilterPetsDataAccessInterface;
import use_case.filter_pets.FilterPetsInputBoundary;
import use_case.filter_pets.FilterPetsInteractor;
import use_case.PasswordHasher;
import use_case.add_pet.AddPetDataAccessInterface;
import use_case.add_pet.AddPetInteractor;
import use_case.adopter_login.AdopterLoginDataAccessInterface;
import use_case.adopter_login.AdopterLoginInteractor;
import use_case.adopter_signup.AdopterSignupDataAccessInterface;
import use_case.adopter_signup.AdopterSignupInteractor;
import use_case.admin_login.AdminLoginInteractor;
import use_case.cancel_application.CancelApplicationInteractor;
import use_case.submit_application.SubmitApplicationInteractor;
import use_case.track_application.TrackApplicationInteractor;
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
import interface_adapter.view_applications.ViewApplicationsController;
import interface_adapter.view_applications.ViewApplicationsPresenter;
import interface_adapter.view_applications.ViewApplicationsViewModel;
import interface_adapter.review_application.ReviewApplicationController;
import interface_adapter.review_application.ReviewApplicationPresenter;
import interface_adapter.review_application.ReviewApplicationViewModel;
import use_case.view_applications.ViewApplicationsInteractor;
import use_case.review_application.ReviewApplicationInteractor;
import frameworks.configuration.ApplicationInitializer;
import use_case.remove_pet.RemovePetDataAccessInterface;

/**
 * Builds all the objects and connects them. This is the only class that
 * knows about every layer.
 */
public final class Main {
    private static final String ADOPTERS_FILE = "adopters.csv";
    private static final String ADMIN_FILE = "admin.txt";
    private static final String PETS_FILE = "pets.csv";
    /** Used only the first time, to create admin.txt. Change it before the demo. */
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    /** true = store adopters and pets on the AWS backend; false = use the local CSV files. */
    private static final boolean USE_API = true;
    private static final String API_BASE_URL =
            "https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev";

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::buildAndShow);
    }

    private static void buildAndShow() {
        // Outer layer: storage + hashing
        final PasswordHasher hasher = new Sha256PasswordHasher();
        final FileAdminDataAccessObject adminDao =
                new FileAdminDataAccessObject(ADMIN_FILE, DEFAULT_ADMIN_PASSWORD, hasher);

        // Adopters and pets: AWS backend when USE_API is true, local CSV files otherwise.
        final AdopterSignupDataAccessInterface signupDao;
        final AdopterLoginDataAccessInterface loginDao;
        final AddPetDataAccessInterface petDao;
        final RemovePetDataAccessInterface removePetDao;
        final FilterPetsDataAccessInterface filterPetsDao;
        final Function<String, Pet> petLookup;
        final ApiClient apiClient = new ApiClient(API_BASE_URL);
        if (USE_API) {
            final ApiAdopterDataAccessObject apiAdopterDao = new ApiAdopterDataAccessObject(apiClient);
            final ApiPetDataAccessObject apiPetDao = new ApiPetDataAccessObject(apiClient);
            signupDao = apiAdopterDao;
            loginDao = apiAdopterDao;
            petDao = apiPetDao;
            removePetDao = apiPetDao;
            filterPetsDao = apiPetDao;
            petLookup = apiPetDao::get;
        }
        else {
            final FileAdopterDataAccessObject fileAdopterDao = new FileAdopterDataAccessObject(ADOPTERS_FILE);
            final FilePetDataAccessObject filePetDao = new FilePetDataAccessObject(PETS_FILE);
            signupDao = fileAdopterDao;
            loginDao = fileAdopterDao;
            petDao = filePetDao;
            removePetDao = filePetDao;
            filterPetsDao = filePetDao;
            petLookup = filePetDao::get;
        }

        // Application DAO: Currently only supports API storage
        // TODO: Implement FileApplicationDataAccessObject
        final ApiApplicationDataAccessObject applicationDao = new ApiApplicationDataAccessObject(apiClient);

        // View models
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
                new AdopterSignupInteractor(signupDao,
                        new AdopterSignupPresenter(viewManagerModel, signupViewModel, loginViewModel),
                        hasher));
        final AdopterLoginController loginController = new AdopterLoginController(
                new AdopterLoginInteractor(loginDao,
                        new AdopterLoginPresenter(viewManagerModel, loginViewModel, loggedInViewModel,
                                adopterViewModel), hasher));
        final AdminLoginController adminLoginController = new AdminLoginController(
                new AdminLoginInteractor(adminDao,
                        new AdminLoginPresenter(viewManagerModel, adminLoginViewModel, loggedInViewModel),
                        hasher));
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

        final PetGalleryView petGalleryView = new PetGalleryView();
        petGalleryView.setFilterPetsController(filterPetsController);
        petGalleryView.setFilterPetsViewModel(filterPetsViewModel);
        ApplicationInitializer.connectRemovePet(petGalleryView, removePetDao);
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

        cards.add(new RoleSelectView(navigationController), RoleSelectViewModel.VIEW_NAME);
        cards.add(new AdopterLoginView(loginViewModel, loginController, navigationController),
                AdopterLoginViewModel.VIEW_NAME);
        cards.add(new AdopterSignupView(signupViewModel, signupController, navigationController),
                AdopterSignupViewModel.VIEW_NAME);
        cards.add(new AdminLoginView(adminLoginViewModel, adminLoginController, navigationController),
                AdminLoginViewModel.VIEW_NAME);
        cards.add(new AddPetView(addPetViewModel, addPetController, navigationController),
                AddPetViewModel.VIEW_NAME);
        cards.add(new LoggedInView(loggedInViewModel, navigationController), LoggedInViewModel.VIEW_NAME);
        final AdopterView adopterView = new AdopterView(adopterViewModel, applicationFormViewModel, viewManagerModel);
        adopterView.setTrackApplicationController(trackApplicationController);
        adopterView.setCancelApplicationController(cancelApplicationController);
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
            } else if (adopterViewModel.getViewName().equals(newValue)) {
                adopterView.refreshApplications();
            } else if (filterPetsViewModel.getViewName().equals(newValue)) {
                // Refresh the gallery view when returning to it after navigating to another screen.
                petGalleryView.reloadViewModel();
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
