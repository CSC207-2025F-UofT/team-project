package view;

import entity.Category;
import entity.ClothingItem;
import interface_adapter.generate_outfit.GeneratedOutfitViewModel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.List;

public class GeneratedOutfitPreview {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final GeneratedOutfitViewModel viewModel = new GeneratedOutfitViewModel();
            final GeneratedOutfitView view = new GeneratedOutfitView(viewModel);

            final ClothingItem top = new ClothingItem(
                    "test-top", "Blue T-shirt", Category.TOP, "T-shirt",
                    "Blue", "Casual", false, List.of(0), ""
            );
            final ClothingItem bottom = new ClothingItem(
                    "test-bottom", "Black Jeans", Category.BOTTOM, "Jeans",
                    "Black", "Casual", false, List.of(0), ""
            );

            viewModel.setState(List.of(top, bottom));
            viewModel.firePropertyChanged();

            final JFrame frame = new JFrame("Generated Outfit Preview");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(view);
            frame.setSize(650, 350);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}