package uses.browse;

import lombok.Getter;

/** A browse request. Filter values are unvalidated user text; blank means no filter. */
@Getter
public final class BrowseInputData {
    private final int blockSize;
    private final boolean firstBlock;
    private final String category;
    private final String gender;
    private final String minPrice;
    private final String maxPrice;

    public BrowseInputData(int blockSize, boolean firstBlock) {
        this(blockSize, firstBlock, "", "", "", "");
    }

    public BrowseInputData(int blockSize, boolean firstBlock,
                           String category, String gender, String minPrice, String maxPrice) {
        this.blockSize = blockSize;
        this.firstBlock = firstBlock;
        this.category = category;
        this.gender = gender;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }
}
