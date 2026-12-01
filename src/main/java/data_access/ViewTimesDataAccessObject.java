package data_access;

import use_case.view_times.ViewTimesDataAccessInterface;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ViewTimesDataAccessObject implements ViewTimesDataAccessInterface {
    private final Map<LocalDate, LocalDateTime[]> times = new HashMap<>();
    LocalDateTime now = LocalDateTime.now();
    LocalDate startDate = now.toLocalDate();
    public ViewTimesDataAccessObject() {
        for (int day = 0; day < 7; day++) {
            int i = 0;
            LocalDate date = startDate.plusDays(day);

            LocalDateTime dayStart = date.atTime(9,0);
            LocalDateTime dayEnd = date.atTime(17,0);

            LocalDateTime[] intervals = new LocalDateTime[16];

            for (LocalDateTime time = dayStart;
                 time.isBefore(dayEnd);
                 time = time.plusMinutes(30)) {

                intervals[i] = time;
                i++;
            }

            times.put(startDate, intervals);
        }
    }


    public LocalDateTime[] getTimes(LocalDate date){
        return times.get(date);
    }
}
