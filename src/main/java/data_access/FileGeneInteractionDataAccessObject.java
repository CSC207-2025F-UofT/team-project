package data_access;

import entity.GeneInteraction;
import org.json.JSONArray;

import use_case.gene.GeneDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileGeneInteractionDataAccessObject
        extends GeneInteractionDataAccessObject {

    private final Path filePath;

    private final GeneDataAccessInterface geneDAO;

    private final GeneInteractionMapper mapper =
            new GeneInteractionMapper();

    public FileGeneInteractionDataAccessObject(
            Path filePath,
            GeneDataAccessInterface geneDAO) {

        this.filePath = filePath;
        this.geneDAO = geneDAO;

        loadFromFile();
    }

    @Override
    public void save(GeneInteraction interaction) {

        super.save(interaction);
        saveToFile();
    }

    @Override
    public void delete(String id) {

        super.delete(id);
        saveToFile();
    }

    private void saveToFile() {

        JSONArray array = new JSONArray();

        for (GeneInteraction interaction :
                getAllInteractions()) {

            array.put(mapper.toJSON(interaction));
        }

        try {
            Files.createDirectories(
                    filePath.toAbsolutePath().getParent());

            Files.writeString(filePath, array.toString(4));

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save interaction data.", e);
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

                GeneInteraction interaction =
                        mapper.fromJSON(
                                array.getJSONObject(i),
                                geneDAO);

                super.save(interaction);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to load interaction data.", e);
        }
    }
}