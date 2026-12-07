package use_case.gene;

import java.util.Set;

public class EditGeneInputData {

    private final String id;
    private final String name;
    private final Set<String> orthologNames;

    public EditGeneInputData(String id, String name,
                             Set<String> orthologNames) {
        this.id = id;
        this.name = name;
        this.orthologNames = orthologNames;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<String> getOrthologNames() {
        return orthologNames;
    }
}