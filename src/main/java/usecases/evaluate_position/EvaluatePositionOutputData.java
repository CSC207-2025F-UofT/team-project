package usecases.evaluate_position;

public class EvaluatePositionOutputData {
    private double evaluation;
    private boolean success;

    public EvaluatePositionOutputData(double evaluation, boolean success) {
        this.evaluation = evaluation;
        this.success = success;
    }

    public double getEvaluation() {
        return evaluation;
    }

    public boolean isSuccess() {
        return success;
    }
}
