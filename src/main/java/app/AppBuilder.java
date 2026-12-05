package app;

import data_access.FileSceneDataAccess;
import data_access.FileSceneDataAccess.TerrainMapper;
import data_access.InMemorySceneDataAccess;
import data_access.LlmTerrainSource;
import data_access.OfflineTerrainSource;
import entity.Scene;
import entity.BallFactory;
import entity.SimplePhysicsEngine;
import interface_adapter.drop_object.DropObjectController;
import interface_adapter.drop_object.DropObjectPresenter;
import interface_adapter.drop_object.DropObjectViewModel;
import interface_adapter.remove_object.RemoveObjectController;
import interface_adapter.remove_object.RemoveObjectPresenter;
import interface_adapter.remove_object.RemoveObjectViewModel;
import interface_adapter.generate_terrain.GenerateTerrainController;
import interface_adapter.generate_terrain.GenerateTerrainPresenter;
import interface_adapter.load_scene.LoadSceneController;
import interface_adapter.save_scene.SaveSceneController;
import interface_adapter.simulation.ScenePresenter;
import interface_adapter.simulation.SimulationController;
import interface_adapter.simulation.SimulationState;
import interface_adapter.simulation.SimulationViewModel;
import use_case.generate_terrain.GenerateTerrainInteractor;
import use_case.generate_terrain.TerrainSource;
import use_case.load_scene.LoadSceneInteractor;
import use_case.drop_object.DropObjectInteractor;
import use_case.remove_object.RemoveObjectInteractor;
import use_case.save_scene.SaveSceneInteractor;
import use_case.scene.SceneViewData;
import use_case.simulation.PlayInteractor;
import use_case.simulation.RewindInteractor;
import use_case.simulation.SetGravityInteractor;
import use_case.simulation.SetSpeedInteractor;
import use_case.simulation.StepInteractor;
import use_case.simulation.StopInteractor;
import view.ScenePanel;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class AppBuilder {
    private final ScenePanel app;

    public AppBuilder(Scene initialScene, TerrainMapper terrainMapper) {
        InMemorySceneDataAccess scenes = new InMemorySceneDataAccess(initialScene);
        FileSceneDataAccess files = new FileSceneDataAccess(scenes, terrainMapper);
        SceneViewData display = SceneViewData.from(initialScene,
                initialScene.getTerrain() == null ? null : terrainMapper.toHeightGrid(initialScene.getTerrain()));

        SimulationViewModel viewModel = new SimulationViewModel(SimulationState.from(display, ""));
        ScenePresenter presenter = new ScenePresenter(viewModel);
        DropObjectViewModel dropViewModel = new DropObjectViewModel();
        DropObjectController dropController = new DropObjectController(
                new DropObjectInteractor(new BallFactory(),
                        new DropObjectPresenter(dropViewModel, viewModel), scenes));
        RemoveObjectViewModel removeViewModel = new RemoveObjectViewModel();
        RemoveObjectController removeController = new RemoveObjectController(
                new RemoveObjectInteractor(new RemoveObjectPresenter(removeViewModel, viewModel), scenes));
        app = new ScenePanel(presenter, dropController, dropViewModel, removeController, removeViewModel);
        SaveSceneController save = new SaveSceneController(new SaveSceneInteractor(files, presenter));
        LoadSceneController load = new LoadSceneController(new LoadSceneInteractor(files, presenter));
        SimulationController simulation = new SimulationController(
                new PlayInteractor(scenes, presenter),
                new StepInteractor(scenes, presenter, new SimplePhysicsEngine()),
                new StopInteractor(scenes, presenter),
                new SetSpeedInteractor(scenes, presenter),
                new SetGravityInteractor(scenes, presenter),
                new RewindInteractor(scenes, presenter));
        presenter.start(app, save, load, simulation);
        presenter.setGenerateTerrain(new GenerateTerrainController(
                new GenerateTerrainInteractor(terrainSource(), scenes,
                        new GenerateTerrainPresenter(presenter, SwingUtilities::invokeLater))));
    }

    /** OpenRouter when an API key is configured, otherwise the offline keyword-based source. */
    private static TerrainSource terrainSource() {
        return terrainSource(System.getenv("LLM_API_KEY"));
    }

    static TerrainSource terrainSource(String apiKey) {
        return apiKey == null || apiKey.isBlank() ? new OfflineTerrainSource() : LlmTerrainSource.fromEnvironment();
    }

    public AppBuilder addSimulationView() {
        app.addSimulationView();
        return this;
    }

    public AppBuilder addSaveSceneUseCase() {
        app.addFileControls();
        return this;
    }

    public AppBuilder addGenerateTerrainUseCase() {
        app.addPromptPanel();
        return this;
    }

    public AppBuilder addSimulationControlUseCases() {
        app.addSimulationControls();
        return this;
    }

    public JPanel build() {
        return app;
    }
}
