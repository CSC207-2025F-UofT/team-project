package use_case.MemoryTest;

/**
 * The Input Data for the Memory Test Use Case.
 */

public class MemoryTestInputData {
    private final String username;

    public MemoryTestInputData(String username)
    {
        this.username = username;
    }

    String getUsername() {
        return username;
    }
}
