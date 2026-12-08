package Development.Generators;

import UseCases.Core.UserQuestionnaireData;

import java.util.Random;

public class UserQuestionnaireGenerator {
    public static String[] EVENING_HABIT = {"Go out", "Stay in"};
    public static String[] FAV_CONVO = {"Office gossip", "Networking & promotions", "Lives outside work"};
    public static String[] FAV_DESTINATION = {"Beach", "Mountains", "Stay at home"};
    public static String[] FAV_DRINK = {"Coffee", "Tea", "Soda", "Water"};
    public static String[] MILK_CEREAL = {"Milk", "Cereal"};
    public static String[] SLEEP_HABIT = {"Early bird", "Night owl"};
    public static String[] WORK_HABIT = {"Workaholic", "Slacker", "Good work-life balance"};
    public static UserQuestionnaireData generate(String username) {
        Random random = new Random();
        UserQuestionnaireData.UserQuestionnaireDataBuilder builder
                = new UserQuestionnaireData.UserQuestionnaireDataBuilder(username)
                .setEveningHabit(EVENING_HABIT[random.nextInt(EVENING_HABIT.length)])
                .setFavConvo(FAV_CONVO[random.nextInt(FAV_CONVO.length)])
                .setFavDestination(FAV_DESTINATION[random.nextInt(FAV_DESTINATION.length)])
                .setFavDrink(FAV_DRINK[random.nextInt(FAV_DRINK.length)])
                .setMilkCereal(MILK_CEREAL[random.nextInt(MILK_CEREAL.length)])
                .setSleepHabit(SLEEP_HABIT[random.nextInt(SLEEP_HABIT.length)])
                .setWorkHabit(WORK_HABIT[random.nextInt(WORK_HABIT.length)]);
        return builder.build();
    }
}
