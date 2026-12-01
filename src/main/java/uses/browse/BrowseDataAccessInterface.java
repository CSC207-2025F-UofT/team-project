package uses.browse;

public interface BrowseDataAccessInterface {
    ProductBlock loadFirstBlock(int blockSize);

    ProductBlock loadNextBlock();
}
