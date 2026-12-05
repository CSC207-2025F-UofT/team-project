package use_case.delete_stamp;

/**
 * Output data for the Delete Stamp use case: whose stamp was deleted, and which dish it was.
 */
public class DeleteStampOutputData {

    private final String username;
    private final String dishName;

    /**
     * Creates the output of a deleted stamp.
     *
     * @param username the user whose stamp was deleted
     * @param dishName the deleted stamp's dish, for the confirmation message
     */
    public DeleteStampOutputData(String username, String dishName) {
        this.username = username;
        this.dishName = dishName;
    }

    public String getUsername() {
        return username;
    }

    public String getDishName() {
        return dishName;
    }
}
