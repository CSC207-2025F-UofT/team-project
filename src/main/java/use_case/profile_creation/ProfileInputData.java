package use_case.profile_creation;

import java.util.ArrayList;

public class ProfileInputData {

    private static String name = "";
    private final int year;
    private final ArrayList<String> program;
    private final ArrayList<String> courses;
    private final String description;
    private final String contact;
    private final float rate;

    public ProfileInputData(String name, float price, ArrayList<String> program, int year, ArrayList<String> courses, String description, String contact) {
        this.name = name;
        this.rate = price;
        this.year = year;
        this.program = program;
        this.courses = courses;
        this.description = description;
        this.contact = contact;
    }

    public static String getTutorName() {
        return name;
    }

    public float getRate() {
        return rate;
    }

    public int getYear() {
        return year;
    }

    public ArrayList<String> getProgram() {
        return program;
    }

    public ArrayList<String> getCourses() {
        return courses;
    }

    public String getDescription() {
        return description;
    }

    public String getContact() {
        return contact;
    }
}
