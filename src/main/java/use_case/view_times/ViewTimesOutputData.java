package use_case.view_times;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ViewTimesOutputData {
    private final LocalDate date;
    private final LocalDateTime[] times;

    public ViewTimesOutputData(LocalDate date, LocalDateTime[] times) {
        this.date = date;
        this.times = times;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalDateTime[] getTime() {
        return times;
    }
}
