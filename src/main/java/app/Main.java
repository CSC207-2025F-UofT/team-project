package app;

import data_access.LocalImageStore;
import data_access.SqliteOutfitRepository;
import interface_adapter.outfit.*;
import interface_adapter.wardrobe.*;
import use_case.outfit.*;
import use_case.add_clothing.*;
import view.OutfitView;
import view.WardrobeView;
import javax.swing.*;
import java.nio.file.Path;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SqliteOutfitRepository repository = new SqliteOutfitRepository(Path.of("data", "wardrobe.db"));

            // Wardrobe / Add Clothing use case (UC1)
            WardrobeViewModel wardrobeModel = new WardrobeViewModel();
            WardrobePresenter wardrobePresenter = new WardrobePresenter(wardrobeModel);
            AddClothingInputBoundary addClothing = new AddClothingInteractor(
                    repository, new LocalImageStore(Path.of("wardrobe_images")),
                    new FakeClothingEmbedder(), wardrobePresenter);
            WardrobeController wardrobeController = new WardrobeController(addClothing, wardrobeModel);

            // Outfit use case (UC3)
            OutfitViewModel outfitModel = new OutfitViewModel();
            OutfitPresenter outfitPresenter = new OutfitPresenter(outfitModel);
            OutfitInputBoundary outfitInteractor = new OutfitInteractor(repository, outfitPresenter);
            OutfitController outfitController = new OutfitController(outfitInteractor, outfitModel);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Wardrobe", new WardrobeView(wardrobeController, wardrobeModel));
            tabs.addTab("Outfits", new OutfitView(outfitController, outfitModel));
            // Outfits tab needs to see clothing that was just added.
            tabs.addChangeListener(e -> {
                if (tabs.getSelectedIndex() == 1) outfitController.load(null);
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
