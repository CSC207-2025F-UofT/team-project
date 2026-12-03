package app;

import data_access.FileJournalDataAccessObject;
import data_access.FilePhotoStorage;
import data_access.GeoapifyMapService;
import data_access.HtmlJournalExporter;
import interface_adapter.export_journal.ExportJournalController;
import interface_adapter.export_journal.ExportJournalPresenter;
import interface_adapter.export_journal.ExportJournalViewModel;
import interface_adapter.search_location.SearchLocationController;
import interface_adapter.search_location.SearchLocationPresenter;
import interface_adapter.write_journal_entry.WriteJournalEntryController;
import interface_adapter.write_journal_entry.WriteJournalEntryPresenter;
import interface_adapter.write_journal_entry.WriteJournalEntryViewModel;
import use_case.export_journal.ExportJournalInteractor;
import use_case.search_location.SearchLocationInteractor;
import use_case.write_journal_entry.WriteJournalEntryInteractor;
import view.ExportJournalView;
import view.WriteJournalEntryView;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Starts the app. For now it only shows the journal views; other use cases' views get wired in here
 * (or in an AppBuilder) as they are written.
 */
public class Main {
    private static final Path DATA_DIRECTORY = Paths.get("data");

    /**
     * Placeholder until the Create Trip use case exists and the user can pick a real trip.
     */
    private static final String DEMO_TRIP_ID = "demo-trip";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShow);
    }

    private static void createAndShow() {
        FileJournalDataAccessObject journalDataAccess =
                new FileJournalDataAccessObject(DATA_DIRECTORY.resolve("journal.json"));
        FilePhotoStorage photoStorage = new FilePhotoStorage(DATA_DIRECTORY.resolve("photos"));

        WriteJournalEntryViewModel viewModel = new WriteJournalEntryViewModel();
        viewModel.getState().setTripId(DEMO_TRIP_ID);
        WriteJournalEntryPresenter presenter = new WriteJournalEntryPresenter(viewModel);
        WriteJournalEntryInteractor interactor =
                new WriteJournalEntryInteractor(journalDataAccess, photoStorage, presenter);
        WriteJournalEntryController controller = new WriteJournalEntryController(interactor);

        // The Location field lives in the journal view, so the search presenter updates the same view model.
        GeoapifyMapService mapService = new GeoapifyMapService(ApiKeys.get(ApiKeys.GEOAPIFY));
        SearchLocationController searchLocationController = new SearchLocationController(
                new SearchLocationInteractor(mapService, new SearchLocationPresenter(viewModel)));
        WriteJournalEntryView view = new WriteJournalEntryView(viewModel, controller, searchLocationController);

        // Export reads the same journal storage, so it sees entries saved in this session.
        ExportJournalViewModel exportViewModel = new ExportJournalViewModel();
        exportViewModel.getState().setTripId(DEMO_TRIP_ID);
        ExportJournalInteractor exportInteractor = new ExportJournalInteractor(
                journalDataAccess, new HtmlJournalExporter(), new ExportJournalPresenter(exportViewModel));
        ExportJournalView exportView =
                new ExportJournalView(exportViewModel, new ExportJournalController(exportInteractor));

        JPanel content = new JPanel(new BorderLayout());
        content.add(view, BorderLayout.CENTER);
        content.add(exportView, BorderLayout.SOUTH);

        JFrame frame = new JFrame("Travel Planner & Journal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(content);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
