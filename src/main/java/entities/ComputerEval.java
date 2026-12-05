package entities;

public class ComputerEval {
    private double evaluation;
    private String nextMove;
    private String description;

    public ComputerEval(double evaluation, String nextMove, String description){
        this.description = description;
        this.evaluation = evaluation;
        this.nextMove = nextMove;
    }

    public double getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(double evaluation) {
        this.evaluation = evaluation;
    }

    public String getNextMove() {
        return nextMove;
    }

    public void setNextMove(String nextMove) {
        this.nextMove = nextMove;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
