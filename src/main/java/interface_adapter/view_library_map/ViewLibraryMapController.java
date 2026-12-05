package interface_adapter.view_library_map;

import use_case.view_library_map.ViewLibraryMapInputBoundary;
import use_case.view_library_map.ViewLibraryMapInputData;

public class ViewLibraryMapController {

    private final ViewLibraryMapInputBoundary interactor;

    public ViewLibraryMapController(
            ViewLibraryMapInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String libraryId) {
        ViewLibraryMapInputData inputData =
                new ViewLibraryMapInputData(libraryId);

        interactor.execute(inputData);
    }
}
