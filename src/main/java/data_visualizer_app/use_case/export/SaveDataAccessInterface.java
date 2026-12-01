package data_visualizer_app.use_case.export;
import java.util.List;
import java.awt.image.BufferedImage;

public interface SaveDataAccessInterface {
    void saveCsv(List<List<String>> data, String filepath);
    void saveJpg(BufferedImage chartImage, String filepath);
    void savePdf(List<List<String>> data, BufferedImage chartImage, String filepath);
}
