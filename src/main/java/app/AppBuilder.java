package app;

import data_access.CalDataAccessObject;
import interface_adapter.book_appointment.BookAppointmentController;
import interface_adapter.book_appointment.BookAppointmentPresenter;
import interface_adapter.book_appointment.BookAppointmentViewModel;
import interface_adapter.doctor_calendar.ViewDoctorCalendarController;
import interface_adapter.doctor_calendar.ViewDoctorCalendarPresenter;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.view_times.ViewTimesController;
import interface_adapter.view_times.ViewTimesPresenter;
import interface_adapter.view_times.ViewTimesViewModel;
import use_case.book_appointment.BookAppointmentInputBoundary;
import use_case.book_appointment.BookAppointmentInteractor;
import use_case.book_appointment.BookAppointmentOutputBoundary;
import use_case.doctor_calendar.ViewDoctorCalendarInputBoundary;
import use_case.doctor_calendar.ViewDoctorCalendarInteractor;
import use_case.doctor_calendar.ViewDoctorCalendarOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.view_times.ViewTimesInputBoundary;
import use_case.view_times.ViewTimesInteractor;
import use_case.view_times.ViewTimesOutputBoundary;
import views.*;

import data_access.SQLiteDataAccessObject;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginInteractor;

import interface_adapter.signup.SignupViewModel;
import interface_adapter.signup.SignupController;

import interface_adapter.doctor_calendar.CalendarViewModel;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final JPanel mainPanel = new JPanel();

    private final CardLayout cardLayout = new CardLayout();

    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(mainPanel, cardLayout, viewManagerModel);

    final SQLiteDataAccessObject userDataAccessObject = new SQLiteDataAccessObject();
    final CalDataAccessObject calDataAccessObject = new CalDataAccessObject();

    private LoginView loginView;
    private LoginViewModel loginViewModel;

    private SignupView signupView;
    private SignupViewModel signupViewModel;

    private DoctorCalendarView doctorCalendarView;
    private CalendarViewModel calendarViewModel;

    private PatientCalendarView patientCalendarView;

    private ViewTimesView viewTimesView;
    private ViewTimesViewModel viewTimesViewModel;

    private BookAppointmentView bookAppointmentView;
    private final BookAppointmentViewModel bookAppointmentViewModel = new BookAppointmentViewModel();

    public AppBuilder() {
        mainPanel.setLayout(cardLayout);
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel, viewManagerModel);
        mainPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel, viewManagerModel);
        mainPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addStartView() {
        StartView startView = new StartView(viewManagerModel);
        mainPanel.add(startView, "Start View");
        return this;
    }

    public AppBuilder addDoctorCalendarView() {
        calendarViewModel = new CalendarViewModel();
        doctorCalendarView = new DoctorCalendarView(calendarViewModel);
        mainPanel.add(doctorCalendarView, CalendarViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addPatientCalendarView() {
        patientCalendarView = new PatientCalendarView();
        mainPanel.add(patientCalendarView, PatientCalendarView.VIEW_NAME);
        return this;
    }

    public AppBuilder addBookAppointmentView() {
        bookAppointmentView = new BookAppointmentView(bookAppointmentViewModel, viewManagerModel);
        mainPanel.add(bookAppointmentView, BookAppointmentViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addViewTimesView() {
        viewTimesViewModel = new ViewTimesViewModel();
        viewTimesView = new ViewTimesView(viewTimesViewModel, viewManagerModel, bookAppointmentViewModel);
        mainPanel.add(viewTimesView, ViewTimesViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary = new LoginPresenter(loginViewModel, calendarViewModel, viewManagerModel);
        final LoginInputBoundary loginInteractor = new LoginInteractor(loginOutputBoundary, userDataAccessObject);

        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);

        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary = new SignupPresenter(signupViewModel, viewManagerModel);
        final SignupInputBoundary signupInteractor = new SignupInteractor(signupOutputBoundary, userDataAccessObject);

        SignupController signupController = new SignupController(signupInteractor);
        signupView.setSignupController(signupController);
        return this;
    }

    public AppBuilder addViewDoctorCalendarUseCase(){
        final ViewDoctorCalendarOutputBoundary viewDoctorCalendarOutputBoundary = new
                ViewDoctorCalendarPresenter(calendarViewModel, viewManagerModel);
        final ViewDoctorCalendarInputBoundary viewDoctorCalendarInteractor = new
                ViewDoctorCalendarInteractor(calDataAccessObject, viewDoctorCalendarOutputBoundary);

        ViewDoctorCalendarController viewDoctorCalendarController = new
                ViewDoctorCalendarController(viewDoctorCalendarInteractor);
        doctorCalendarView.setViewDoctorCalendarController(viewDoctorCalendarController);
        return this;
    }

    public AppBuilder addViewTimesUseCase() {
        final ViewTimesOutputBoundary viewTimesOutputBoundary =
                new ViewTimesPresenter(viewTimesViewModel, viewManagerModel);
        final ViewTimesInputBoundary viewTimesInteractor =
                new ViewTimesInteractor(viewTimesOutputBoundary, calDataAccessObject);

        ViewTimesController viewTimesController = new ViewTimesController(viewTimesInteractor);
        patientCalendarView.setViewTimesController(viewTimesController);

        return this;
    }

    public AppBuilder addBookAppointmentUseCase() {
        final BookAppointmentOutputBoundary bookAppointmentOutputBoundary =
                new BookAppointmentPresenter(bookAppointmentViewModel, viewManagerModel);
        final BookAppointmentInputBoundary bookAppointmentInteractor =
                new BookAppointmentInteractor(calDataAccessObject, userDataAccessObject,
                        bookAppointmentOutputBoundary);

        BookAppointmentController bookAppointmentController = new BookAppointmentController(bookAppointmentInteractor);
        bookAppointmentView.setBookAppointmentController(bookAppointmentController);

        return this;
    }

    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutPresenter = new LogoutPresenter(calendarViewModel, loginViewModel, viewManagerModel);
        final LogoutInputBoundary logoutInteractor = new LogoutInteractor(logoutPresenter);
        final LogoutController logoutController = new LogoutController(logoutInteractor);
        doctorCalendarView.setLogoutController(logoutController);
        return this;
    }

    public JFrame build() {
        JFrame application = new JFrame();

        application.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        application.setMinimumSize(new java.awt.Dimension(600, 400));

        application.add(mainPanel);

        viewManagerModel.setCurrentViewName("Start View");
        viewManagerModel.notifyViewChanged();

        return application;
    }

}
