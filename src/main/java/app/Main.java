package app;

import data_access.CosineCompatibilityScorer;
import interface_adapter.suggestion.SuggestionController;
import interface_adapter.suggestion.SuggestionPresenter;
import interface_adapter.suggestion.SuggestionViewModel;
import use_case.suggest_clothing.SuggestClothingInputBoundary;
import use_case.suggest_clothing.SuggestClothingInteractor;
import data_access.FakeClothingEmbedder;
import data_access.LegacyWardrobeMigration;
import data_access.LocalImageStore;
import data_access.SqliteDatabase;
import data_access.SqliteRepository;
import interface_adapter.outfit.OutfitController;
import interface_adapter.outfit.OutfitPresenter;
import interface_adapter.outfit.OutfitViewModel;
import interface_adapter.wardrobe.WardrobeController;
import interface_adapter.wardrobe.WardrobePresenter;
import interface_adapter.wardrobe.WardrobeViewModel;
import use_case.outfit.OutfitInputBoundary;
import use_case.outfit.OutfitInteractor;
import use_case.add_clothing.AddClothingInputBoundary;
import use_case.add_clothing.AddClothingInteractor;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import view.OutfitView;
import view.WardrobeView;
import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Path databaseFile = Path.of("data", "wardrobe.db");
            FakeClothingEmbedder embedder = new FakeClothingEmbedder();
            LegacyWardrobeMigration.apply(databaseFile, embedder, FakeClothingEmbedder.MODEL_ID);
            SqliteRepository repository = new SqliteRepository(
                    new SqliteDatabase(databaseFile, FakeClothingEmbedder.MODEL_ID));

            // Wardrobe / Add Clothing use case (UC1)
            WardrobeViewModel wardrobeModel = new WardrobeViewModel();
            WardrobePresenter wardrobePresenter = new WardrobePresenter(wardrobeModel);
            AddClothingInputBoundary addClothing = new AddClothingInteractor(
                    repository, new LocalImageStore(Path.of("wardrobe_images")),
                    embedder, wardrobePresenter);
            WardrobeController wardrobeController = new WardrobeController(addClothing, wardrobeModel);

            // Outfit use case (UC3)
            OutfitViewModel outfitModel = new OutfitViewModel();
            OutfitPresenter outfitPresenter = new OutfitPresenter(outfitModel);
            OutfitInputBoundary outfitInteractor = new OutfitInteractor(repository, outfitPresenter);
            OutfitController outfitController = new OutfitController(outfitInteractor, outfitModel);

            // Switch to web API adapter later.
            // TODO: Pass the suggestionModel and suggestionController into the outfit editor.
            SuggestionViewModel suggestionModel = new SuggestionViewModel();
            SuggestClothingInputBoundary suggestInteractor = new SuggestClothingInteractor(
                    repository, new CosineCompatibilityScorer(), new SuggestionPresenter(suggestionModel));
            SuggestionController suggestionController = new SuggestionController(suggestInteractor, suggestionModel);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Wardrobe", new WardrobeView(wardrobeController, wardrobeModel));
            tabs.addTab("Outfits", new OutfitView(outfitController, outfitModel));
            // Outfits tab needs to see clothing that was just added.
            tabs.addChangeListener(e -> {
                if (tabs.getSelectedIndex() == 1) {
                    outfitController.load(null);
                }
            });

            JFrame frame = new JFrame("Wear House");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(tabs);
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            wardrobeController.load();
            outfitController.load(null);
        });
    }
}
