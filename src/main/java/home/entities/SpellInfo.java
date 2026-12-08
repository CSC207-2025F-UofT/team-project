package home.entities;

/** Same idea as CardInfo, but for spells. Display the full name, the description and who it targets.
 * Do not display the quick name, we just use that for the battle stuff. */
public class SpellInfo {
    private final String quickName;
    private final String fullName;
    private final String description;
    private final boolean harmful; // true = targets enemies, false = targets teammates

    public SpellInfo(String quickName, String fullName, String description, boolean harmful) {
        this.quickName = quickName;
        this.fullName = fullName;
        this.description = description;
        this.harmful = harmful;
    }

    public String getQuickName() {
        return quickName;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isHarmful() {
        return harmful;
    }
}