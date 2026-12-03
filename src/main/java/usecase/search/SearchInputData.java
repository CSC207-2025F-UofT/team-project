package usecase.search;

/**
 * What the user asked to search for.
 *
 * @param query the text typed into the search field, exactly as typed (may be blank)
 */
public record SearchInputData(String query) {
}
