package Battle_Folder;

public abstract class CardAbstract {
    private final String name;
    private int hp;
    private final int atk;
    private final boolean owner; // True for the blue team, false for the Red Team
    private final String image;

    protected CardAbstract(String name, int hp, int atk, boolean owner) {
        this.name = name;
        this.hp = hp;
        this.atk = atk;
        this.owner = owner;
        this.image = findImage(name);
    }

    /** Copies a card when it changes phase, so damage carries over. */
    protected CardAbstract(CardAbstract other) {
        this(other.name, other.hp, other.atk, other.owner);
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

    public boolean BlueIsOwner() {
        return owner;
    }

    public String getImage() {
        return image;
    }

    public void ModifyHealth(int amount) {
        hp = Math.max(0, hp + amount);
    }

    private static String findImage(String name) {
        return "images/" + name + ".png"; // change to match your folder
    }
}