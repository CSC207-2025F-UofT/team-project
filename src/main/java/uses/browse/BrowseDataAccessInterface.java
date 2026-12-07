package uses.browse;

/** What the browse use case needs from storage. */
public interface BrowseDataAccessInterface {
    ProductBlock loadFirstBlock(int blockSize, BrowseFilters filters);

    ProductBlock loadNextBlock();
}
