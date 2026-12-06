package data_visualizer_app.use_case.export;
import data_visualizer_app.entity.DataTable;
import java.util.List;
import java.awt.image.BufferedImage;

public interface SaveDataAccessInterface {
    void saveCsv(DataTable dataTable, String filepath);
    void saveJpg(BufferedImage chartImage, String filepath);
    void savePdf(DataTable dataTable, BufferedImage chartImage, String filepath);
}
