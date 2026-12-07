package use_case.save_paper;

import app.PersonalLibraryAppBuilder;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class SavePaperSearchResultsDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame application = new PersonalLibraryAppBuilder("demo-user")
                    .addSearchPaperView()
                    .addViewSavedPapersView()
                    .addViewSavedPapersUseCase()
                    .addLibraryRemovalUseCase()
                    .build();
            application.setTitle("Search and My Library — Save / Remove demo");
            application.setSize(1100, 750);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
