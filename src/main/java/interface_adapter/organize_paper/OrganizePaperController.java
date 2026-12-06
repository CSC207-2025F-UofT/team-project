package interface_adapter.organize_paper;

import java.util.List;
import use_case.organize_paper.OrganizePaperInputBoundary;
import use_case.organize_paper.OrganizePaperInputData;

public class OrganizePaperController {
    private final OrganizePaperInputBoundary interactor;

    public OrganizePaperController(OrganizePaperInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void load() {
        interactor.load();
    }

    public void execute(String url, List<String> geneIds) {
        interactor.execute(new OrganizePaperInputData(url, geneIds));
    }
}
