package app;

import data_access.FileGeneDataAccessObject;
import data_access.FileGeneInteractionDataAccessObject;
import java.nio.file.Path;

import interface_adapter.gene.*;
import use_case.gene.*;
import view.GeneManagementView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class GeneManagementDemo {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // 1. DAO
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

            // 2. ViewModels
            GeneViewModel geneViewModel =
                    new GeneViewModel();

            GeneInteractionViewModel interactionViewModel =
                    new GeneInteractionViewModel();

            // 3. Presenters
            GenePresenter genePresenter =
                    new GenePresenter(geneViewModel);

            GeneInteractionPresenter interactionPresenter =
                    new GeneInteractionPresenter(interactionViewModel);

            // 4. Interactors
            GeneInteractor geneInteractor =
                    new GeneInteractor(
                            geneDAO,
                            interactionDAO,
                            id -> false,
                            new GeneFactory(),
                            genePresenter);

            GeneInteractionInteractor interactionInteractor =
                    new GeneInteractionInteractor(
                            geneDAO,
                            interactionDAO,
                            new GeneInteractionFactory(),
                            interactionPresenter);

            // 5. Controllers
            GeneController geneController =
                    new GeneController(geneInteractor);

            GeneInteractionController interactionController =
                    new GeneInteractionController(
                            interactionInteractor);

            // 6. View
            GeneManagementView view =
                    new GeneManagementView(
                            geneController,
                            interactionController,
                            geneViewModel,
                            interactionViewModel);

            view.refreshData();

            // 7. Application Window
            JFrame frame = new JFrame("Gene Management");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}