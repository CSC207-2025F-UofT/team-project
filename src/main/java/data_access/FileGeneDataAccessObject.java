package data_access;

import entity.Gene;
import org.json.JSONArray;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileGeneDataAccessObject
        extends GeneDataAccessObject {

    private final Path filePath;

    private final GeneMapper mapper = new GeneMapper();

    public FileGeneDataAccessObject(Path filePath) {
        this.filePath = filePath;
        loadFromFile();
    }

    @Override
    public void save(Gene gene) {
        super.save(gene);
        saveToFile();
    }

    @Override
    public void delete(String id) {
        super.delete(id);
        saveToFile();
    }

    private void saveToFile() {

        JSONArray array = new JSONArray();

        for (Gene gene : getAllGenes()) {
            array.put(mapper.toJSON(gene));
        }

        try {
            Files.createDirectories(
                    filePath.toAbsolutePath().getParent());

            Files.writeString(filePath, array.toString(4));

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save gene data.", e);
        }
    }

    private void loadFromFile() {

        if (Files.notExists(filePath)) {
            return;
        }

        try {
            String content = Files.readString(filePath);

            JSONArray array = new JSONArray(content);

            for (int i = 0; i < array.length(); i++) {

                Gene gene = mapper.fromJSON(
                        array.getJSONObject(i));

                super.save(gene);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to load gene data.", e);
        }
    }
}