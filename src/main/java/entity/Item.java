package entity;

/** A data-driven item that can apply an immediate stat effect. */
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
    public StatEffects getStatEffects() { return effects; }
    public Buff getBuff() { return buff; }
    public boolean hasEffect() {
        return effects.getEnergyDelta() != 0 || effects.getSanityDelta() != 0
                || effects.getAcademicDelta() != 0 || effects.getMoneyDelta() != 0 || buff != null;
    }
}
