package uses.browse;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A browse request. Filter values are unvalidated user input; blank means no filter. */
@Getter
public final class BrowseInputData {
    private final int blockSize;
    private final boolean firstBlock;
    private final String searchText;
    private final List<String> colors;
    private final String gender;
    private final String minPrice;
    private final String maxPrice;

    public BrowseInputData(int blockSize, boolean firstBlock) {
        this(blockSize, firstBlock, "", Collections.emptyList(), "", "", "");
    }

    public BrowseInputData(int blockSize, boolean firstBlock, String searchText,
                           List<String> colors, String gender, String minPrice,
                           String maxPrice) {
        this.blockSize = blockSize;
        this.firstBlock = firstBlock;
        this.searchText = searchText;
        this.colors = colors == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(colors));
        this.gender = gender;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }
}
