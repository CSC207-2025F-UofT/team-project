package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import entity.Event;
import entity.FocusBlock;
import entity.Schedule;
import entity.Task;
import entity.TimeBlock;
import use_case.EventDataAccessInterface;
import use_case.ScheduleDataAccessInterface;
import use_case.scheduler_settings.SchedulerSettings;
import use_case.scheduler_settings.SchedulerSettingsDataAccessInterface;
import use_case.TaskDataAccessInterface;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class FileDataAccessObject implements TaskDataAccessInterface,
        EventDataAccessInterface,
        ScheduleDataAccessInterface,
        SchedulerSettingsDataAccessInterface {
    private static final String TYPE_EVENT = "Event";
    private static final String TYPE_FOCUS_BLOCK = "FocusBlock";

    private final Path filePath;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Map<String, Task> tasks = new LinkedHashMap<>();
    private final Map<String, Event> events = new LinkedHashMap<>();
    private Schedule schedule;
    private SchedulerSettings settings; // the schedule generator's form values, null until first saved

    public FileDataAccessObject(Path filePath) {
        this.filePath = filePath;
        load();
    }

    @Override
    public void saveTask(Task task) {
        tasks.put(task.getId(), task);
        save();
    }

    @Override
    public Task getTask(String id) {
        return tasks.get(id);
    }

    @Override
    public boolean deleteTask(String id) {
        Task removed = tasks.remove(id);
        if (removed != null) {
            save();
        }
        return removed != null;
    }

    @Override
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public void saveEvent(Event event) {
        events.put(event.getId(), event);
        save();
    }

    @Override
    public Event getEvent(String id) {
        return events.get(id);
    }

    @Override
    public boolean deleteEvent(String id) {
        Event removed = events.remove(id);
        if (removed != null) {
            save();
        }
        return removed != null;
    }

    @Override
    public List<Event> getAllEvents() {
        return new ArrayList<>(events.values());
    }

    @Override
    public boolean deleteAllEvents() {
        if (events.isEmpty()) {
            return false; // No events to delete
        }
        events.clear();
        save();
        return true; // All events deleted successfully
    }


    @Override
    public Schedule getSchedule() {
        return schedule;
    }

    @Override
    public void saveSchedule(Schedule schedule) {
        this.schedule = schedule;
        save();
    }

    @Override
    public SchedulerSettings loadSettings() {
        return settings;
    }

    @Override
    public void saveSettings(SchedulerSettings settings) {
        this.settings = settings;
        save();
    }

    // Clears tasks, events and the schedule. The generator's form values are kept.
    public void clearAll() {
        tasks.clear();
        events.clear();
        schedule = null;
        save();
    }

    // Edited by Jack, according to Claude's suggestion and confirmation with You Wu
    private void load() {
        if (!Files.exists(filePath)) {
            return;
        }
        StoredData data;
        try {
            data = gson.fromJson(Files.readString(filePath, StandardCharsets.UTF_8), StoredData.class);
        } catch (IOException | JsonParseException e) {
            System.err.println("Could not read " + filePath + ", starting with empty data: " + e.getMessage());
            return;
        }
        if (data == null) {
            return;
        }
        if (data.tasks != null) {
            for (TaskDto taskDto : data.tasks) {
                try {
                    Task task = taskDto.toTask();
                    tasks.put(task.getId(), task);
                } catch (RuntimeException e) {
                    System.err.println("Skipped an unreadable task: " + e.getMessage());
                }
            }
        }
        if (data.events != null) {
            for (EventDto eventDto : data.events) {
                try {
                    Event event = eventDto.toEvent();
                    events.put(event.getId(), event);
                } catch (RuntimeException e) {
                    System.err.println("Skipped an unreadable event: " + e.getMessage());
                }
            }
        }
        if (data.schedule != null) {
            try {
                this.schedule = data.schedule.toSchedule();
            } catch (RuntimeException e) {
                // tasks and events are kept; the student can press Generate again
                System.err.println("Saved schedule could not be restored: " + e.getMessage());
            }
            if (data.settings != null) {
                this.settings = data.settings.toSettings();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load data from " + filePath, e);
        } catch (JsonParseException e) {
            throw new RuntimeException("Failed to parse JSON data from " + filePath, e);
        }
    }

    private void save() {
        StoredData data = new StoredData();
        for (Task task : tasks.values()) {
            data.tasks.add(TaskDto.toTaskDto(task));
        }
        for (Event event : events.values()) {
            data.events.add(EventDto.toEventDto(event));
        }
        if (schedule != null) {
            data.schedule = ScheduleDto.toScheduleDto(schedule);
        }
        if (settings != null) {
            data.settings = SettingsDto.toSettingsDto(settings);
        }

        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String json = gson.toJson(data);
            Files.writeString(filePath, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save data to " + filePath, e);
        }
    }

    private static class StoredData {
        List<TaskDto> tasks = new ArrayList<>();
        List<EventDto> events = new ArrayList<>();
        ScheduleDto schedule;
        SettingsDto settings;
    }

    // The schedule generator's form values. Anything missing stays null.
    private static class SettingsDto {
        String startDate;     // e.g. "2026-12-06"
        Integer numberOfDays;
        String dayStart;      // e.g. "09:00"
        String dayEnd;
        Integer focusLength;
        Integer breakLength;

        private static SettingsDto toSettingsDto(SchedulerSettings settings) {
            SettingsDto dto = new SettingsDto();
            dto.startDate = settings.getStartDate() == null ? null : settings.getStartDate().toString();
            dto.numberOfDays = settings.getNumberOfDays();
            dto.dayStart = settings.getDayStart() == null ? null : settings.getDayStart().toString();
            dto.dayEnd = settings.getDayEnd() == null ? null : settings.getDayEnd().toString();
            dto.focusLength = settings.getFocusLength();
            dto.breakLength = settings.getBreakLength();
            return dto;
        }

        private SchedulerSettings toSettings() {
            return new SchedulerSettings(
                    startDate == null ? null : LocalDate.parse(startDate), numberOfDays,
                    dayStart == null ? null : LocalTime.parse(dayStart),
                    dayEnd == null ? null : LocalTime.parse(dayEnd),
                    focusLength, breakLength);
        }
    }

    private static class TaskDto {
        String id;
        String title;
        int estimatedMinutes;
        String description;
        String completed;

        private static TaskDto toTaskDto(Task task) {
            TaskDto taskDto = new TaskDto();
            taskDto.id = task.getId();
            taskDto.title = task.getTitle();
            taskDto.estimatedMinutes = task.getEstimatedMinutes();
            taskDto.description = task.getDescription();
            taskDto.completed = task.getCompleted();
            return taskDto;
        }

        private Task toTask() {
            return new Task(id, title, estimatedMinutes, description, completed);
        }
    }

    private static class EventDto {
        String id;
        String title;
        String description;
        String start;
        String end;

        private static EventDto toEventDto(Event event) {
            EventDto eventDto = new EventDto();
            eventDto.id = event.getId();
            eventDto.title = event.getTitle();
            eventDto.description = event.getDescription();
            eventDto.start = event.getStart().toString();
            eventDto.end = event.getEnd().toString();
            return eventDto;
        }

        private Event toEvent() {
            return new Event(id, title, description,
                    LocalDateTime.parse(start), LocalDateTime.parse(end));
        }
    }
//    private static class ScheduleDto {
//        String id;
//        String start;
//        String end;
//        List<TimeBlockDto> timeBlocks = new ArrayList<>();
//
//        private static FileDataAccessObject.ScheduleDto toScheduleDto(Schedule schedule) {
//            FileDataAccessObject.ScheduleDto dto = new FileDataAccessObject.ScheduleDto();
//            dto.id = schedule.getId();
//            dto.start = schedule.getStart().toString();
//            dto.end = schedule.getEnd().toString();
//            for (TimeBlock block : schedule.getTimeBlocks()) {
//                dto.timeBlocks.add(TimeBlockDto.toTimeBlockDto(block));
//            }
//            return dto;
//        }
//
//        private Schedule toSchedule() {
//            Schedule result = new Schedule(id, LocalDateTime.parse(start), LocalDateTime.parse(end));
//            if (timeBlocks != null) {
//                for (TimeBlockDto blockDto : timeBlocks) {
//                    result.addTimeBlock(blockDto.toTimeBlock());
//                }
//            }
//            return result;
//        }
//
//    }

    private static class ScheduleDto {
        String id;
        String start;
        String end;
        String dayStart;   // e.g. "09:00"
        String dayEnd;     // e.g. "21:00"
        List<TimeBlockDto> timeBlocks = new ArrayList<>();

        private static ScheduleDto toScheduleDto(Schedule schedule) {
            ScheduleDto dto = new ScheduleDto();
            dto.id = schedule.getId();
            dto.start = schedule.getStart().toString();
            dto.end = schedule.getEnd().toString();
            dto.dayStart = schedule.getDayStart().toString();
            dto.dayEnd = schedule.getDayEnd().toString();
            for (TimeBlock block : schedule.getTimeBlocks()) {
                dto.timeBlocks.add(TimeBlockDto.toTimeBlockDto(block));
            }
            return dto;
        }

        private Schedule toSchedule() {
            LocalDateTime scheduleStart = LocalDateTime.parse(start);
            LocalDateTime scheduleEnd = LocalDateTime.parse(end);
            LocalTime workdayStart = parseTimeOrDefault(dayStart, Schedule.DEFAULT_DAY_START);
            LocalTime workdayEnd = parseTimeOrDefault(dayEnd, Schedule.DEFAULT_DAY_END);

            Schedule result = new Schedule(id, scheduleStart, scheduleEnd, workdayStart, workdayEnd);

            if (timeBlocks == null) {
                return result;   // a schedule with no blocks yet
            }
            for (TimeBlockDto blockDto : timeBlocks) {
                result.addTimeBlock(blockDto.toTimeBlock());
            }
            return result;
        }
    }

        // Files saved before dayStart/dayEnd were added have no value, so use the default.
        private static LocalTime parseTimeOrDefault(String text, LocalTime defaultTime) {
            if (text == null) {
                return defaultTime;
            }
            return LocalTime.parse(text);
        }


        private static class TimeBlockDto {
            String type;
            String id;
            String taskId;
            String title;
            String description;
            String start;
            String end;

            private static TimeBlockDto toTimeBlockDto(TimeBlock block) {
                TimeBlockDto dto = new TimeBlockDto();
                dto.id = block.getId();
                dto.title = block.getTitle();
                dto.description = block.getDescription();
                dto.start = block.getStart().toString();
                dto.end = block.getEnd().toString();
                if (block instanceof Event) {
                    dto.type = TYPE_EVENT;
                } else if (block instanceof FocusBlock) {
                    dto.type = TYPE_FOCUS_BLOCK;
                    dto.taskId = ((FocusBlock) block).getTaskId();
                }
                return dto;
            }

            private TimeBlock toTimeBlock() {
                if (TYPE_EVENT.equals(type)) {
                    return new Event(id, title, description,
                            LocalDateTime.parse(start), LocalDateTime.parse(end));
                } else if (TYPE_FOCUS_BLOCK.equals(type)) {
                    return new FocusBlock(id, taskId, title, description,
                            LocalDateTime.parse(start), LocalDateTime.parse(end));
                }
                throw new IllegalArgumentException("Unknown time block type: " + type);
            }
        }
    }

