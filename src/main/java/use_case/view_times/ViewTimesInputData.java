package use_case.view_times;

import java.time.LocalDate;

public class ViewTimesInputData {
    private final LocalDate date;

    public ViewTimesInputData(LocalDate date) {
        this.date = date;
    }

    LocalDate getDate() {return date; }

}