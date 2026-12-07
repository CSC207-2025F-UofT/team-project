package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppBuilder appBuilder = new AppBuilder();
            JFrame application = appBuilder
                    .addLoginViewAndUseCase()
                    .addSignupViewAndUseCase()
                    .addHomeView()
                    .addCanvasView()
                    .addLogoutUseCase()
                    .addCreateProjectViewAndUseCase()
                    .addOpenProjectView()
                    .addFreeDrawUseCase()
                    .addDrawShapeUseCase()
                    .addMoveShapeUseCase()
                    .addMoveStrokeUseCase()
                    .addEditImageUseCase()
                    .addImportImageUseCase()
                    .addSearchForImageUseCase()
                    .addManageLayersUseCase()
                    .addColourPaletteUseCases()
                    .addUndoRedoUseCase()
                    .addSaveProjectUseCase()
                    .addExportProjectUseCase()
                    .addPublishProjectUseCase()
                    .addCommunityViewAndUseCase()
                    .build();

            application.setVisible(true);
        });
    }
}
