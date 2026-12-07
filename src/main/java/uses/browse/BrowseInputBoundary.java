package uses.browse;

/**
 * Input boundary of the browse use case, which loads products a block at a time using the user's
 * search and filters. Controllers call it to run the use case.
 */
public interface BrowseInputBoundary {
    void execute(BrowseInputData inputData);
}
