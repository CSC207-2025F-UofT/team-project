package interface_adapter.book_appointment;

import interface_adapter.ViewManagerModel;
import use_case.book_appointment.BookAppointmentOutputBoundary;
import use_case.book_appointment.BookAppointmentOutputData;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class BookAppointmentPresenter implements BookAppointmentOutputBoundary {
    private static final DateTimeFormatter CONFIRMATION_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a", Locale.ENGLISH);
    private static final String START_VIEW_NAME = "Start View";

    private final BookAppointmentViewModel bookAppointmentViewModel;
    private final ViewManagerModel viewManagerModel;

    public BookAppointmentPresenter(BookAppointmentViewModel bookAppointmentViewModel,
                                    ViewManagerModel viewManagerModel) {
        this.bookAppointmentViewModel = bookAppointmentViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(BookAppointmentOutputData bookAppointmentOutputData) {
        final BookAppointmentState newState = new BookAppointmentState();
        newState.setDoctorUsernames(bookAppointmentViewModel.getState().getDoctorUsernames());
        newState.setSuccessMessage("Thank you, " + bookAppointmentOutputData.getName()
                + ". Your appointment with " + bookAppointmentOutputData.getDoctorUsername()
                + " is booked for "
                + bookAppointmentOutputData.getStartTime().format(CONFIRMATION_FORMAT) + ".");
        bookAppointmentViewModel.setState(newState);
        bookAppointmentViewModel.notifyStateChanged();

        viewManagerModel.setState(START_VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareDoctorList(List<String> doctorUsernames) {
        final BookAppointmentState bookAppointmentState = bookAppointmentViewModel.getState();
        bookAppointmentState.setDoctorUsernames(doctorUsernames);
        bookAppointmentViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final BookAppointmentState bookAppointmentState = bookAppointmentViewModel.getState();
        bookAppointmentState.setErrorMessage(errorMessage);
        bookAppointmentViewModel.notifyStateChanged();

    }
}
