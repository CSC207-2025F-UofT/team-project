package UseCases.Core;

import java.util.HashMap;
import java.util.Map;

/**
 * Data structure storing a user's responses to the questionnaire
 */
public class UserQuestionnaireData {
    private final String username;
    private HashMap<String, Object> data;

    public UserQuestionnaireData(String username, HashMap<String, Object> data) {
        this.username = username;
        this.data = data;
    }

    public UserQuestionnaireData(String username) {
        this.username = username;
        this.data = new HashMap<>();
    }

    /**
     * @return the username of the associated user
     */
    public String getUsername() {
        return username;
    }

    public HashMap<String, Object> getData() {
        return data;
    }

    public Object getData(String key) {
        return data.get(key);
    }

    private void setData(HashMap<String, Object> data) {
        this.data = data;
    }

    /**
     * @param key the key of the entry
     * @param value the new value of the entry
     * @return whether the key is new
     */
    public boolean updateData(String key, Object value) {
        boolean keyIsNew = !data.containsKey(key);
        data.put(key, value);
        return keyIsNew;
    }

    public static class UserQuestionnaireDataBuilder {
        private final String username;

        private String workHabit;
        private String favDrink;
        private String eveningHabit;
        private String favConvo;
        private String favDestination;
        private String sleepHabit;
        private String milkCereal;

        public UserQuestionnaireDataBuilder(String username) {
            this.username = username;
        }

        public UserQuestionnaireData build() throws IllegalStateException {
            UserQuestionnaireData data = new UserQuestionnaireData(username);
            if (workHabit == null) {
                throw new IllegalStateException("workHabit is null");
            }
            if (favDrink == null) {
                throw new IllegalStateException("favDrink is null");
            }
            if (eveningHabit == null) {
                throw new IllegalStateException("eveningHabit is null");
            }
            if (favConvo == null) {
                throw new IllegalStateException("favConvo is null");
            }
            if (favDestination == null) {
                throw new IllegalStateException("favDestination is null");
            }
            if (sleepHabit == null) {
                throw new IllegalStateException("sleepHabit is null");
            }
            if (milkCereal == null) {
                throw new IllegalStateException("milkCereal is null");
            }
            HashMap<String, Object> record = new HashMap<String, Object>(Map.of(
                    "workHabit", workHabit,
                    "favDrink", favDrink,
                    "eveningHabit", eveningHabit,
                    "favConvo", favConvo,
                    "favDestination", favDestination,
                    "sleepHabit", sleepHabit,
                    "milkCereal", milkCereal
            ));
            data.setData(record);
            return data;
        }

        public UserQuestionnaireDataBuilder setWorkHabit(String workHabit) {
            this.workHabit = workHabit;
            return this;
        }

        public UserQuestionnaireDataBuilder setFavDrink(String favDrink) {
            this.favDrink = favDrink;
            return this;
        }

        public UserQuestionnaireDataBuilder setEveningHabit(String eveningHabit) {
            this.eveningHabit = eveningHabit;
            return this;
        }

        public UserQuestionnaireDataBuilder setFavConvo(String favConvo) {
            this.favConvo = favConvo;
            return this;
        }

        public UserQuestionnaireDataBuilder setFavDestination(String favDestination) {
            this.favDestination = favDestination;
            return this;
        }

        public UserQuestionnaireDataBuilder setSleepHabit(String sleepHabit) {
            this.sleepHabit = sleepHabit;
            return this;
        }

        public UserQuestionnaireDataBuilder setMilkCereal(String milkCereal) {
            this.milkCereal = milkCereal;
            return this;
        }
    }
}
