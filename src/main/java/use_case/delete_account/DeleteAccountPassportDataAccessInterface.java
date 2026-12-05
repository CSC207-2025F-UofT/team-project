package use_case.delete_account;

/**
 * The passport data access method the Delete Account use case needs.
 */
public interface DeleteAccountPassportDataAccessInterface {

    /**
     * Deletes the passport belonging to the given user.
     *
     * @param userId the ID of the user whose passport to delete
     */
    void deletePassport(String userId);
}