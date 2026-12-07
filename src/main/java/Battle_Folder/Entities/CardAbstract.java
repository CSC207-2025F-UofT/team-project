package Battle_Folder.Entities;

public abstract class CardAbstract {
    private final String name;
    private int hp;
    private final int atk;
    private final int cost;
    private final boolean owner; // True for the blue team, false for the Red Team
    private final String image;
    private int charges;
    private int abilityCost;
    private boolean ranged;
    private String battleClass;

    public boolean isRanged() {
        return ranged;
    }

    public void setRanged(boolean ranged) {
        this.ranged = ranged;
    }

    protected CardAbstract(String name, int hp, int atk, int cost, boolean owner, int abilityCost, boolean ranged, String battleClass) {
        this.name = name;
        this.hp = hp;
        this.atk = atk;
        this.cost = cost;
        this.owner = owner;
        this.image = findImage(name);
        this.abilityCost = abilityCost;
        this.ranged = ranged;
        this.battleClass = battleClass;
    }

    public int getAbilityCost() {
        return abilityCost;
    }

    public void setAbilityCost(int abilityCost) {
        this.abilityCost = abilityCost;
    }

    /** Copies a card when it changes phase, so damage and charges carry over. */
    protected CardAbstract(CardAbstract other) {
        this(other.name, other.hp, other.atk, other.cost, other.owner,
                other.abilityCost, other.isRanged(), other.getBattleClass());
        this.charges = other.charges;
    }

    /** Returns this card as it should be in the next phase. */
    public abstract CardAbstract nextPhase();

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getAtk() {
        return atk;
    }

    public int getCost() {
        return cost;
    }

    public boolean isOwner() {
        return owner;
    }

    public String getImage() {
        return image;
    }
    public String getBattleClass(){return battleClass;}

    public int getCharges() {
        return charges;
    }

    public void setCharges(int charges) {
        this.charges = charges;
    }

    public void incCharges(){charges += 1;}

    public void ModifyHealth(int amount) {
        hp = Math.max(0, hp + amount);
    }

    public void ModifyAtk(int amount){atk += amount;}

    private static String findImage(String name) {
        return "images/" + name + ".png"; // change to match your folder
    }
}