package use_case.log_workout.use_routine;

import data_access.WorkoutDraftDataAccessInterface;
import entity.Exercise;
import entity.Routine;
import entity.Workout;
import entity.WorkoutDraft;
import use_case.routine.RoutineRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UseRoutineInteractor implements UseRoutineInputBoundary {

    private final RoutineRepository routineRepository;
    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final UseRoutineOutputBoundary outputBoundary;

    public UseRoutineInteractor(
            RoutineRepository routineRepository,
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            UseRoutineOutputBoundary outputBoundary) {
        this.routineRepository = routineRepository;
        this.workoutDraftDataAccess = workoutDraftDataAccess;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(UseRoutineInputData inputData) {
        if (inputData == null || inputData.getRoutineId() == null
                || inputData.getRoutineId().isBlank()) {
            outputBoundary.prepareFailView("Invalid routine ID.");
            return;
        }

        if (workoutDraftDataAccess.getDraft() != null) {
            outputBoundary.prepareFailView(
                    "A workout draft already exists. Please finish or discard it first.");
            return;
        }

        Routine routine = routineRepository.findById(inputData.getRoutineId());

        if (routine == null) {
            outputBoundary.prepareFailView("Routine not found.");
            return;
        }

        LocalDateTime dateTime = LocalDateTime.now();

        List<Exercise> exercises = new ArrayList<>();

        for (String exerciseName : routine.getExercises()) {
            exercises.add(new Exercise(
                    exerciseName,
                    dateTime,
                    0,
                    0,
                    0
            ));
        }

        Workout workout = new Workout(
                routine.getName(),
                dateTime,
                exercises
        );

        WorkoutDraft draft = new WorkoutDraft(workout, true, null);

        workoutDraftDataAccess.saveDraft(draft);

        outputBoundary.prepareSuccessView(
                new UseRoutineOutputData(draft)
        );
    }
}
