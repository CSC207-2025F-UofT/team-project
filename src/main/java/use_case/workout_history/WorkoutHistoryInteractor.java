package use_case.workout_history;

import entity.Exercise;
import entity.Workout;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorkoutHistoryInteractor implements WorkoutHistoryInputBoundary {
    /**
     * Messages for the failed use case.
     */
    static final String LOAD_FAILED_MESSAGE = "Unable to load workout history. Please try again.";
    static final String MISSING_TARGET_MESSAGE = "Please enter the name of the workout or exercise to edit.";
    static final String NOT_FOUND_MESSAGE_FORMAT = "No workout or exercise named \"%s\" was found in your history.";

    private final WorkoutHistoryDataAccessInterface dataAccess;
    private final WorkoutHistoryOutputBoundary presenter;

    public WorkoutHistoryInteractor(WorkoutHistoryDataAccessInterface dataAccess, WorkoutHistoryOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess, "dataAccess");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void requestHistory(WorkoutHistoryInputData inputData) {
        Objects.requireNonNull(inputData, "inputData");

        Optional<List<Workout>> loaded = loadWorkouts();
        if (loaded.isEmpty()) {
            return;
        }

        String query = inputData.getSearchParameter().toLowerCase(Locale.ROOT);
        List<WorkoutEntry> history = loaded.get().stream()
                .filter(workout -> matchesSearch(workout, query))
                .sorted(workoutOrder(inputData.getFilterParameter()))
                .map(WorkoutHistoryInteractor::toWorkoutEntry)
                .collect(Collectors.toList());

        presenter.displayHistory(WorkoutHistoryOutputData.ofHistory(history));
    }

    @Override
    public void modifyHistory(WorkoutHistoryInputData inputData) {
        Objects.requireNonNull(inputData, "inputData");

        String target = inputData.getSearchParameter();
        if (target.isEmpty()) {
            presenter.displayError(MISSING_TARGET_MESSAGE);
            return;
        }

        Optional<List<Workout>> loaded = loadWorkouts();
        if (loaded.isEmpty()) {
            return;
        }

        Optional<ActivityTuple> selected = findActivity(loaded.get(), target, inputData.getFilterParameter());
        if (selected.isEmpty()) {
            presenter.displayError(String.format(NOT_FOUND_MESSAGE_FORMAT, target));
            return;
        }

        presenter.displayActivityToModify(WorkoutHistoryOutputData.ofActivityToModify(selected.get()));
    }

    // Helpers

    /**
     * Reads all workouts.
     */
    private Optional<List<Workout>> loadWorkouts() {
        try {
            return Optional.of(dataAccess.getAllWorkouts());
        } catch (WorkoutHistoryDataAccessException e) {
            presenter.displayError(LOAD_FAILED_MESSAGE);
            return Optional.empty();
        }
    }

    /**
     * @param query lower-cased search text; empty matches everything; returns True if matched.
     */
    private static boolean matchesSearch(Workout workout, String query) {
        if (query.isEmpty()) {
            return true;
        }
        return containsIgnoreCase(workout.getName(), query)
                || workout.getExercises().stream().anyMatch(e -> containsIgnoreCase(e.getName(), query));
    }

    /**
     * returns whether {@code text} contains {@code lowerCaseQuery} ignoring case.
     */
    private static boolean containsIgnoreCase(String text, String lowerCaseQuery) {
        return text.toLowerCase(Locale.ROOT).contains(lowerCaseQuery);
    }

    /**
     * returns a sorted list of workouts by time;
     * @param ascending determines whether ascending or not.
     */
    private static Comparator<Workout> workoutOrder(boolean ascending) {
        Comparator<Workout> byDate = Comparator.comparing(Workout::getLoggedAt);
        if (!ascending) {
            byDate = byDate.reversed();
        }
        return byDate.thenComparing(Workout::getName);
    }

    /**
     * returns the specific activity according to {@code name};
     * returns the oldest matched activity if ascending and newest otherwise.
     */
    private static Optional<ActivityTuple> findActivity(List<Workout> workouts, String name, boolean ascending) {
        Stream<ActivityTuple> matches = workouts.stream()
                .flatMap(WorkoutHistoryInteractor::toActivityTuples)
                .filter(tuple -> tuple.getActivityName().equalsIgnoreCase(name));
        Comparator<ActivityTuple> byDate = Comparator.comparing(ActivityTuple::getDate);
        return ascending ? matches.min(byDate) : matches.max(byDate);
    }

    /**
     * reformats a workout and its exercises into multiple tuples with format of name, date, type.
     */
    private static Stream<ActivityTuple> toActivityTuples(Workout workout) {
        Stream<ActivityTuple> self = Stream.of(new ActivityTuple(
                workout.getName(), workout.getLoggedAt(), WorkoutHistoryOutputData.ACTIVITY_TYPE_WORKOUT));
        Stream<ActivityTuple> exercises = workout.getExercises().stream().map(exercise -> new ActivityTuple(
                exercise.getName(), exercise.getLoggedAt(), WorkoutHistoryOutputData.ACTIVITY_TYPE_EXERCISE));
        return Stream.concat(self, exercises);
    }

    /**
     * reformats the workout object as an output data object for exterior presenters.
     */
    private static WorkoutEntry toWorkoutEntry(Workout workout) {
        List<ExerciseEntry> exercises = workout.getExercises().stream()
                .map(WorkoutHistoryInteractor::toExerciseEntry)
                .collect(Collectors.toList());
        return new WorkoutEntry(workout.getName(), workout.getLoggedAt(), exercises);
    }

    /**
     * reformats the exercise object as an output data object for exterior presenters.
     */
    private static ExerciseEntry toExerciseEntry(Exercise exercise) {
        return new ExerciseEntry(exercise.getName(), exercise.getLoggedAt(), exercise.getSets(),
                exercise.getRepsOrDistance(), exercise.getWeightOrTime());
    }
}
