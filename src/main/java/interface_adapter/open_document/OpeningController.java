package interface_adapter.open_document;

import use_case.open_document.OpeningInputBoundary;
import use_case.open_document.OpeningInputData;

/**
 * Controller for the opening a document use case.
 */
public class OpeningController {

    private final OpeningInputBoundary openingUseCaseInteractor;

    public OpeningController(OpeningInputBoundary openingUseCaseInteractor) {
        this.openingUseCaseInteractor = openingUseCaseInteractor;
    }

    /**
     * Executes the opening a document use case.
     * @param name the name of the document
     * @param accessorName the name of the user trying to open the document
     */
    public void execute(String name, String accessorName) {
        final OpeningInputData openingInputData = new OpeningInputData(name, accessorName);

        openingUseCaseInteractor.execute(openingInputData);
    }

    public void loadAccessibleDocuments(String username) {
        openingUseCaseInteractor.loadAccessibleDocuments(username);
    }
}