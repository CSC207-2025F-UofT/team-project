package use_case.save_result;

import java.util.List;

public class SaveResultInputData {
    private final String username;
    private final List<Integer> chosenIndices;
    private final String libraryId;

    public SaveResultInputData(String username, List<Integer> chosenIndices, String libraryId) {
        this.username = username;
        this.chosenIndices = chosenIndices;
        this.libraryId = libraryId;
    }

    public String getUsername() {
        return this.username;
    }

    public List<Integer> getChosenIndices() {
        return this.chosenIndices;
    }

    public String getLibraryId() {
        return this.libraryId;
    }
}
