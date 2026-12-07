package interface_adapter.Routine_Editing;

import java.util.List;

public class RoutineEditingState {

    private List<String> exercises;
    private String currentRoutineName = "";

    public List<String> getExercises() {return this.exercises;}

    public String getCurrentRoutineName() {return this.currentRoutineName;}

    public void setCurrentRoutineName(String currentRoutineName) {this.currentRoutineName = currentRoutineName;}
    public void setExercises(List<String> exercises) {this.exercises = exercises;}
}
