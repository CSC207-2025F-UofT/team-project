package interface_adapter.world_map;

import use_case.open_world_map.OpenWorldMapInputBoundary;

/** Controller for the Open World Map use case. */
public final class OpenWorldMapController {
    private final OpenWorldMapInputBoundary openWorldMap;

    /**
     * Creates the controller.
     *
     * @param openWorldMap the Open World Map use case
     */
    public OpenWorldMapController(OpenWorldMapInputBoundary openWorldMap) {
        this.openWorldMap = openWorldMap;
    }

    /** Opens the world map for the signed-in user. */
    public void execute() {
        openWorldMap.execute();
    }
}
