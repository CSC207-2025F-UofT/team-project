package interface_adapter.logged_in;

import java.util.Objects;

public record SelectedBody(String id, String nameOrDesignation) {
    public SelectedBody {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(nameOrDesignation, "nameOrDesignation must not be null");
        if (id.isBlank() || nameOrDesignation.isBlank()) {
            throw new IllegalArgumentException("body id and name or designation must not be blank");
        }
    }
}