package entities;

/**
 * represents the result of the computer evaluation of a chess position
 */
public class ComputerEval {
    private double evaluation;
    private String nextMove;
    private String description;

    /**
     * constructs an evaluation with given evaluation, next move of the chess and descriptive text
     * @param evaluation numerical evaluation from computer
     * @param nextMove suggested next move
     * @param description description of the evaluation
     */
    public ComputerEval(double evaluation, String nextMove, String description){
        this.description = description;
        this.evaluation = evaluation;
        this.nextMove = nextMove;
    }

    /**
     * returns the numerical evaluation of chess position
     * @return the numerical evaluation of chess position
     */
    public double getEvaluation() {
        return evaluation;
    }

    /**
     * sets the numerical evaluation of chess position
     * @param evaluation the numerical evaluation from computer to set
     */
    public void setEvaluation(double evaluation) {
        this.evaluation = evaluation;
    }

    /**
     * returns the suggested next move
     * @return the recommended next move
     */
    public String getNextMove() {
        return nextMove;
    }

    /**
     * sets the suggested next move
     * @param nextMove the recommended next move to set
     */
    public void setNextMove(String nextMove) {
        this.nextMove = nextMove;
    }

    /**
     * returns the description of the evaluation
     * @return the description of the evaluation
     */
    public String getDescription() {
        return description;
    }

    /**
     * sets the description of the evaluation
     * @param description description of the evaluation to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
}
