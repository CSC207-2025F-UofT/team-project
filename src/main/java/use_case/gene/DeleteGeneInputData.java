package use_case.gene;

public class DeleteGeneInputData {

    private final String id;

    public DeleteGeneInputData(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}