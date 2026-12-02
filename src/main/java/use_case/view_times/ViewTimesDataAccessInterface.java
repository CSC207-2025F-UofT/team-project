package use_case.view_times;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ViewTimesDataAccessInterface {
    LocalDateTime[] getTimes(LocalDate data);

}