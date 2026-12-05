package interface_adapters.use_case_4_edit_events;

import java.util.List;

// What the calendar screen shows: the week's blocks, plus the event being viewed or edited
// Only holds Strings, ints, booleans and its own nested BlockRow, so it does not depend on any other class

public class CalenderState {

    // One block (event or focus block) as the week grid draws it
    public static class BlockRow {
        private final String id;
        private final String title;
        private final int weekdayIndex;   // 1 = Monday ... 7 = Sunday
        private final int startMinute;    // minutes after midnight
        private final int durationMinutes;
        private final String timeLabel;   // e.g. "09:05"
        private final boolean fixed;      // true for an Event, false for a FocusBlock

        public BlockRow(String id, String title, int weekdayIndex, int startMinute,
                        int durationMinutes, String timeLabel, boolean fixed) {
            this.id = id;
            this.title = title;
            this.weekdayIndex = weekdayIndex;
            this.startMinute = startMinute;
            this.durationMinutes = durationMinutes;
            this.timeLabel = timeLabel;
            this.fixed = fixed;
        }

        // getters
        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public int getWeekdayIndex() {
            return weekdayIndex;
        }

        public int getStartMinute() {
            return startMinute;
        }

        public int getDurationMinutes() {
            return durationMinutes;
        }

        public String getTimeLabel() {
            return timeLabel;
        }

        public boolean isFixed() {
            return fixed;
        }
    }

    private final String eventId; // not shown, it is sent back to controller for edit
    private final String title;
    private final String description;
    private final String weekdayLabel;
    private final String timeLabel;
    private final String durationLabel;
    private final int durationMinutes;
    private final List<BlockRow> blocks;
    private final int dayStartMinute; // minutes after midnight when each day starts
    private final int dayEndMinute;   // minutes after midnight when each day ends
    private final String error;

    public CalenderState(String eventId, String title, String description, String weekdayLabel,
                         String timeLabel, String durationLabel, int durationMinutes,
                         List<BlockRow> blocks, int dayStartMinute, int dayEndMinute, String error) {
        this.eventId = eventId; // null if no event has been viewed yet
        this.title = title;
        this.description = description;
        this.weekdayLabel = weekdayLabel;
        this.timeLabel = timeLabel;
        this.durationLabel = durationLabel;
        this.durationMinutes = durationMinutes;
        this.blocks = List.copyOf(blocks);
        this.dayStartMinute = dayStartMinute;
        this.dayEndMinute = dayEndMinute;
        this.error = error; // null if last action worked
    }

    // What screen shows before student has done anything
    public static CalenderState empty() {
        return new CalenderState(null, "", "", "", "", "", 0, List.of(), 9 * 60, 21 * 60, null);
    }

    // creates a new object with values same as old CalenderState but with an errorMessage
    public CalenderState withError(String message) {
        return new CalenderState(eventId, title, description, weekdayLabel,
                timeLabel, durationLabel, durationMinutes, blocks, dayStartMinute, dayEndMinute, message);
    }

    // getters
    public String getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getWeekdayLabel() {
        return weekdayLabel;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public String getDurationLabel() {
        return durationLabel;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public List<BlockRow> getBlocks() {
        return blocks;
    }

    public int getDayStartMinute() {
        return dayStartMinute;
    }

    public int getDayEndMinute() {
        return dayEndMinute;
    }

    // returns null if no error to show
    public String getError() {
        return error;
    }
}
