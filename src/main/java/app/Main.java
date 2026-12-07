package app;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.Color;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            FlatLightLaf.setup();

            UIManager.put("Button.arc", 24);
            UIManager.put("Component.arc", 16);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("Component.focusWidth", 1);

            UIManager.put(
                    "Component.accentColor",
                    new Color(252, 82, 0)
            );

            JFrame application = new AppBuilder()
                    .addRoutinesAccessView()
                    .addWorkoutHomepageView()
                    .addWorkoutHistoryView()
                    .addWorkoutAccessView()
                    .addGoalAccessView()
                    .addExerciseAccessView()
                    .addRoutineAccessView()
                    .addRoutineEditingView()
                    .addWorkoutDraftView()
                    .addGoalsChangeView()
                    .addGoalCompleteView()
                    .addRoutinesAccessUseCase()
                    .addRoutineEditingUseCase()
                    .addRoutineCreationUseCase()
                    .addRoutineAddExerciseUseCase()
                    .addRoutineAccessUseCase()
                    .addWorkoutUseRoutineUseCase()
                    .addRoutineDeleteExerciseUseCase()
                    .addWorkoutDraftAccessUseCase()
                    .addWorkoutDraftDiscardUseCase()
                    .addWorkoutDraftAddExerciseUseCase()
                    .addWorkoutCreateNewUseCase()
                    .addWorkoutSubmitUseCase()
                    .addGoalsAccessUseCase()
                    .addGoalAccessUseCase()
                    .addGoalCreationUseCase()
                    .addGoalCompleteUseCase()
                    .addGoalDeleteUseCase()
                    .addWorkoutRemoveExerciseUseCase()
                    .addRoutineRemoveExerciseUseCase()
                    .addSearchExerciseUseCase()
                    .addSearchExerciseInstructionsUseCase()
                    .addWorkoutHistorySearchUseCase()
                    .build();

            application.setVisible(true);
        });
    }
}
