package interface_adapter;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import view.CanvasView;

import javax.swing.*;
import java.awt.*;

/**
 * Temporary class to see how the canvas view looks.
 */
public class CanvasViewPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {


            // Create a dummy ViewModel
            CanvasViewModel viewModel = new CanvasViewModel();
            CanvasState state = new CanvasState();
            state.setTitle("My Drawing");
            state.setCanvasWidth(800);
            state.setCanvasHeight(600);
            state.setCanvasColour(Color.WHITE);
            viewModel.setState(state);

            // Create the view
            CanvasView canvasView = new CanvasView(viewModel);

            // Display it
            JFrame frame = new JFrame("Canvas Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 800);
            frame.setLocationRelativeTo(null);
            frame.add(canvasView);
            frame.setVisible(true);
        });
    }
}
