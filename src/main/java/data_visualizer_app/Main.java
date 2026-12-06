package data_visualizer_app;

import javax.swing.*;

public class Main
{
    public static void main(String[] args)
    {
        JFrame frame = new AppBuilder()
                .addLoadFromCSVView()
                .addLoadFromCSVUseCase()
                .addDataToVisualizationView()
                .addDataToVisualizationUseCase()
                .addCustomizeDataView()
                .addCustomizeDataUseCase()
                .addExportUseCase()
                .addRoomUseCase()
                .addFilterView()
                .build();

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
