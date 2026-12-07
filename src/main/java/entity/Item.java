package entity;

/**
 * Something the player can carry, read from items.json. Using it applies
 * its stat effects, gets its buff ready, or both. An item with neither
 * (the Cheat Sheet) works on its own when its moment comes.
 */
public final class Item {
    private final String id;
    private final String name;
    private final String description;
    private final StatEffects effects;
    private final Buff buff;

    public Item(String id, String name, String description, StatEffects effects) {
        this(id, name, description, effects, null);
    }

    public Item(String id, String name, String description, StatEffects effects, Buff buff) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.effects = effects;
        this.buff = buff;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public StatEffects getEffects() { return effects; }
    public Buff getBuff() { return buff; }

    /** True if using the item by hand does something. */
    public boolean hasEffect() {
        return effects.getEnergyDelta() != 0 || effects.getSanityDelta() != 0
                || effects.getAcademicDelta() != 0 || effects.getMoneyDelta() != 0 || buff != null;
    }
}
