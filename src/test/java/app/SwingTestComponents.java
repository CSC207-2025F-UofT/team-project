package app;

import java.awt.Component;
import java.awt.Container;
import java.util.function.Predicate;

final class SwingTestComponents {
    private SwingTestComponents() {
    }

    static <T extends Component> T find(Component root, Class<T> type, Predicate<T> matches) {
        if (type.isInstance(root) && matches.test(type.cast(root))) {
            return type.cast(root);
        }
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                T found = find(child, type, matches);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
