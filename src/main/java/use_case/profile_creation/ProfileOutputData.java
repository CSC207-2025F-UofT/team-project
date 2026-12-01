package use_case.profile_creation;

import java.util.ArrayList;

public class ProfileOutputData {
    private String name;
    private ArrayList<String> programs;
    private int year;
    private float rate;
    private float rating;
    private ArrayList<String> courses;
    private String description;
    private String contact;

    public ProfileOutputData(String username, ArrayList<String> program, int yr, float price,
                             ArrayList<String> crses, String description, String contact) {
        name = username;
        programs = program;
        year = yr;
        rate = price;
        rating = 0;
        courses = crses;
        description = description;
        contact = contact;
        // assign all seven
    }

    public String getName() { return name; }
    public ArrayList<String> getProgram() { return programs; }
    public int getYear() { return year; }
    public float getRate() { return rate; }
    public float getRating() { return rating; }
    public ArrayList<String> getCourses() { return courses; }
    public String getDescription() { return description; }
    public String getContact() { return contact; }
}
