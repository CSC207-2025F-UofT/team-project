package entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a user-defined gene of interest,
 * including its primary name and ortholog names.
 */
public class Gene {

    private final String id;
    private String name;
    private final Set<String> orthologNames;

    public Gene(String name, Set<String> orthologNames) {
        this(UUID.randomUUID().toString(), name, orthologNames);
    }

    public Gene(String id, String name, Set<String> orthologNames) {
        validateName(name);

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Gene ID cannot be empty.");
        }

        this.id = id;

        this.name = name.trim();
        this.orthologNames = new HashSet<>();


        if (orthologNames != null) {
            for (String orthologName : orthologNames) {
                addOrtholog(orthologName);
            }
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        validateName(name);
        this.name = name.trim();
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

        orthologNames.remove(orthologName.trim());
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Gene name cannot be empty.");
        }
    }
}