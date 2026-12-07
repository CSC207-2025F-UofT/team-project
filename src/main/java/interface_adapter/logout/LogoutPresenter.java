package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.doctor_calendar.CalendarViewModel;
import interface_adapter.doctor_calendar.DoctorCalendarState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginState;
import use_case.logout.LogoutOutputBoundary;

public class LogoutPresenter implements LogoutOutputBoundary {
    private final CalendarViewModel calendarViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    public LogoutPresenter(CalendarViewModel calendarViewModel,
                           LoginViewModel loginViewModel,
                           ViewManagerModel viewManagerModel) {
        this.calendarViewModel = calendarViewModel;
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareView() {
        calendarViewModel.setState(new DoctorCalendarState());
        calendarViewModel.notifyStateChanged();

        loginViewModel.setState(new LoginState());
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState("Start View");
        viewManagerModel.notifyViewChanged();
    }
}
