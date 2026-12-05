package interface_adapter;
import data_access.SavedProjectsDataAccess;
import data_access.SearchForImageDataAccessObject;
import entity.Project;
import interface_adapter.canvas.CanvasViewModel;
import javax.swing.*;

public class CanvasViewPreview {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Canvas Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(CanvasEditorFactory.create(new Project("My Drawing"),
                    new SavedProjectsDataAccess(), new CanvasViewModel()));
            frame.setSize(1200, 800);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
