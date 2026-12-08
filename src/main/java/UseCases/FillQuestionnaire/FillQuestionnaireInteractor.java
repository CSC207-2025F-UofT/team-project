package UseCases.FillQuestionnaire;

import UseCases.Core.UseCaseManager;
import UseCases.Core.UserQuestionnaireData;

import java.sql.SQLException;

import DataAccess.UserInfoDataAccessInterface;
import Entities.User;

public class FillQuestionnaireInteractor implements FillQuestionnaireInputBoundary{
    private final UserInfoDataAccessInterface userInfoDataAccessObject;
    private final FillQuestionnaireOutputBoundary presenter;

    public FillQuestionnaireInteractor(UserInfoDataAccessInterface userInfoDataAccessObject,
        FillQuestionnaireOutputBoundary presenter) {
        this.userInfoDataAccessObject = userInfoDataAccessObject;
        this.presenter = presenter;
    }

    @Override 
    public void execute(FillQuestionnaireInputData inputData) {
        if (inputData.getWorkHabit() == null || inputData.getFavDrink() == null || inputData.getEveningHabit() == null ||
            inputData.getFavConvo() == null || inputData.getFavDestination() == null || inputData.getSleepHabit() == null
            || inputData.getMilkCereal() == null) {
                presenter.prepareFailView("Please answer all questions.");
        }

        final User user = UseCaseManager.getInstance().getCurrentUser();
        final UserQuestionnaireData userQuestionnaireData = new UserQuestionnaireData.UserQuestionnaireDataBuilder(user.getUsername())
            .setWorkHabit(inputData.getWorkHabit())
            .setFavDrink(inputData.getFavDrink())
            .setEveningHabit(inputData.getEveningHabit())
            .setFavConvo(inputData.getFavConvo())
            .setFavDestination(inputData.getFavDestination())
            .setSleepHabit(inputData.getSleepHabit())
            .setMilkCereal(inputData.getMilkCereal())
            .build();

        //update database
        try {
            userInfoDataAccessObject.update(userQuestionnaireData);
        } catch (SQLException e) {
            presenter.prepareSuccessView();
        }

    }
}
