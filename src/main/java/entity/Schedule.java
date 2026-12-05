package entity;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Schedule {

    private final List<TimeBlock> timeBlocks;
    private final String id;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final LocalTime dayStart; // the time each day begins, e.g. 09:00
    private final LocalTime dayEnd;   // the time each day ends, e.g. 21:00

    public static final LocalTime DEFAULT_DAY_START = LocalTime.of(9, 0);
    public static final LocalTime DEFAULT_DAY_END = LocalTime.of(21, 0);

    public Schedule(String id, LocalDateTime start, LocalDateTime end){
        this(id, start, end, DEFAULT_DAY_START, DEFAULT_DAY_END);
    }

    public Schedule(String id, LocalDateTime start, LocalDateTime end, LocalTime dayStart, LocalTime dayEnd){
        if (id == null) {
            throw new IllegalArgumentException("Block id is required");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end times are required");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        if (dayStart == null || dayEnd == null || !dayEnd.isAfter(dayStart)) {
            throw new IllegalArgumentException("Day end time must be after day start time");
        }

        this.id = id;
        this.dayStart = dayStart;
        this.dayEnd = dayEnd;
        this.start = start;
        this.end = end;
        this.timeBlocks = new ArrayList<>();
    }

    // Place holders to avoid changes in other code depending on the two methods
    public void addEvent(Event timeBlock){addTimeBlock(timeBlock);}
    public void addFocusBlock(FocusBlock focusBlock){addTimeBlock(focusBlock);}


    public void addTimeBlock(TimeBlock timeBlock){
        if (timeBlock.getStart().isBefore(start) || timeBlock.getEnd().isAfter(end)) {
            throw new IllegalArgumentException("Time block is outside the schedule's range");
        }
        if (!(timeBlock instanceof Event) && !(timeBlock instanceof FocusBlock)) {
            throw new IllegalArgumentException("Invalid time block type, must be either Event or FocusBlock");
        }
        for (TimeBlock existing : timeBlocks) {
            if (timeBlock.overlaps(existing)) {
                throw new IllegalArgumentException("The argument has time conflict with other timeblocks within the schedule");
            }
            if (needsBreakBetween(timeBlock, existing) && touches(timeBlock, existing)) {
                throw new IllegalArgumentException("A focus block needs a break before and after it");
            }
        }
        insertInTimeOrder(timeBlock);
    }

    // Two events may be back to back (e.g. two lectures); anything next to a focus block needs a break.
    private static boolean needsBreakBetween(TimeBlock a, TimeBlock b) {
        return a instanceof FocusBlock || b instanceof FocusBlock;
    }

    // True if one block ends exactly when the other starts
    private static boolean touches(TimeBlock a, TimeBlock b) {
        return a.getEnd().equals(b.getStart()) || b.getEnd().equals(a.getStart());
    }

    // Keeps timeBlocks sorted by start time
    private void insertInTimeOrder(TimeBlock timeBlock) {
        int index = 0;
        while (index < timeBlocks.size() && !timeBlocks.get(index).getStart().isAfter(timeBlock.getStart())) {
            index++;
        }
        timeBlocks.add(index, timeBlock);
    }

    // return whether successfully removed a TimeBlock based on the provided blockId
    public boolean removeTimeBlock(String blockId){
        for (TimeBlock currTimeBlock : timeBlocks){
            if (currTimeBlock.getId().equals(blockId)){
                timeBlocks.remove(currTimeBlock);
                return true;
            }
        }
        return false;
    }

    // Swaps an existing block for an updated one (e.g. FocusBlock.movedTo for use case 4).
// If the new block conflicts, the old one is put back and the exception is rethrown.
    public void replaceTimeBlock(String blockId, TimeBlock updated) {
        // Find the index of the block with the matching id
        int oldIndex = -1;
        for (int i = 0; i < timeBlocks.size(); i++) {
            if (timeBlocks.get(i).getId().equals(blockId)) {
                oldIndex = i;
                break;
            }
        }
        if (oldIndex == -1) {
            throw new IllegalArgumentException("No block with id " + blockId);
        }

        // Take the old block out so it doesn't count as a conflict with the updated one
        TimeBlock old = timeBlocks.remove(oldIndex);
        try {
            addTimeBlock(updated);
        } catch (IllegalArgumentException e) {
            // The updated block didn't fit, so put the old one back exactly where it was
            timeBlocks.add(oldIndex, old);
            throw e;
        }
    }

    // True if nothing in the schedule overlaps [from, to). Back-to-back blocks are allowed.
    public boolean isFree(LocalDateTime from, LocalDateTime to) {
        for (TimeBlock b : timeBlocks) {
            if (b.overlaps(from, to)) {
                return false;
            }
        }
        return true;
    }

    // getters
    public String getId() { return id; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }
    public LocalTime getDayStart() { return dayStart; }
    public LocalTime getDayEnd() { return dayEnd; }

    // Read-only view so callers can't skip the conflict check.
    public List<TimeBlock> getTimeBlocks() {
        return Collections.unmodifiableList(timeBlocks);
    }

}
