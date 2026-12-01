package app;

import data_access.InMemoryTaskDataAccess;
import data_access.InMemoryUserDataAccess;
import data_access.NagerDateHolidayService;
import data_access.NagerDateHolidayService;
import data_access.CommentService;
import entity.StudentTask;
import entity.StudentUserFactory;
import entity.DifficultyLevel;
import entity.StudentTaskFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.delete_task.DeleteTaskController;
import interface_adapter.delete_task.DeleteTaskPresenter;
import interface_adapter.delete_task.DeleteTaskViewModel;
import interface_adapter.create_task.CreateTaskController;
import interface_adapter.create_task.CreateTaskPresenter;
import interface_adapter.create_task.CreateTaskViewModel;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskPresenter;
import interface_adapter.edit_task.EditTaskViewModel;
import interface_adapter.sign_up.SignUpController;
import interface_adapter.sign_up.SignUpPresenter;
import interface_adapter.sign_up.SignUpViewModel;
import interface_adapter.welcome.WelcomeViewModel;
import interface_adapter.monitoring.MonitoringController;
import interface_adapter.monitoring.MonitoringPresenter;
import interface_adapter.monitoring.MonitoringViewModel;
import use_case.create_task.CreateTaskInteractor;
import use_case.edit_task.EditTaskInteractor;
import use_case.edit_task.EditTaskOutputData;
import use_case.delete_task.DeleteTaskInteractor;
import use_case.sign_up.SignUpInteractor;
import use_case.monitoring.HolidayService;
import use_case.monitoring.MonitoringInteractor;
import use_case.monitoring.AiCommentService;
import view.SignUpView;
import view.DeleteTaskView;
import view.TaskListView;
import view.ViewManager;
import view.WelcomeView;
import view.MonitoringView;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class AppBuilder {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private static final String SAMPLE_TASKS = "sample tasks";
    // TODO: Replace with the real Login view's name when the Login use case is integrated.
    private static final String LOGIN_VIEW_NAME = "login";

    private static final String MONITORING = "monitoring";

    public AppBuilder() {
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
        WelcomeView welcome = new WelcomeView(
                () -> show(SignUpViewModel.VIEW_NAME),
                () -> show(LOGIN_VIEW_NAME));

        // TODO: This Open sample tasks is just for demo and testing, it should be removed after the user is
        //  able to enter the actual task lists.
        JButton openTasks = new JButton("Open sample tasks");
        openTasks.addActionListener(event -> show(SAMPLE_TASKS));
        openTasks.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcome.add(openTasks);


        JButton openMonitoring = new JButton("Open monitoring");
        openMonitoring.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcome.add(openMonitoring);
        cardPanel.add(welcome, WelcomeViewModel.VIEW_NAME);

        // This branch has no login or persistent task list yet.
        int sampleUserId = 1;
        LocalDate today = LocalDate.now();
        StudentTaskFactory sampleTaskFactory = new StudentTaskFactory(1, sampleUserId);
        List<StudentTask> samples = List.of(
                sampleTaskFactory.createStudentTask("Finish CSC207 MVP", "Review the edit flow",
                        today.plusDays(7), 10, (byte) 20, DifficultyLevel.AVERAGE),
                sampleTaskFactory.createStudentTask("Write unit tests", "", today.plusDays(3),
                        3, (byte) 0, DifficultyLevel.EASY));

        // TODO: The DAO should be replaced with the real DAO after it is implemented.
        InMemoryTaskDataAccess dao = new InMemoryTaskDataAccess(samples);
        // TODO: In the real DAO, read the country from the authenticated user's saved profile.
        dao.registerUser(sampleUserId, "CA");

        EditTaskViewModel editTaskViewModel = new EditTaskViewModel();
        EditTaskPresenter editTaskPresenter = new EditTaskPresenter(editTaskViewModel);
        EditTaskInteractor editTaskInteractor = new EditTaskInteractor(dao, editTaskPresenter);
        EditTaskController editTaskController = new EditTaskController(editTaskInteractor);

        // TODO: Replace this in-memory store with the shared persistent user DAO.
        // Initialize exactly one user factory from the saved next user ID.
        InMemoryUserDataAccess userDao = new InMemoryUserDataAccess();
        StudentUserFactory userFactory = new StudentUserFactory(userDao.getNextUniqueId());
        SignUpViewModel signUpViewModel = new SignUpViewModel();
        SignUpPresenter signUpPresenter = new SignUpPresenter(signUpViewModel);
        SignUpInteractor signUpInteractor = new SignUpInteractor(userDao, signUpPresenter, userFactory);
        SignUpController signUpController = new SignUpController(signUpInteractor);
        SignUpView signUpView = new SignUpView(
                signUpController, signUpViewModel, viewManagerModel, LOGIN_VIEW_NAME);
        cardPanel.add(signUpView, SignUpViewModel.VIEW_NAME);

        // TODO: Replace this temporary page with the Login View and its use case.
        // Pass the same userDao instance to the Login interactor so it can read registered users.
        cardPanel.add(createLoginPlaceholder(), LOGIN_VIEW_NAME);

        // Keep this chain when the real main view replaces the temporary task list.
        // Edit and Delete must both use the same task DAO.
        DeleteTaskViewModel deleteTaskViewModel = new DeleteTaskViewModel();
        DeleteTaskPresenter deleteTaskPresenter = new DeleteTaskPresenter(deleteTaskViewModel);
        DeleteTaskInteractor deleteTaskInteractor = new DeleteTaskInteractor(dao, deleteTaskPresenter);
        DeleteTaskController deleteTaskController = new DeleteTaskController(deleteTaskInteractor);
        DeleteTaskView deleteTaskView = new DeleteTaskView(deleteTaskController, deleteTaskViewModel);

        CreateTaskViewModel createTaskViewModel = new CreateTaskViewModel();
        CreateTaskPresenter createTaskPresenter = new CreateTaskPresenter(createTaskViewModel);
        CreateTaskInteractor createTaskInteractor = new CreateTaskInteractor(dao, createTaskPresenter, sampleTaskFactory);
        CreateTaskController createTaskController = new CreateTaskController(createTaskInteractor);

        HolidayService holidayService = new NagerDateHolidayService();
        AiCommentService aiCommentService = new CommentService();
        MonitoringViewModel monitoringViewModel = new MonitoringViewModel();
        MonitoringPresenter monitoringPresenter = new MonitoringPresenter(monitoringViewModel);
        MonitoringInteractor monitoringInteractor = new MonitoringInteractor(dao, holidayService, aiCommentService, monitoringPresenter);
        MonitoringController monitoringController = new MonitoringController(monitoringInteractor);
        MonitoringView monitoringView = new MonitoringView(monitoringController, monitoringViewModel, sampleUserId);

        // TODO: After sign-in, use the authenticated user's ID to load their tasks from
        //  the shared DAO. Populate the task list with those results and remove the sample data.
        List<EditTaskOutputData> rows = samples.stream().map(task -> new EditTaskOutputData(
                task.getUniqueTaskId(), task.getUniqueUserId(), task.getTitle(), task.getDescription(),
                task.getDeadline(), task.getEstimatedHoursToCompleteTask(), task.getCompletionProgress(),
                task.getDifficultyLevel())).collect(Collectors.toList());

        // TODO: Register the main view in cardPanel under its own view name and navigate
        //  there after sign-in. Then remove the sample button, this TaskListView registration,
        //  and the SAMPLE_TASKS constant.
        cardPanel.add(new TaskListView(
                sampleUserId,
                rows,
                editTaskController,
                editTaskViewModel,
                createTaskController,
                createTaskViewModel,
                deleteTaskView
        ), SAMPLE_TASKS);

        cardPanel.add(monitoringView, MONITORING);

        openMonitoring.addActionListener(event -> {
            monitoringView.loadTasks();
            show(MONITORING);
        });
    }

    private void show(String name) {
        viewManagerModel.setState(name);
        viewManagerModel.notifyViewChanged();
    }

    /** Temporary navigation target, not a Login implementation. */
    private JPanel createLoginPlaceholder() {
        JPanel panel = new JPanel(new BorderLayout(8, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        panel.add(new JLabel("Login", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(new JLabel("Login is not available yet.", SwingConstants.CENTER), BorderLayout.CENTER);
        JButton back = new JButton("Back to Welcome");
        back.addActionListener(event -> show(WelcomeViewModel.VIEW_NAME));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        actions.add(back);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    /** Returns the assembled cards with the Welcome screen selected. */
    JPanel buildContent() {
        show(WelcomeViewModel.VIEW_NAME);
        return cardPanel;
    }

    public JFrame build() {
        JFrame application = new JFrame("Student Task Planner");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(buildContent());
        return application;
    }
}
