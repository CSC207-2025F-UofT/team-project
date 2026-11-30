package use_case.play_with_pet;

public class PlayWithPetOutputData {
    private final int hunger;
    private final int happiness;
    private final int health;

    public PlayWithPetOutputData(int hunger, int happiness, int health) {
        this.hunger = hunger;
        this.happiness = happiness;
        this.health = health;
    }

    public int getHunger() {
        return hunger;
    }

    public int getHappiness() {
        return happiness;
    }

    public int getHealth() {
        return health;
    }
}