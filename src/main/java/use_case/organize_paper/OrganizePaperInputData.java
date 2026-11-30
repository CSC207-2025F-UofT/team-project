package use_case.organize_paper;

import java.util.ArrayList;
import java.util.List;

public class OrganizePaperInputData {
    private final String url;
    private final List<String> geneIds;

    public OrganizePaperInputData(String url, List<String> geneIds) {
        this.url = url;
        this.geneIds = geneIds == null ? List.of() : new ArrayList<>(geneIds);
    }

    public String getUrl() {
        return url;
    }

    public List<String> getGeneIds() {
        return new ArrayList<>(geneIds);
    }
}
