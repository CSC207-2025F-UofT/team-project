package interface_adapter.book_appointment;

import interface_adapter.ViewManagerModel;
import use_case.book_appointment.BookAppointmentOutputBoundary;
import use_case.book_appointment.BookAppointmentOutputData;

public class BookAppointmentPresenter implements BookAppointmentOutputBoundary {
    private final BookAppointmentViewModel bookAppointmentViewModel;
    private final ViewManagerModel viewManagerModel;

    public BookAppointmentPresenter(BookAppointmentViewModel bookAppointmentViewModel,
                                    ViewManagerModel viewManagerModel) {
        this.bookAppointmentViewModel = bookAppointmentViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(BookAppointmentOutputData bookAppointmentOutputData) {

    }

    @Override
    public void prepareFailView(String errorMessage) {
        final BookAppointmentState bookAppointmentState = bookAppointmentViewModel.getState();
        bookAppointmentState.setErrorMessage(errorMessage);
        bookAppointmentViewModel.notifyStateChanged();

    }
}
