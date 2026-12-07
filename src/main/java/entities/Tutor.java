package entities;

import java.util.List;
import java.util.ArrayList;

/**
 * Tutor class.
 */
// make every attribute private ?? 
public class Tutor extends User {
    public String name;
    public List<String> programs;
    public int year;
    public float rate;
    public float rating = 0; // initialization for rating, instead of in the setter 
    // Note: optional since Java could handle it too // ?? 
    public List<String> courses;
    public String description;
    public String contact;
    private final List<Review> reviews = new ArrayList<>();

    public Tutor(String name, String password) {
        super(name, password);
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRate(float rate) {
        this.rate = rate;
    }

    public void setRating(float rating) { 
        this.rating = rating; 
    }

    public void setYear(int year) { 
        this.year = year; 
    }

    public void setPrograms(List<String> programs) { 
        this.programs = programs; 
    }

    public void setCourses(List<String> courses) { 
        this.courses = courses; 
    }

    public void setContact(String contact) { 
        this.contact = contact; 
    }

    public String getTutorName() { 
        return this.name; 
    }

    public List<String> getCourses() { 
        return this.courses; 
    }

    public List<String> getPrograms() { 
        return this.programs; 
    }

    public float getRating() { 
        return this.rating; 
    }

    public int getYear() { 
        return this.year; 
    }
    
    public float getRate() { 
        return this.rate; 
    }
    
    public String getDescription() { 
        return this.description; 
    }

    public String getContact() { 
        return this.contact; 
    }
    
    public List<Review> getReviews() { 
        return this.reviews; 
    }
    
    public void addReview(Review review) {
        reviews.add(review);
    }
    

}