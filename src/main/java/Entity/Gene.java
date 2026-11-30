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
                validateName(orthologName);
                this.orthologNames.add(orthologName.trim());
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
        return orthologNames.contains(orthologName);
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Gene name cannot be empty.");
        }
    }
}