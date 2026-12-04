package use_case.add_mood;


public class AddMoodInputData {
    private final String username;
    private final String date;
    private final String mood;

    public AddMoodInputData(String username, String date, String mood){
        this.username = username;
        this.date = date;
        this.mood = mood;
    }

    public String getMood() {return mood;}
    public String getDate() {return date;}
    public String getUsername() {return this.username;}
}
