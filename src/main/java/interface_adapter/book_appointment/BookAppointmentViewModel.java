package interface_adapter.book_appointment;


import interface_adapter.login.LoginViewModel;
import views.BookAppointmentView;

import java.util.ArrayList;
import java.util.List;

public class BookAppointmentViewModel {
    public static final String VIEW_NAME = "book appointment";
    private final List<BookAppointmentViewModelListener> listeners = new ArrayList<>();

    private BookAppointmentState state = new BookAppointmentState();

    public BookAppointmentState getState() {return state; }

    public void setState(BookAppointmentState state) {this.state = state; }

    public void addListener(BookAppointmentViewModelListener listener) {listeners.add(listener); }

    public void notifyStateChanged() {
        for (BookAppointmentViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }


}
