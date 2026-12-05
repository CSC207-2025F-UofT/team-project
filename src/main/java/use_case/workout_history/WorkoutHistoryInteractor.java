package use_case.workout_history;

import entity.Exercise;
import entity.Workout;

import java.util.*;
import java.util.stream.Collectors;

public class WorkoutHistoryInteractor implements WorkoutHistoryInputBoundary {
    /**
     * Message for the failed use case.
     */
    static final String LOAD_FAILED_MESSAGE = "Unable to load workout history. Please try again.";

    private final WorkoutHistoryDataAccessInterface dataAccess;
    private final WorkoutHistoryOutputBoundary presenter;

    public WorkoutHistoryInteractor(WorkoutHistoryDataAccessInterface dataAccess, WorkoutHistoryOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess, "dataAccess");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(WorkoutHistoryInputData inputData) {
        Objects.requireNonNull(inputData, "inputData");

        List<Workout> workouts;
        try {
            workouts = dataAccess.getAllWorkouts();
        } catch (WorkoutHistoryDataAccessException e) {
            presenter.displayError(LOAD_FAILED_MESSAGE);
            return;
        }

        String query = inputData.getSearchParameter().toLowerCase(Locale.ROOT);
        List<WorkoutEntry> history = workouts.stream()
                .filter(workout -> matchesSearch(workout, query))
                .sorted(workoutOrder(inputData.getFilterParameter()))
                .map(WorkoutHistoryInteractor::toWorkoutEntry)
                .collect(Collectors.toList());

        presenter.displayHistory(new WorkoutHistoryOutputData(history));
    }

    // Helpers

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
                exercise.getRepsOrTime(), exercise.getWeightOrPace());
    }
}
