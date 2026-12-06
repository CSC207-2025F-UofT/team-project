package use_case.study_spot;

import entity.GameStatus;

public class StudySpotOutputData {

    private final String result;
    private final String message;
    private final long reactionTime;
    private final int energy;
    private final int sanity;
    private final int academicSurvival;
    private final int money;
    private final int day;
    private final int remainingTimeBlocks;
    private final String currentLocationId;
    private final GameStatus status;

    public StudySpotOutputData(String result, String message, long reactionTime, int energy, int sanity, int academicSurvival,
                               int money, int day, int remainingTimeBlocks, String currentLocationId, GameStatus status) {
        this.result = result;
        this.message = message;
        this.reactionTime = reactionTime;
        this.energy = energy;
        this.sanity = sanity;
        this.academicSurvival = academicSurvival;
        this.money = money;
        this.day = day;
        this.remainingTimeBlocks = remainingTimeBlocks;
        this.currentLocationId = currentLocationId;
        this.status = status;
    }

    public String getResult(){
        return result;
    }

    public String getMessage(){
        return message;
    }

    public long getReactionTime(){
        return reactionTime;
    }

    public int getEnergy(){
        return energy;
    }

    public int getSanity(){
        return sanity;
    }

    public int getAcademicSurvival(){
        return academicSurvival;
    }

    public int getMoney(){
        return money;
    }

    public int getDay(){
        return day;
    }

    public int getRemainingTimeBlocks(){
        return remainingTimeBlocks;
    }

    public String getCurrentLocationId(){
        return currentLocationId;
    }

    public GameStatus getStatus(){
        return status;
    }
}
