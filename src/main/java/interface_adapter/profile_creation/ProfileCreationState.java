package interface_adapter.profile_creation;

import java.util.ArrayList;
import java.util.List;

public class ProfileCreationState {
    private String name = "";
    private ArrayList<String> program = new ArrayList<>();
    private String year = "";
    private float rate = 0;
    private String description = "";
    private String contact = "";
    private List<String> courses = new ArrayList<>();
    private String error = "";
    private boolean editing = false;
    private boolean prefill = false;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public ArrayList<String> getProgram() { return program; }
    public void setProgram(ArrayList<String> program) { this.program = program; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public float getRate() { return rate; }
    public void setRate(float price) { this.rate = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public List<String> getCourses() { return courses; }
    public void setCourses(List<String> courses) { this.courses = courses; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public void setEditing(boolean b) { this.editing = b;}
    public void setPrefill(boolean b) { this.prefill = b;}

    public boolean isPrefill() {return this.prefill;}
    public boolean isEditing() {return this.editing;}
}