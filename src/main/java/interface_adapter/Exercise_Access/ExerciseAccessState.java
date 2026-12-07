package interface_adapter.Exercise_Access;

import use_case.log_workout.ExerciseData;

public class ExerciseAccessState {

    private ExerciseData exercise;

    private String viewCaller;
    private String routineName;
    private String routineExerciseName;

    public String getRoutineName() { return routineName; }
    public void setRoutineName(String routineName) { this.routineName = routineName; }
    public String getRoutineExerciseName() { return routineExerciseName; }
    public void setRoutineExerciseName(String name) { this.routineExerciseName = name; }

    // Position in the original list; exercise names need not be unique.
    private int exerciseIndex = -1;

    public ExerciseData getExercise() {return exercise;}

    public void setExercise(ExerciseData exercise) {this.exercise = exercise;}

    public int getExerciseIndex() {return exerciseIndex;}

    public void setExerciseIndex(int exerciseIndex) {this.exerciseIndex = exerciseIndex;}

    public String getViewCaller() {return viewCaller;}

    public void setViewCaller(String viewCaller) {this.viewCaller = viewCaller;}

}
