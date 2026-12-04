package use_case.TestSelection;

/**
 * The Input Data for the Test Selection Use Case.
 */

public class TestSelectionInputData {

    private final String username;
    private final String testType;

    public TestSelectionInputData(String username, String testType)
    {
        this.username = username;
        this.testType = testType;
    }

    public TestSelectionInputData(String username)
    {
        this.username = username;
        this.testType = "";
    }

    public String getUsername() {
        return username;
    }

    public String getTestType() { return testType;}
}
