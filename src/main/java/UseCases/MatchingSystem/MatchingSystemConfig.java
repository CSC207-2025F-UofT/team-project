package UseCases.MatchingSystem;

public class MatchingSystemConfig {
    private int limit = 10;
    private boolean enforce_same_department = false;

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public boolean isEnforce_same_department() {
        return enforce_same_department;
    }

    public void setEnforce_same_department(boolean enforce_same_department) {
        this.enforce_same_department = enforce_same_department;
    }
}
