package Development.Generators;

import UseCases.Core.UserQuestionnaireData;

public class UserQuestionnaireGenerator {
    public static UserQuestionnaireData generate(String username) {
        UserQuestionnaireData.UserQuestionnaireDataBuilder builder //TODO: replace with actual keywords
                = new UserQuestionnaireData.UserQuestionnaireDataBuilder(username)
                .setEveningHabit(GeneratorManager.getInstance().generateRandomNoun())
                .setFavConvo(GeneratorManager.getInstance().generateRandomNoun())
                .setFavDestination(GeneratorManager.getInstance().generateRandomNoun())
                .setFavDrink(GeneratorManager.getInstance().generateRandomNoun())
                .setMilkCereal(GeneratorManager.getInstance().generateRandomNoun())
                .setSleepHabit(GeneratorManager.getInstance().generateRandomNoun())
                .setWorkHabit(GeneratorManager.getInstance().generateRandomNoun());
        return builder.build();
    }
}
