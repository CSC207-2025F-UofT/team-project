package app;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame application = new AppBuilder()
                    .addMapView()
                    .addAddWaypointUseCase()
                    .addMoveWaypointUseCase()
                    .addFindPathUseCase()
                    .addLookUpPlaceNameUseCase()
                    .build();

            application.pack();
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
