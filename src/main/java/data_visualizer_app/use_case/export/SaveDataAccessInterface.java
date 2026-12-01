package data_visualizer_app.use_case.export;
import java.util.List;

public interface SaveDataAccessInterface {
    void saveData(List<List<String>> data, String filepath);
}
