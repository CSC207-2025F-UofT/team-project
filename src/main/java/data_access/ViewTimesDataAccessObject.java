package data_access;

import use_case.view_times.ViewTimesDataAccessInterface;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ViewTimesDataAccessObject implements ViewTimesDataAccessInterface {
    private static final LocalTime OPEN = LocalTime.of(9, 0);
    private static final LocalTime CLOSE = LocalTime.of(17, 0);
    private static final int SLOT_MINUTES = 30;

    @Override
    public LocalDateTime[] getTimes(LocalDate date) {
        final List<LocalDateTime> slots = new ArrayList<>();
        final LocalDateTime now = LocalDateTime.now();

        for (LocalTime time = OPEN; time.isBefore(CLOSE); time = time.plusMinutes(SLOT_MINUTES)) {
            final LocalDateTime slot = date.atTime(time);
            if (slot.isAfter(now)) {
                slots.add(slot);
            }
        }
        return slots.toArray(new LocalDateTime[0]);
    }
}