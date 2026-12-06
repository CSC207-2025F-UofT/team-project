package interface_adapter.view_times;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ViewTimesState {
    private LocalDate date;
    private LocalDateTime[] times = new LocalDateTime[0];
    private LocalDateTime selectedTime;
    private String errorMessage;

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDateTime[] getTimes() {
        return times;
    }

    public void setTimes(LocalDateTime[] times) {
        this.times = times;
    }

    public LocalDateTime getSelectedTime() {
        return selectedTime;
    }

    public void setSelectedTime(LocalDateTime selectedTime) {
        this.selectedTime = selectedTime;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
