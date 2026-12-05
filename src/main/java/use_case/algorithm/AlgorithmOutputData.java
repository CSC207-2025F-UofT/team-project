package use_case.algorithm;

import java.util.Collections;
import java.util.List;

/**
 * Output data transfer object carrying generated outfit items
 * from {@link AlgorithmInteractor}
 * to {@link AlgorithmOutputBoundary} upon outfit generation.
 */

public class AlgorithmOutputData {
    public static class ItemData {
        private final String id;
        private final String name;
        private final String imagePath;

        public ItemData(String id,String name, String imagePath) {
            this.id = id;
            this.name = name;
            this.imagePath = imagePath;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getImagePath() {
            return imagePath;
        }
    }

    private final List<ItemData> items;
    private final String message;


    public AlgorithmOutputData(List<ItemData> items) {
        this(items, null);
    }


    /**
     * Constructs an output data payload for the presenter.
     *
     * @param items  the generated {@link ItemData}, or {@code null} if none could be generated
     * @param message status or informational message (such as fallback/style notes)
     */

    public AlgorithmOutputData(List<ItemData> items, String message) {
        this.items = items == null ? List.of() : List.copyOf(items);
        this.message = message;
    }

    /**
     * Returns the generated clothing items.
     *
     * @return the list of {@link ItemData} instances, or {@code null}
     */
    public List<ItemData> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Returns any accompanying status or guidance message.
     *
     * @return the message string
     */
    public String getMessage() {
        return message;
    }
}