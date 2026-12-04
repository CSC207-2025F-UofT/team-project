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
    public void addTimeBlock(TimeBlock timeBlock){
        if (timeBlock.getStart().isBefore(start) || timeBlock.getEnd().isAfter(end)) {
            throw new IllegalArgumentException("Time block is outside the schedule's range");
        }
        if (timeBlock instanceof Event) {
            addEvent((Event) timeBlock);
        }
        else if (timeBlock instanceof FocusBlock) {
            addFocusBlock((FocusBlock) timeBlock);
        }
        else{
            throw new IllegalArgumentException("Invalid time block type, must be either Event or FocusBlock");
        }
    }

    private void addEvent(Event timeBlock){
        // Precondition: The caller must add a timeBlock that does not come before this.start and this.end
        if (timeBlocks.isEmpty()){
            timeBlocks.add(timeBlock);
        }
        else if (checkValidAdd(timeBlock)){
            // edge case: the inserted timeBlock happens to be before every other timeBlock
            if (timeBlock.isBeforeUnstrict(timeBlocks.get(0))){
                timeBlocks.add(0, timeBlock);
                return;
            }
            // handles the case where the inserted timeBlock is in between two other timeBlocks
            for (int i = 0; i < timeBlocks.size() - 1; i++){
                if (timeBlock.isAfterUnstrict(timeBlocks.get(i)) &&
                        timeBlock.isBeforeUnstrict(timeBlocks.get(i+1))){
                    timeBlocks.add(i+1, timeBlock);
                    return;
                }
            }
            // edge case: the inserted timeBlock happens to be after every other timeBlock
            if (timeBlock.isAfterUnstrict(timeBlocks.get(timeBlocks.size() - 1))) {
                timeBlocks.add(timeBlock);
                // return;
            }
        }
        else{
            throw new IllegalArgumentException("The argument has time conflict with other timeblocks within the schedule");
        }
    }
    private void addFocusBlock(FocusBlock timeBlock){
        // Precondition: The caller must add a timeBlock that does not come before this.start and this.end
        if (timeBlocks.isEmpty()){
            timeBlocks.add(timeBlock);
        }
        else if (checkValidAdd(timeBlock)){
            // edge case: the inserted timeBlock happens to be before every other timeBlock
            if (timeBlock.isBefore(timeBlocks.get(0))){
                timeBlocks.add(0, timeBlock);
                return;
            }
            // handles the case where the inserted timeBlock is in between two other timeBlocks
            for (int i = 0; i < timeBlocks.size() - 1; i++){
                if (timeBlock.isAfter(timeBlocks.get(i)) &&
                        timeBlock.isBefore(timeBlocks.get(i+1))){
                    timeBlocks.add(i+1, timeBlock);
                    return;
                }
            }
            // edge case: the inserted timeBlock happens to be after every other timeBlock
            if (timeBlock.isAfter(timeBlocks.get(timeBlocks.size() - 1))) {
                timeBlocks.add(timeBlock);
                return;
            }
            // no slot left a gap on both sides
            throw new IllegalArgumentException("A focus block needs a break before and after it");
        }
        else{
            throw new IllegalArgumentException("The argument has time conflict with other timeblocks within the schedule");
        }
    }

    private boolean checkValidAdd(TimeBlock timeBlock){
        for (TimeBlock currTimeBlock : timeBlocks){
            if (timeBlock.overlaps(currTimeBlock)){
                return false;
            }
        }
        return true;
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
