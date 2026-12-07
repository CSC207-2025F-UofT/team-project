package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Main {

    private Main() {
    }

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
