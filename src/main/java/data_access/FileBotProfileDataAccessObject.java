package data_access;

import entity.BotProfile;
import use_case.configure_bot.ConfigureBotDataAccessInterface;

import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Saves the computer opponent's configuration to a file and loads it back.
 *
 * <p>Skeleton only; not implemented yet.
 */
public class FileBotProfileDataAccessObject implements ConfigureBotDataAccessInterface {

    JSONObject data;
    private final Path file;

    public FileBotProfileDataAccessObject(Path file) {
        if (file == null || file.getFileName() == null) {
            throw new IllegalArgumentException("file must name a file");
        }
        this.file = file.toAbsolutePath();
    }

    @Override
    public void save(BotProfile botProfile) {
        data = new JSONObject();
        data.put("styleName", botProfile.getStyleName());
        data.put("aggression", botProfile.getAggression());
        try {
            Files.writeString(file, data.toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void read() {
        try {
            String json = Files.readString(file);
            data = new JSONObject(json);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getStyleName() {
        return data.getString("styleName");
    }

    @Override
    public int getAggression() {
        return data.getInt("aggression");
    }

}
