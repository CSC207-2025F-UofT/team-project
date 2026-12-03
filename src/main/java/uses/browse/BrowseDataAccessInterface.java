package uses.browse;

public interface BrowseDataAccessInterface {
    ProductBlock loadFirstBlock(int blockSize, BrowseFilters filters);

    ProductBlock loadNextBlock();
}
