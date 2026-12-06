//package app;
//
//import data_access.*;
//import interface_adapter.draw_shape.*;
//import interface_adapter.move_shape.*;
//import interface_adapter.move_stroke.*;
//import interface_adapter.colour_palette.*;
//import interface_adapter.search_for_image.*;
//import use_case.draw_shape.*;
//import use_case.move_shape.*;
//import use_case.move_stroke.*;
//import use_case.generate_palette.*;
//import use_case.save_palette.*;
//import use_case.search_for_image.*;
//import entity.Project;
//import entity.User;
//import interface_adapter.*;
//import interface_adapter.home.*;
//import interface_adapter.canvas.CanvasViewModel;
//import interface_adapter.create_project.*;
//import interface_adapter.free_draw.*;
//import interface_adapter.import_image.*;
//import interface_adapter.login.*;
//import interface_adapter.logout.*;
//import interface_adapter.manage_layers.*;
//import interface_adapter.open_project.*;
//import interface_adapter.save_project.*;
//import use_case.create_project.*;
//import use_case.free_draw.*;
//import use_case.import_image.*;
//import use_case.login.LoginInteractor;
//import use_case.logout.LogoutInteractor;
//import use_case.manage_layers.*;
//import use_case.open_project.*;
//import use_case.save_project.*;
//import use_case.undo_redo.EditHistory;
//import view.*;
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.*;
//import java.nio.file.Paths;
//import java.util.function.BooleanSupplier;
//import java.util.function.Consumer;
//import java.util.function.IntSupplier;
//
///** Shared login -> Home -> Create/Open -> Canvas -> Save integration entry point. */
//public class ProjectWorkbenchMain {
//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(ProjectWorkbenchMain::createWindow);
//    }
//
//    private static void createWindow() {
//        FileUserDataAccessObject users = new FileUserDataAccessObject(
//                Paths.get("local_data", "auth-preview", "users.csv"));
//        Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
//        if (users.findByEmail("demo@example.com") == null) {
//            users.save(new User("demo-user", "Demo User", "demo@example.com",
//                    hasher.hash("DemoPassword123")));
//        }
//
//        SavedProjectsDataAccess projects = new SavedProjectsDataAccess();
//        SaveProjectDataAccessInterface saveAccess = projects;
//        HomeViewModel homeModel = new HomeViewModel();
//        CanvasViewModel canvasModel = new CanvasViewModel();
//        canvasModel.getState().setCanvasWidth(800);
//        canvasModel.getState().setCanvasHeight(600);
//        canvasModel.getState().setCanvasColour(Color.WHITE);
//        FreeDrawViewModel drawModel = new FreeDrawViewModel();
//        ViewManagerModel views = new ViewManagerModel();
//        EditHistory history = new EditHistory();
//        HomeView home = new HomeView(homeModel);
//        DrawShapeViewModel shapeModel = new DrawShapeViewModel();
//        ColourPaletteViewModel paletteModel = new ColourPaletteViewModel();
//        SearchForImageViewModel searchModel = new SearchForImageViewModel();
//        SearchForImageDataAccessObject searchDAO = new SearchForImageDataAccessObject();
//        CanvasView canvas = new CanvasView(canvasModel, drawModel, shapeModel, paletteModel, searchModel, views);
//        JFrame frame = new JFrame("Collage App — Project Workspace");
//
//        OpenProjectPresenter openPresenter = new OpenProjectPresenter(homeModel, canvasModel, drawModel, views) {
//            @Override public void prepareSuccessView(OpenProjectOutputData data) {
//                history.clear();
//                super.prepareSuccessView(data);
//                drawModel.getState().setHasUnsavedChanges(saveAccess.needsSaving(data.projectId));
//            }
//        };
//        OpenProjectController openController = new OpenProjectController(
//                new OpenProjectInteractor(projects, openPresenter, users));
//
//        SaveProjectPresenter savePresenter = new SaveProjectPresenter(canvasModel) {
//            @Override public void prepareSuccessView(SaveProjectOutputData data) {
//                drawModel.getState().setHasUnsavedChanges(false);
//                super.prepareSuccessView(data);
//                openController.refreshProjects();
//            }
//        };
//        SaveProjectController saveController = new SaveProjectController(
//                new SaveProjectInteractor(saveAccess, savePresenter));
//        canvas.setSaveProjectController(saveController);
//
//        // This callback updates display data after an edit; the entity remains in the shared DAO.
//        Runnable edited = () -> {
//            Project project = projects.getCurrentProject();
//            if (project != null) {
//                saveAccess.markDirty(project.getId());
//                openPresenter.display(new OpenProjectOutputData(project));
//                drawModel.getState().setHasUnsavedChanges(true);
//            }
//        };
//        FreeDrawPresenter drawPresenter = new FreeDrawPresenter(drawModel, canvasModel) {
//            @Override public void prepareSuccessView(FreeDrawOutputData data) {
//                super.prepareSuccessView(data);
//                edited.run();
//            }
//        };
//        canvas.setFreeDrawController(new FreeDrawController(new FreeDrawInteractor(projects, drawPresenter)));
//        ImportImagePresenter importPresenter = new ImportImagePresenter(canvasModel) {
//            @Override public void prepareSuccessView(ImportImageOutputData data) { edited.run(); }
//        };
//        canvas.setImportImageController(new ImportImageController(new ImportImageInteractor(
//                new ImageDataAccessObject(Paths.get("local_data", "projects")), projects, searchDAO, history, importPresenter)));
//        ManageLayersPresenter layersPresenter = new ManageLayersPresenter(canvasModel) {
//            @Override public void prepareSuccessView(ManageLayersOutputData data) { edited.run(); }
//        };
//        canvas.setManageLayersController(new ManageLayersController(
//                new ManageLayersInteractor(projects, history, layersPresenter)));
//
//        canvas.setSearchForImageController(new SearchForImageController(
//                new SearchForImageInteractor(searchDAO, new SearchForImagePresenter(searchModel))));
//        canvas.setDrawShapeController(new DrawShapeController(new DrawShapeInteractor(projects,
//                new DrawShapePresenter(shapeModel, canvasModel) {
//                    @Override public void prepareSuccessView(DrawShapeOutputData data) {
//                        super.prepareSuccessView(data);
//                        edited.run();
//                    }
//                })));
//        canvas.setMoveShapeController(new MoveShapeController(new MoveShapeInteractor(projects,
//                new MoveShapePresenter(shapeModel, canvasModel) {
//                    @Override public void prepareSuccessView(MoveShapeOutputData data) {
//                        super.prepareSuccessView(data);
//                        edited.run();
//                    }
//                })));
//        canvas.setMoveStrokeController(new MoveStrokeController(new MoveStrokeInteractor(projects,
//                new MoveStrokePresenter(drawModel, canvasModel) {
//                    @Override public void prepareSuccessView(MoveStrokeOutputData data) {
//                        super.prepareSuccessView(data);
//                        edited.run();
//                    }
//                })));
//        canvas.setGeneratePaletteController(new GeneratePaletteController(new GeneratePaletteInteractor(
//                new ColorApiDataAccessObject(), new GeneratePalettePresenter(paletteModel))));
//        canvas.setSavePaletteController(new SavePaletteController(new SavePaletteInteractor(projects,
//                new SavePalettePresenter(paletteModel))));
//
//        BooleanSupplier canLeave = () -> canLeaveProject(projects, saveController::execute,
//                () -> JOptionPane.showConfirmDialog(frame,
//                        "This project has unsaved changes. Save before continuing?",
//                        "Unsaved changes", JOptionPane.YES_NO_CANCEL_OPTION));
//        home.setOpenProjectAction(id -> {
//            if (canLeave.getAsBoolean()) { openController.execute(id); }
//        });
//        canvas.setHomeAction(() -> showHomeIfAllowed(canLeave, openController, views));
//
//        home.setCreateProjectAction(() -> {
//            if (users.getCurrentUser() == null || !canLeave.getAsBoolean()) { return; }
//            JDialog dialog = new JDialog(frame, "Create Project", true);
//            CreateProjectViewModel createModel = new CreateProjectViewModel();
//            CreateProjectPresenter createPresenter = new CreateProjectPresenter(createModel) {
//                @Override public void prepareSuccessView(CreateProjectOutputData data) {
//                    super.prepareSuccessView(data);
//                    Project project = projects.getCurrentProject();
//                    saveAccess.markDirty(project.getId());
//                    dialog.dispose();
//                    openPresenter.prepareSuccessView(new OpenProjectOutputData(project));
//                }
//            };
//            CreateProjectController controller = new CreateProjectController(
//                    new CreateProjectInteractor(projects, createPresenter, users));
//            dialog.setContentPane(new CreateProjectView(controller, createModel));
//            dialog.setSize(460, 300);
//            dialog.setLocationRelativeTo(frame);
//            dialog.setVisible(true);
//        });
//
//        LoginViewModel loginModel = new LoginViewModel();
//        LoginPresenter loginPresenter = new LoginPresenter(loginModel, homeModel, views, users) {
//            @Override public void prepareSuccessView(use_case.login.LoginOutputData data) {
//                super.prepareSuccessView(data);
//                openController.refreshProjects();
//            }
//        };
//        LoginController loginController = new LoginController(
//                new LoginInteractor(users, hasher, users, loginPresenter));
//        LogoutController logoutController = new LogoutController(new LogoutInteractor(users,
//                new LogoutPresenter(loginModel, homeModel, views)));
//        home.setLogoutAction(() -> {
//            if (canLeave.getAsBoolean()) {
//                projects.setCurrentProject(null);
//                history.clear();
//                homeModel.getState().setSavedProjects(java.util.Collections.emptyList());
//                logoutController.execute();
//            }
//        });
//
//        ViewManager manager = new ViewManager(views);
//        manager.addView(LoginViewModel.VIEW_NAME, new LoginView(loginModel, loginController));
//        manager.addView(HomeViewModel.VIEW_NAME, home);
//        manager.addView(CanvasViewModel.VIEW_NAME, canvas);
//        views.setState(LoginViewModel.VIEW_NAME);
//        views.notifyViewChanged();
//        frame.setContentPane(manager);
//        frame.setSize(1200, 800);
//        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
//        frame.addWindowListener(new WindowAdapter() {
//            @Override public void windowClosing(WindowEvent event) {
//                if (canLeave.getAsBoolean()) { frame.dispose(); }
//            }
//        });
//        frame.setLocationRelativeTo(null);
//        frame.setVisible(true);
//    }
//    /** Checks pending edits before Home, Open, Create, Logout, or closing the window. */
//    static boolean canLeaveProject(SavedProjectsDataAccess projects, Consumer<String> saveProject,
//            IntSupplier confirm) {
//        Project project = projects.getCurrentProject();
//        if (project == null || !projects.needsSaving(project.getId())) {
//            return true;
//        }
//        int answer = confirm.getAsInt();
//        if (answer == JOptionPane.YES_OPTION) {
//            saveProject.accept(project.getId());
//            // A failed Save leaves the project dirty and keeps the user in the editor.
//            return !projects.needsSaving(project.getId());
//        }
//        if (answer == JOptionPane.NO_OPTION) {
//            // Drop cached edits so reopening loads the last saved version from disk.
//            projects.unloadProject(project.getId());
//            return true;
//        }
//        return false;
//    }
//
//    static void showHomeIfAllowed(BooleanSupplier canLeave, OpenProjectController openController,
//            ViewManagerModel views) {
//        if (!canLeave.getAsBoolean()) {
//            return;
//        }
//        openController.refreshProjects();
//        views.setState(HomeViewModel.VIEW_NAME);
//        views.notifyViewChanged();
//    }
//
//}
