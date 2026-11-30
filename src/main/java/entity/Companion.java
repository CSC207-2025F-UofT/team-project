package entity;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Immutable snapshot so failed saves never change the active state. */
public final class Companion {
    public static final String CHARACTER_NAME = "Luna";
    private final String userName;
    private final int progress;
    private final Set<String> processedIds;

    public Companion(String userName, int progress, Set<String> processedIds) {
        if ((userName != null && userName.isBlank()) || progress < 0 || processedIds == null
                || processedIds.contains(null) || processedIds.stream().anyMatch(String::isBlank)
                || progress != processedIds.size()) {
            throw new IllegalArgumentException("Invalid companion data");
        }
        this.userName = userName;
        this.progress = progress;
        this.processedIds = Collections.unmodifiableSet(new HashSet<>(processedIds));
    }

    public static Companion initial() {
        return new Companion(null, 0, Collections.emptySet());
    }

    public String getUserName() { return userName; }
    public int getProgress() { return progress; }
    public Set<String> getProcessedIds() { return processedIds; }

    public Companion withUserName(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Your name cannot be blank");
        }
        return new Companion(newName.trim(), progress, processedIds);
    }

    public Companion completed(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be blank");
        }
        if (processedIds.contains(id)) {
            return this;
        }
        Set<String> updated = new HashSet<>(processedIds);
        updated.add(id);
        return new Companion(userName, progress + 1, updated);
    }
}
