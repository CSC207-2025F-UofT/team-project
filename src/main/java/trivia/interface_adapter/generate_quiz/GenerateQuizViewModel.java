package trivia.interface_adapter.generate_quiz;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

/** Observable state for the generate-quiz dialog. */
public final class GenerateQuizViewModel {
    public static final String CATEGORIES = "categories";
    public static final String PREVIEW = "preview";
    public static final String SAVED = "saved";
    public static final String ERROR = "error";
    public static final String ANY_CATEGORY = "Any category";

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private final List<Integer> categoryIds = new ArrayList<>();
    private final List<String> categoryNames = new ArrayList<>();

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        changes.removePropertyChangeListener(listener);
    }

    public void setCategories(List<Integer> ids, List<String> names) {
        categoryIds.clear();
        categoryNames.clear();
        categoryIds.add(0);
        categoryNames.add(ANY_CATEGORY);
        categoryIds.addAll(ids);
        categoryNames.addAll(names);
        changes.firePropertyChange(CATEGORIES, null, List.copyOf(categoryNames));
    }

    /** Category id for a position in the dropdown; 0 means any category. */
    public int getCategoryId(int index) {
        return index < 0 || index >= categoryIds.size() ? 0 : categoryIds.get(index);
    }

    public void fire(String property, String value) {
        changes.firePropertyChange(property, null, value);
    }
}
