package use_case.filter_pets;

public class FilterPetsInputData {
    private final String breed;
    private final String size;
    private final String ageGroup;
    private final String gender;

    public FilterPetsInputData(String breed, String size, String ageGroup, String gender) {
        this.breed = breed;
        this.size = size;
        this.ageGroup = ageGroup;
        this.gender = gender;
    }

    public String getBreed(){
        return breed;
    }
    public String getSize(){
        return size;
    }
    public String getAgeGroup(){
        return ageGroup;
    }
    public String getGender(){
        return gender;
    }

}
