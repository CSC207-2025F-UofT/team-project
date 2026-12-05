package app;

import data_access.weather.OpenMeteoWeatherGateway;
import data_access.weather.PropertiesWeatherCityStore;
import interface_adapter.weather.WeatherController;
import interface_adapter.weather.WeatherPresenter;
import interface_adapter.weather.WeatherViewModel;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.SwingUtilities;
import use_case.weather.WeatherInteractor;
import view.CompanionPanel;
import view.WeatherBackgrounds;
import view.WeatherPanel;

/** Creates the weather ports and adapters; the window owns the worker's lifetime. */
final class WeatherAssembly implements AutoCloseable {
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "lofi-weather");
        thread.setDaemon(true);
        return thread;
    });
    private final WeatherPanel panel;
    private final WeatherViewModel model;
    private final WeatherController controller;

    WeatherAssembly(Path home, CompanionPanel scene) {
        model = new WeatherViewModel();
        model.addListener(event -> scene.setWeatherStatus(model.getState().getStatus()));
        WeatherPresenter presenter = new WeatherPresenter(model, SwingUtilities::invokeLater);
        PropertiesWeatherCityStore store = new PropertiesWeatherCityStore(
                home.resolve(".lofi-companion/weather-city.properties"));
        WeatherInteractor interactor = new WeatherInteractor(new OpenMeteoWeatherGateway(), store, presenter);
        WeatherBackgrounds backgrounds = new WeatherBackgrounds();
        scene.setSceneBackground(backgrounds.imageFor(use_case.weather.WeatherScene.DEFAULT));
        controller = new WeatherController(interactor, worker);
        panel = new WeatherPanel(controller, model,
                weather -> scene.setSceneBackground(backgrounds.imageFor(weather)));
    }

    WeatherPanel getPanel() {
        return panel;
    }

    WeatherViewModel getModel() {
        return model;
    }

    WeatherController getController() {
        return controller;
    }

    @Override
    public void close() {
        panel.close();
        worker.shutdownNow();
    }
}
