package use_case.save_paper;

import app.PersonalLibraryAppBuilder;
import entity.Paper;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class SavePaperSearchResultsDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame application = new PersonalLibraryAppBuilder("demo-user")
                    .addSavePaperView()
                    .addRemovePaperView()
                    .addSavePaperUseCase()
                    .addRemovePaperUseCase()
                    .setSearchResults(List.of(
                            new Paper("Sample paper one", List.of("Demo author"),
                                    "https://example.com/paper-one", List.of()),
                            new Paper("Sample paper two", List.of("Demo author"),
                                    "https://example.com/paper-two", List.of())))
                    .build();
            application.setTitle("Sample search results — Save / Remove demo");
            application.setSize(650, 300);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
