package interface_adapter.doctor_calendar;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import use_case.doctor_calendar.ViewDoctorCalendarOutputBoundary;
import use_case.doctor_calendar.ViewDoctorCalendarOutputData;

public class ViewDoctorCalendarPresenter implements ViewDoctorCalendarOutputBoundary {

    private final CalendarViewModel calendarViewModel;
    private final ViewManagerModel viewManagerModel;

    public ViewDoctorCalendarPresenter(CalendarViewModel calendarViewModel, ViewManagerModel viewManagerModel) {
        this.calendarViewModel = calendarViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(ViewDoctorCalendarOutputData response) {
        final DoctorCalendarState doctorCalendarState = calendarViewModel.getState();

        calendarViewModel.notifyStateChanged();

        viewManagerModel.setState(CalendarViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final DoctorCalendarState doctorCalendarState = calendarViewModel.getState();
        doctorCalendarState.setUserError(errorMessage);
        calendarViewModel.notifyStateChanged();
    }
}
