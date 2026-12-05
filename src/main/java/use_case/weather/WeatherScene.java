package use_case.weather;

import entity.WeatherReading.Condition;

/** Semantic room state. Use cases do not know how any of these scenes are drawn. */
public enum WeatherScene {
    DEFAULT, SUNNY, CLOUDY, RAIN, SNOW;

    static WeatherScene forCondition(Condition condition) {
        switch (condition) {
            case CLEAR:
                return SUNNY;
            case CLOUDY:
            case FOG:
                return CLOUDY;
            case RAIN:
            case THUNDERSTORM:
                return RAIN;
            case SNOW:
                return SNOW;
            default:
                return DEFAULT;
        }
    }
}
