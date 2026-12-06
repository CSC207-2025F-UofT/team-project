package use_case.routine.delete;

public class DeleteRoutineOutputData {
    private final String id;
    private final String name;

    public DeleteRoutineOutputData(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
