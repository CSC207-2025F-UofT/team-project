package entity;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a user-defined gene of interest,
 * including its primary name and ortholog names.
 */
public class Gene {

    private final String name;
    private final Set<String> orthologNames;

    public Gene(String name, Set<String> orthologNames) {
        validateName(name);

        this.name = name.trim();
        this.orthologNames = new HashSet<>();

        // Automatically include the primary gene name.
        this.orthologNames.add(this.name);

        if (orthologNames != null) {
            for (String orthologName : orthologNames) {
                addOrtholog(orthologName);
            }
        }
    }

    public String getName() {
        return name;
    }

    public Set<String> getOrthologNames() {
        return new HashSet<>(orthologNames);
    }

    public boolean containsOrtholog(String orthologName) {
        return orthologName != null
                && orthologNames.contains(orthologName.trim());
    }


    public void addOrtholog(String orthologName) {
        validateName(orthologName);
        orthologNames.add(orthologName.trim());
    }

    public void removeOrtholog(String orthologName) {
        validateName(orthologName);

        if (name.equals(orthologName.trim())) {
            throw new IllegalArgumentException(
                    "Cannot remove the primary gene name.");
        }

        orthologNames.remove(orthologName.trim());
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Gene name cannot be empty.");
        }
    }
}