package use_case.log_workout;

public class ExerciseData {

    private final String name;
    private final int sets;
    private final double repsOrDistance;
    private final double weightOrTime;

    public ExerciseData(
            String name,
            int sets,
            double repsOrDistance,
            double weightOrTime) {
        this.name = name;
        this.sets = sets;
        this.repsOrDistance = repsOrDistance;
        this.weightOrTime = weightOrTime;
    }

    public String getName() {
        return name;
    }

    public int getSets() {
        return sets;
    }

    public double getRepsOrDistance() {
        return repsOrDistance;
    }

    public double getWeightOrTime() {
        return weightOrTime;
    }
}