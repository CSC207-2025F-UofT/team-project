package interface_adapter.world_map;

import use_case.open_world_map.OpenWorldMapInputBoundary;

public final class OpenWorldMapController {
    private final OpenWorldMapInputBoundary openWorldMap;

    public OpenWorldMapController(OpenWorldMapInputBoundary openWorldMap) {
        this.openWorldMap = openWorldMap;
    }

    public void execute() {
        openWorldMap.execute();
    }
}
