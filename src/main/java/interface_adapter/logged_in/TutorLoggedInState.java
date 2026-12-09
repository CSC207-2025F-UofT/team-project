package interface_adapter.logged_in;

import java.util.ArrayList;

public class TutorLoggedInState {
    private String name = "";
    private ArrayList<String> program = new ArrayList();
    private int year;
    private float rate;
    private float rating;
    private ArrayList<String> courses = new ArrayList<>();
    private String description = "";
    private String contact = "";
    private ArrayList<String> reviews = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public ArrayList<String> getProgram() { return program; }
    public void setProgram(ArrayList<String> program) { this.program = program; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public float getRate() { return rate; }
    public void setRate(float rate) { this.rate = rate; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public ArrayList<String> getCourses() { return courses; }
    public void setCourses(ArrayList<String> courses) { this.courses = courses; }

    public ArrayList<String> getReviews() {return reviews;}
    public void setReviews(ArrayList<String> reviews) {this.reviews = reviews;}
}
