package interface_adapter.configure_bot;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Provider choices and credential controls available to the opponent settings screen. */
public interface OpponentProviderSettings {
    List<String> providerNames();

    String selectedProvider();

    /** Switches the running opponent. Failure to remember the selection is reported after switching. */
    void selectProvider(String name);

    /** Returns controls bound to the named provider, including after the player switches providers. */
    Keys keys(String name);

    /** The operations available for one provider's credentials. */
    final class Keys {
        private final Predicate<char[]> set;
        private final Runnable clear;
        private final Consumer<char[]> remember;
        private final Runnable forget;

        public Keys(Predicate<char[]> set, Runnable clear, Consumer<char[]> remember, Runnable forget) {
            this.set = Objects.requireNonNull(set);
            this.clear = Objects.requireNonNull(clear);
            this.remember = remember;
            this.forget = forget;
        }

        public boolean setSessionApiKey(char[] key) {
            return set.test(key);
        }

        public void clearSessionApiKey() {
            clear.run();
        }

        public boolean canSave() {
            return remember != null && forget != null;
        }

        public void rememberApiKey(char[] key) {
            if (!canSave()) {
                throw new IllegalStateException("Device credential storage is unavailable.");
            }
            remember.accept(key);
        }

        public void forgetApiKey() {
            if (!canSave()) {
                throw new IllegalStateException("Device credential storage is unavailable.");
            }
            forget.run();
        }
    }
}
