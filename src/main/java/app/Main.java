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
                    .addRoutineAccessView()
                    .addRoutineAddExerciseView()
                    .addRoutineAccessUseCase()
                    .addWorkoutDraftView()
                    .addRoutineCreationUseCase()
                    .addUseRoutineUseCase()
                    .addSearchExerciseUseCase()
                    .addAddExerciseUseCase()
                    .build();

            application.setVisible(true);
        });
    }
}
