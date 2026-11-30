package app;

import data_access.FileGeneDataAccessObject;
import data_access.FileGeneInteractionDataAccessObject;
import view.GeneManagementView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.nio.file.Path;

public class GeneManagementDemo {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // 1. Data persistence
            Path dataDirectory = Path.of(
                    System.getProperty("user.home"),
                    ".csc207-gene-demo");

            FileGeneDataAccessObject geneDAO =
                    new FileGeneDataAccessObject(
                            dataDirectory.resolve("genes.json"));

            FileGeneInteractionDataAccessObject interactionDAO =
                    new FileGeneInteractionDataAccessObject(
                            dataDirectory.resolve("interactions.json"),
                            geneDAO);

            // 2. Build Gene Management module
            GeneManagementBuilder builder =
                    new GeneManagementBuilder(
                            geneDAO,
                            interactionDAO,
                            id -> false);

            GeneManagementView view = builder.build();

            // 3. Launch application
            JFrame frame = new JFrame("Gene Management");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}