package uses.browse;

public final class BrowseInputData {
    private final int blockSize;
    private final boolean firstBlock;

    public BrowseInputData(int blockSize, boolean firstBlock) {
        this.blockSize = blockSize;
        this.firstBlock = firstBlock;
    }

    public int getBlockSize() {
        return blockSize;
    }

    public boolean isFirstBlock() {
        return firstBlock;
    }
}
