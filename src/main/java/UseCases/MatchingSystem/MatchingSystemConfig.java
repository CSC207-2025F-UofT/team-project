package UseCases.MatchingSystem;

public class MatchingSystemConfig {
    private int limit;
    private boolean enforceSameDepartment;

    public MatchingSystemConfig(int limit, boolean enforceSameDepartment) {
        this.limit = limit;
        this.enforceSameDepartment = enforceSameDepartment;
    }

    public MatchingSystemConfig() {
        this(10, false);
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public boolean isEnforceSameDepartment() {
        return enforceSameDepartment;
    }

    public void setEnforceSameDepartment(boolean enforceSameDepartment) {
        this.enforceSameDepartment = enforceSameDepartment;
    }
}
