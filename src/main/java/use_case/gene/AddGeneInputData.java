package use_case.gene;

import java.util.Set;

public class AddGeneInputData {

    private final String name;
    private final Set<String> orthologNames;

    public AddGeneInputData(String name, Set<String> orthologNames) {
        this.name = name;
        this.orthologNames = orthologNames;
    }

    public String getName() {
        return name;
    }

    public Set<String> getOrthologNames() {
        return orthologNames;
    }
}