package entity;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class Gene {
    private String name;
    private Set<String> geneNames;

    public Gene(String name, Set<String> geneNames) {
        rename(name);
        setGeneNames(geneNames);
    }

    public String getName() {
        return name;
    }

    public Set<String> getGeneNames() {
        return geneNames;
    }

    public void rename(String newName) {
        name = validateName(newName);
    }

    public void setGeneNames(Set<String> newGeneNames) {
        if (newGeneNames == null) {
            throw new IllegalArgumentException("Gene names cannot be null.");
        }
        Set<String> copy = new LinkedHashSet<>();
        for (String alias : newGeneNames) {
            copy.add(validateName(alias));
        }
        geneNames = Collections.unmodifiableSet(copy);
    }

    private static String validateName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Gene name cannot be blank.");
        }
        return value.strip();
    }
}