package app;

import data_access.*;
import entity.Project;
import interface_adapter.ViewManagerModel;
import interface_adapter.browse_community.BrowseCommunityController;
import interface_adapter.browse_community.BrowseCommunityPresenter;
import interface_adapter.browse_community.CommunityViewModel;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.colour_palette.*;
import interface_adapter.create_project.CreateProjectController;
import interface_adapter.create_project.CreateProjectPresenter;
import interface_adapter.create_project.CreateProjectViewModel;
import interface_adapter.draw_shape.DrawShapeController;
import interface_adapter.draw_shape.DrawShapePresenter;
import interface_adapter.draw_shape.DrawShapeViewModel;
import interface_adapter.edit_image.EditImageController;
import interface_adapter.edit_image.EditImagePresenter;
import interface_adapter.export_project.ExportProjectController;
import interface_adapter.export_project.ExportProjectPresenter;
import interface_adapter.free_draw.FreeDrawController;
import interface_adapter.free_draw.FreeDrawPresenter;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.import_image.ImportImageController;
import interface_adapter.import_image.ImportImagePresenter;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.manage_layers.ManageLayersController;
import interface_adapter.manage_layers.ManageLayersPresenter;
import interface_adapter.move_shape.MoveShapeController;
import interface_adapter.move_shape.MoveShapePresenter;
import interface_adapter.move_stroke.MoveStrokeController;
import interface_adapter.move_stroke.MoveStrokePresenter;
import interface_adapter.open_project.OpenProjectController;
import interface_adapter.open_project.OpenProjectPresenter;
import interface_adapter.publish_project.PublishProjectController;
import interface_adapter.publish_project.PublishProjectPresenter;
import interface_adapter.save_project.SaveProjectController;
import interface_adapter.save_project.SaveProjectPresenter;
import interface_adapter.search_for_image.SearchForImageController;
import interface_adapter.search_for_image.SearchForImagePresenter;
import interface_adapter.search_for_image.SearchForImageViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.undo_redo.UndoRedoController;
import interface_adapter.undo_redo.UndoRedoPresenter;
import use_case.browse_community.BrowseCommunityInputBoundary;
import use_case.browse_community.BrowseCommunityInteractor;
import use_case.browse_community.BrowseCommunityOutputBoundary;
import use_case.create_project.CreateProjectInputBoundary;
import use_case.create_project.CreateProjectInteractor;
import use_case.create_project.CreateProjectOutputBoundary;
import use_case.draw_shape.DrawShapeInputBoundary;
import use_case.draw_shape.DrawShapeInteractor;
import use_case.draw_shape.DrawShapeOutputBoundary;
import use_case.edit_image.EditImageInputBoundary;
import use_case.edit_image.EditImageInteractor;
import use_case.edit_image.EditImageOutputBoundary;
import use_case.export_project.ExportProjectInputBoundary;
import use_case.export_project.ExportProjectInteractor;
import use_case.export_project.ExportProjectOutputBoundary;
import use_case.free_draw.FreeDrawInputBoundary;
import use_case.free_draw.FreeDrawInteractor;
import use_case.free_draw.FreeDrawOutputBoundary;
import use_case.generate_palette.GeneratePaletteInputBoundary;
import use_case.generate_palette.GeneratePaletteInteractor;
import use_case.generate_palette.GeneratePaletteOutputBoundary;
import use_case.import_image.ImportImageInputBoundary;
import use_case.import_image.ImportImageInteractor;
import use_case.import_image.ImportImageOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.manage_layers.ManageLayersInputBoundary;
import use_case.manage_layers.ManageLayersInteractor;
import use_case.manage_layers.ManageLayersOutputBoundary;
import use_case.manage_layers.ManageLayersOutputData;
import use_case.move_shape.MoveShapeInputBoundary;
import use_case.move_shape.MoveShapeInteractor;
import use_case.move_shape.MoveShapeOutputBoundary;
import use_case.move_stroke.MoveStrokeInputBoundary;
import use_case.move_stroke.MoveStrokeInteractor;
import use_case.move_stroke.MoveStrokeOutputBoundary;
import use_case.open_project.OpenProjectInputBoundary;
import use_case.open_project.OpenProjectInteractor;
import use_case.open_project.OpenProjectOutputBoundary;
import use_case.publish_project.PublishProjectInputBoundary;
import use_case.publish_project.PublishProjectInteractor;
import use_case.publish_project.PublishProjectOutputBoundary;
import use_case.save_palette.SavePaletteInputBoundary;
import use_case.save_palette.SavePaletteInteractor;
import use_case.save_palette.SavePaletteOutputBoundary;
import use_case.save_project.SaveProjectInputBoundary;
import use_case.save_project.SaveProjectInteractor;
import use_case.save_project.SaveProjectOutputBoundary;
import use_case.search_for_image.SearchForImageInputBoundary;
import use_case.search_for_image.SearchForImageInteractor;
import use_case.search_for_image.SearchForImageOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.undo_redo.EditHistory;
import use_case.undo_redo.UndoRedoInputBoundary;
import use_case.undo_redo.UndoRedoInteractor;
import use_case.undo_redo.UndoRedoOutputBoundary;
import view.*;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Paths;

public class AppBuilder {

    // DAOs
    private final ColorApiDataAccessObject colorApiDAO = new ColorApiDataAccessObject();
    private final CommunitySaveDataAccess communityDAO = new CommunitySaveDataAccess();
    private final ExportProjectDataAccessObject exportDAO = new ExportProjectDataAccessObject();
    private final FileUserDataAccessObject userDAO = new FileUserDataAccessObject(
            Paths.get("local_data", "auth-preview", "users.csv"));
    private final ImageDataAccessObject imageDAO = new ImageDataAccessObject(
            Paths.get("local_data", "projects"));
    private final SavedProjectsDataAccess savedProjectsDAO = new SavedProjectsDataAccess();
    private final SearchForImageDataAccessObject searchImageDAO = new SearchForImageDataAccessObject();

    // User helpers
    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();

    // Etc
    private final EditHistory editHistory = new EditHistory();

    // ViewModels
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final CommunityViewModel communityViewModel = new CommunityViewModel();
    private final CanvasViewModel canvasViewModel = new CanvasViewModel();
    private final ColourPaletteViewModel colourPaletteViewModel = new ColourPaletteViewModel();
    private final CreateProjectViewModel createProjectViewModel = new CreateProjectViewModel();
    private final DrawShapeViewModel drawShapeViewModel = new DrawShapeViewModel();
    private final FreeDrawViewModel freeDrawViewModel = new FreeDrawViewModel();
    private final HomeViewModel homeViewModel = new HomeViewModel();
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final SearchForImageViewModel searchForImageViewModel = new SearchForImageViewModel();
    private final SignupViewModel signupViewModel = new SignupViewModel();

    // Views
    private final ViewManager viewManager = new ViewManager(viewManagerModel);
    private CanvasView canvasView;
    private CommunityView communityView;
    private HomeView homeView;

    // shared Controllers / Presenter
    private LogoutController logoutController;
    private OpenProjectController openProjectController;
    private OpenProjectPresenter openProjectPresenter;
    private ManageLayersOutputBoundary manageLayersPresenter;

    // Log in, Sign up
    public AppBuilder addLoginViewAndUseCase() {
        LoginOutputBoundary presenter = new LoginPresenter(
                loginViewModel, homeViewModel, viewManagerModel, userDAO
        );
        LoginInputBoundary interactor = new LoginInteractor(
                userDAO, hasher, userDAO, presenter
        );
        LoginController controller = new LoginController(interactor);
        LoginView loginView = new LoginView(loginViewModel, controller);

        loginView.setSignupAction(() -> {
            signupViewModel.getState().setErrorMessage("");
            signupViewModel.notifyStateChanged();
            viewManagerModel.setState(SignupViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });

        viewManager.addView(LoginViewModel.VIEW_NAME, loginView);
        return this;
    }

    public AppBuilder addSignupViewAndUseCase() {
        SignupOutputBoundary presenter = new SignupPresenter(
                signupViewModel, loginViewModel, viewManagerModel
        );
        SignupInputBoundary interactor = new SignupInteractor(
                userDAO, hasher, presenter
        );
        SignupController controller = new SignupController(interactor);
        SignupView signupView = new SignupView(signupViewModel, controller, viewManagerModel);
        viewManager.addView(SignupViewModel.VIEW_NAME, signupView);
        return this;
    }

    // Home View
    public AppBuilder addHomeView() {
        homeView = new HomeView(homeViewModel);
        viewManager.addView(HomeViewModel.VIEW_NAME, homeView);
        return this;
    }

    public AppBuilder addOpenProjectView() {
        openProjectPresenter = new OpenProjectPresenter(
                homeViewModel, canvasViewModel, freeDrawViewModel, viewManagerModel);
        OpenProjectInputBoundary interactor = new OpenProjectInteractor(
                savedProjectsDAO, openProjectPresenter, userDAO);
        openProjectController = new OpenProjectController(interactor);

        homeView.setOpenProjectAction(projectId -> {
            editHistory.clear();
            openProjectController.execute(projectId);
        });

        homeViewModel.addListener(() -> {
            if (homeViewModel.getState().getUser() != null
                    && HomeViewModel.VIEW_NAME.equals(viewManagerModel.getCurrentViewName())) {
                communityViewModel.getState().setUser(homeViewModel.getState().getUser());
            }
        });
        return this;
    }

    public AppBuilder addCreateProjectViewAndUseCase() {
        homeView.setCreateProjectAction(() -> {
            if (userDAO.getCurrentUser() == null) {
                return;
            }
            editHistory.clear();

            Window owner = SwingUtilities.getWindowAncestor(homeView);
            JDialog dialog = new JDialog(owner, "Create Project", Dialog.ModalityType.APPLICATION_MODAL);
            CreateProjectViewModel createModel = new CreateProjectViewModel();

            CreateProjectOutputBoundary presenter = new CreateProjectPresenter(createModel) {
                @Override
                public void prepareSuccessView(use_case.create_project.CreateProjectOutputData data) {
                    super.prepareSuccessView(data);
                    entity.Project project = savedProjectsDAO.getCurrentProject();
                    savedProjectsDAO.markDirty(project.getId());
                    dialog.dispose();
                    openProjectPresenter.prepareSuccessView(
                            new use_case.open_project.OpenProjectOutputData(project));
                }
            };

            CreateProjectInputBoundary interactor = new CreateProjectInteractor(
                    savedProjectsDAO, presenter, userDAO);
            CreateProjectController controller = new CreateProjectController(interactor);

            dialog.setContentPane(new CreateProjectView(controller, createModel));
            dialog.setSize(460, 300);
            dialog.setLocationRelativeTo(owner);
            dialog.setVisible(true);
        });
        return this;
    }

    public AppBuilder addCommunityViewAndUseCase() {
        BrowseCommunityOutputBoundary presenter = new BrowseCommunityPresenter(communityViewModel);
        BrowseCommunityInputBoundary interactor = new BrowseCommunityInteractor(
                communityDAO, presenter, userDAO);
        BrowseCommunityController controller = new BrowseCommunityController(interactor);

        communityView = new CommunityView(communityViewModel);
        communityView.setBrowseCommunityController(controller);
        communityView.setViewManagerModel(viewManagerModel);
        communityView.setLogoutAction(() -> handleLogout(communityView));

        viewManager.addView(CommunityViewModel.VIEW_NAME, communityView);

        homeView.setCommunityAction(() -> {
            communityViewModel.getState().setUser(userDAO.getCurrentUser());
            controller.loadCommunity();
            viewManagerModel.setState(CommunityViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });
        return this;
    }

    public AppBuilder addLogoutUseCase() {
        LogoutOutputBoundary presenter = new LogoutPresenter(
                loginViewModel, homeViewModel, viewManagerModel);
        LogoutInputBoundary interactor = new LogoutInteractor(userDAO, presenter);
        logoutController = new LogoutController(interactor);

        homeView.setLogoutAction(() -> handleLogout(homeView));
        return this;
    }

    private void handleLogout(Component parent) {
        if (logoutController == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                parent,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            editHistory.clear();
            logoutController.execute();
        }
    }

    // Canvas
    public AppBuilder addCanvasView() {
        canvasView = new CanvasView(
                canvasViewModel,
                freeDrawViewModel,
                drawShapeViewModel,
                colourPaletteViewModel,
                searchForImageViewModel,
                viewManagerModel);

        canvasView.setHomeAction(() -> {
            editHistory.clear();
            if (openProjectController != null) {
                openProjectController.refreshProjects();
            }
        });

        viewManager.addView(CanvasViewModel.VIEW_NAME, canvasView);
        return this;
    }

    public AppBuilder addFreeDrawUseCase() {
        FreeDrawOutputBoundary presenter = new FreeDrawPresenter(freeDrawViewModel, canvasViewModel);
        FreeDrawInputBoundary interactor = new FreeDrawInteractor(savedProjectsDAO, presenter, editHistory);
        canvasView.setFreeDrawController(new FreeDrawController(interactor));
        return this;
    }

    public AppBuilder addDrawShapeUseCase() {
        DrawShapeOutputBoundary presenter = new DrawShapePresenter(drawShapeViewModel, canvasViewModel);
        DrawShapeInputBoundary interactor = new DrawShapeInteractor(savedProjectsDAO, presenter, editHistory);
        canvasView.setDrawShapeController(new DrawShapeController(interactor));
        return this;
    }

    public AppBuilder addMoveShapeUseCase() {
        MoveShapeOutputBoundary presenter = new MoveShapePresenter(drawShapeViewModel, canvasViewModel);
        MoveShapeInputBoundary interactor = new MoveShapeInteractor(savedProjectsDAO, presenter, editHistory);
        canvasView.setMoveShapeController(new MoveShapeController(interactor));
        return this;
    }

    public AppBuilder addMoveStrokeUseCase() {
        MoveStrokeOutputBoundary presenter = new MoveStrokePresenter(freeDrawViewModel, canvasViewModel);
        MoveStrokeInputBoundary interactor = new MoveStrokeInteractor(savedProjectsDAO, presenter);
        canvasView.setMoveStrokeController(new MoveStrokeController(interactor));
        return this;
    }

    public AppBuilder addEditImageUseCase() {
        EditImageOutputBoundary presenter = new EditImagePresenter(canvasViewModel);
        EditImageInputBoundary interactor = new EditImageInteractor(savedProjectsDAO, presenter, editHistory);
        canvasView.setEditImageController(new EditImageController(interactor));
        return this;
    }

    public AppBuilder addImportImageUseCase() {
        ImportImageOutputBoundary presenter = new ImportImagePresenter(canvasViewModel);
        ImportImageInputBoundary interactor = new ImportImageInteractor(
                imageDAO, savedProjectsDAO, searchImageDAO, editHistory, presenter);
        canvasView.setImportImageController(new ImportImageController(interactor));
        return this;
    }

    public AppBuilder addSearchForImageUseCase() {
        SearchForImageOutputBoundary presenter = new SearchForImagePresenter(searchForImageViewModel);
        SearchForImageInputBoundary interactor = new SearchForImageInteractor(searchImageDAO, presenter);
        canvasView.setSearchForImageController(new SearchForImageController(interactor));
        return this;
    }

    public AppBuilder addManageLayersUseCase() {
        manageLayersPresenter = new ManageLayersPresenter(canvasViewModel);
        ManageLayersInputBoundary interactor = new ManageLayersInteractor(savedProjectsDAO, editHistory, manageLayersPresenter);
        canvasView.setManageLayersController(new ManageLayersController(interactor));
        return this;
    }

    public AppBuilder addColourPaletteUseCases() {
        GeneratePaletteOutputBoundary generatePresenter = new GeneratePalettePresenter(colourPaletteViewModel);
        GeneratePaletteInputBoundary generateInteractor = new GeneratePaletteInteractor(colorApiDAO, generatePresenter);
        canvasView.setGeneratePaletteController(new GeneratePaletteController(generateInteractor));

        SavePaletteOutputBoundary savePresenter = new SavePalettePresenter(colourPaletteViewModel);
        SavePaletteInputBoundary saveInteractor = new SavePaletteInteractor(savedProjectsDAO, savePresenter);
        canvasView.setSavePaletteController(new SavePaletteController(saveInteractor));
        return this;
    }

    public AppBuilder addUndoRedoUseCase() {
        UndoRedoOutputBoundary presenter = new UndoRedoPresenter(canvasViewModel);
        UndoRedoInputBoundary interactor = new UndoRedoInteractor(editHistory, presenter);
        canvasView.setUndoRedoController(new UndoRedoController(interactor));

        editHistory.addListener(() -> {
            CanvasState state = canvasViewModel.getState();
            state.setCanUndo(editHistory.canUndo());
            state.setCanRedo(editHistory.canRedo());

            Project project = savedProjectsDAO.getCurrentProject();
            if (project != null && project.getCanvas() != null) {
                if (editHistory.canUndo() || editHistory.canRedo()) {
                    savedProjectsDAO.markDirty(project.getId());
                }

                String selectedName = state.getSelectedLayerName();
                boolean selectionExists = project.getCanvas().getLayers()
                        .stream()
                        .anyMatch(layer -> layer.getName().equals(selectedName));

                if (manageLayersPresenter != null) {
                    manageLayersPresenter.prepareSuccessView(
                            new ManageLayersOutputData(
                                    project.getCanvas(),
                                    selectionExists ? selectedName : null
                            )
                    );
                } else {
                    canvasViewModel.notifyStateChanged();
                }
            } else {
                canvasViewModel.notifyStateChanged();
            }
        });
        return this;
    }

    public AppBuilder addSaveProjectUseCase() {
        SaveProjectOutputBoundary presenter = new SaveProjectPresenter(canvasViewModel);
        SaveProjectInputBoundary interactor = new SaveProjectInteractor(savedProjectsDAO, presenter);
        canvasView.setSaveProjectController(new SaveProjectController(interactor));
        return this;
    }

    public AppBuilder addExportProjectUseCase() {
        ExportProjectOutputBoundary presenter = new ExportProjectPresenter(canvasViewModel);
        ExportProjectInputBoundary interactor = new ExportProjectInteractor(exportDAO, savedProjectsDAO, presenter);
        canvasView.setExportProjectController(new ExportProjectController(interactor));
        return this;
    }

    public AppBuilder addPublishProjectUseCase() {
        PublishProjectOutputBoundary presenter = new PublishProjectPresenter(canvasViewModel);
        PublishProjectInputBoundary interactor = new PublishProjectInteractor(
                savedProjectsDAO, communityDAO, presenter, userDAO);
        canvasView.setPublishProjectController(new PublishProjectController(interactor));
        return this;
    }

    public JFrame build() {
        viewManagerModel.addListener(() -> {
            if (HomeViewModel.VIEW_NAME.equals(viewManagerModel.getCurrentViewName())
                    && openProjectController != null
                    && userDAO.getCurrentUser() != null) {
                openProjectController.refreshProjects();
            }
        });

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        JFrame application = new JFrame("Collagen / CollageLab");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(viewManager);
        application.setPreferredSize(new Dimension(1200, 800));
        application.pack();
        application.setLocationRelativeTo(null);
        return application;
    }
}