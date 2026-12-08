package InterfaceAdapter.FillQuestionnaire;

import UseCases.FillQuestionnaire.FillQuestionnaireInputBoundary;
import UseCases.FillQuestionnaire.FillQuestionnaireInputData;

public class FillQuestionnaireController {
    private final FillQuestionnaireInputBoundary fillQuestionnaireInteractor;

    public FillQuestionnaireController(FillQuestionnaireInputBoundary fillQuestionnaireInteractor){
        this.fillQuestionnaireInteractor = fillQuestionnaireInteractor;
    }

    /**
     * Executes the fill questionnaire use case.
     */
    public void execute(String workHabit, String favDrink, String eveningHabit, String favConvo, String favDestination, 
        String sleepHabit, String milkCereal) {
        final FillQuestionnaireInputData inputData = new FillQuestionnaireInputData(workHabit, favDrink, eveningHabit, favConvo, 
            favDestination, sleepHabit, milkCereal);
        fillQuestionnaireInteractor.execute(inputData);
    }
}
