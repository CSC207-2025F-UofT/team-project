package use_case.organize_paper;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Plain display data: saved URLs, their gene IDs, and the available gene names.
 */
public class OrganizePaperOutputData {
    private final Map<String, List<String>> paperTags;
    private final Map<String, String> geneNames;

    public OrganizePaperOutputData(Map<String, List<String>> paperTags,
                                   Map<String, String> geneNames) {
        final Map<String, List<String>> tags = new LinkedHashMap<>();
        paperTags.forEach((url, ids) -> tags.put(url, List.copyOf(ids)));
        this.paperTags = Collections.unmodifiableMap(tags);
        this.geneNames = Collections.unmodifiableMap(new LinkedHashMap<>(geneNames));
    }

    public Map<String, List<String>> getPaperTags() {
        return paperTags;
    }

    public Map<String, String> getGeneNames() {
        return geneNames;
    }
}
