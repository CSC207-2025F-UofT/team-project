package use_case.view_times;

import java.time.LocalDateTime;

public class ViewTimesOutputData {
    private final LocalDateTime[] times;

    public ViewTimesOutputData(LocalDateTime[] times) {
        this.times = times;
    }

    public LocalDateTime[] getTime() {
        return times;
    }
}
