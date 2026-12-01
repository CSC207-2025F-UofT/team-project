package interface_adapter.daily_scramble;

import entity.PuzzleType;
import entity.Scramble;

/** Everything the Daily Scramble view needs to display. Text is already formatted for display. */
public class DailyScrambleState {

    public enum Status{
        NOTHING_SELECTED, READY_TO_SOLVE, ALREADY_SOLVED, SOLVE_SAVED, ERROR
        /** 5 different states in the Cuber's flow*/
    }

    private Status status = Status.NOTHING_SELECTED;
    private PuzzleType puzzleType;
    private String scrambleText = "";
    private String solveTimeText = "";
    private String errorMsg = "";

    public Status getStatus(){
        return status;
    }

    public void setStatus(Status status){
        this.status = status;
    }

    public PuzzleType getPuzzleType(){
        return puzzleType;
    }

    public void setPuzzleType(PuzzleType puzzleType){
        this.puzzleType = puzzleType;
    }

    public String getScrambleText(){
        return scrambleText;
    }

    public void setScrambleText(String scrambleText){
        this.scrambleText = scrambleText;
    }

    /** @return the solve time, exactly in the display format */
    public String getSolveTimeText(){
        return solveTimeText;
    }

    public void setSolveTimeText(String solveTimeText){
        this.solveTimeText = solveTimeText;
    }

    public String getErrorMsg(){
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg){
        this.errorMsg = errorMsg;
    }




}
