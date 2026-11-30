package use_case.add_productivity;

import entities.CognitiveData;
import java.time.*;
import java.util.List;

public interface ProductivityDataAccessInterface {
    public List<CognitiveData> fetchByUsername(String username);

    void updateProductivity(String username, LocalDate date, Double productivity);
}
