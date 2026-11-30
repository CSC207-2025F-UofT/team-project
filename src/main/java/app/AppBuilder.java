package app;

import data_access.InMemoryTaskDataAccess;
import data_access.NagerDateHolidayService;
import entity.DifficultyLevel;
import entity.StudentTask;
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
import interface_adapter.welcome.WelcomeViewModel;
import use_case.delete_task.DeleteTaskInteractor;
import interface_adapter.monitoring.MonitoringController;
import interface_adapter.monitoring.MonitoringPresenter;
import interface_adapter.monitoring.MonitoringViewModel;
import use_case.create_task.CreateTaskInteractor;
import use_case.edit_task.EditTaskInteractor;
import use_case.edit_task.EditTaskOutputData;
import use_case.monitoring.HolidayService;
import use_case.monitoring.MonitoringInteractor;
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
    private static final String MONITORING = "monitoring";

    public AppBuilder() {
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
        WelcomeView welcome = new WelcomeView(new WelcomeViewModel());

        // TODO: This Open sample tasks is just for demo and testing, it should be removed after the user is
        //  able to enter the actual task lists.
        JButton openTasks = new JButton("Open sample tasks");
        openTasks.addActionListener(event -> show(SAMPLE_TASKS));
        welcome.add(openTasks);

        JButton openMonitoring = new JButton("Open monitoring");
        welcome.add(openMonitoring);

        // TODO: This should be kept, since we have a welcome page at the beginning of the app.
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

        // TODO: These should be kept: viewModel, presenter, controller, interactor for editTask use case.
        EditTaskViewModel editTaskViewModel = new EditTaskViewModel();
        EditTaskPresenter editTaskPresenter = new EditTaskPresenter(editTaskViewModel);
        EditTaskInteractor editTaskInteractor = new EditTaskInteractor(dao, editTaskPresenter);
        EditTaskController editTaskController = new EditTaskController(editTaskInteractor);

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
        MonitoringViewModel monitoringViewModel = new MonitoringViewModel();
        MonitoringPresenter monitoringPresenter = new MonitoringPresenter(monitoringViewModel);
        MonitoringInteractor monitoringInteractor = new MonitoringInteractor(dao, holidayService, monitoringPresenter);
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

    public JFrame build() {
        JFrame application = new JFrame("Student Task Planner");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);
        show(WelcomeViewModel.VIEW_NAME);
        return application;
    }
}
