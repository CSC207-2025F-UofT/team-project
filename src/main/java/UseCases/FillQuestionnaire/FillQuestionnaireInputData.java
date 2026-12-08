package UseCases.FillQuestionnaire;

import BoundaryData.InputData;

public class FillQuestionnaireInputData extends InputData{
    private final String workHabit;
    private final String favDrink;
    private final String eveningHabit;
    private final String favConvo;
    private final String favDestination;
    private final String sleepHabit;
    private final String milkCereal;

    public FillQuestionnaireInputData(String workHabit, String favDrink, String eveningHabit, String favConvo,
        String favDestination, String sleepHabit, String milkCereal) {
        this.workHabit = workHabit;
        this.favDrink = favDrink;
        this.eveningHabit = eveningHabit;
        this.favConvo = favConvo;
        this.favDestination = favDestination;
        this.sleepHabit = sleepHabit;
        this.milkCereal = milkCereal;
    }

    public String getWorkHabit() {
        return workHabit;
    }

    public String getFavDrink () {
        return favDrink;
    }

    public String getEveningHabit () {
        return eveningHabit;
    }

    public String getFavConvo () {
        return favConvo;
    }

    public String getFavDestination () {
        return favDestination;
    }

    public String getSleepHabit () {
        return sleepHabit;
    }

    public String getMilkCereal () {
        return milkCereal;
    }
}
