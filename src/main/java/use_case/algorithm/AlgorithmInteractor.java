package use_case.algorithm;

import entity.Category;
import entity.ClothingItem;
import entity.Outfit;
import entity.WeatherData;
import entity.user.UserSession;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Interactor implementing the outfit recommendation use case
 * and the {@link OutfitSelectionMethod} pattern.
 */

public class AlgorithmInteractor implements AlgorithmInputBoundary {
    private static final String DEFAULT_ZIP_CODE = "14853";
    private static final String DEFAULT_COUNTRY_CODE = "US";


    private final AlgorithmDataAccessInterface closetDataAccess;
    private final WeatherDataAccessInterface weatherDataAccess;
    private final AlgorithmOutputBoundary presenter;
    private final OutfitSelectionMethod randomMethod;
    private final OutfitSelectionMethod personalizedMethod;
    private final UserSession userSession;

    /**
     * Constructs an {@code AlgorithmInteractor} with its required dependencies.
     *
     * @param closetDataAccess     data access gateway for closet items
     * @param weatherDataAccess    data access gateway for current weather
     * @param presenter            output boundary for presenting results or errors
     * @param randomMethod         method used in random mode
     * @param personalizedMethod   method used in personalized mode
     * @param userSession        active user session for resolving current username
     */
    public AlgorithmInteractor(AlgorithmDataAccessInterface closetDataAccess,
                               WeatherDataAccessInterface weatherDataAccess,
                               AlgorithmOutputBoundary presenter,
                               OutfitSelectionMethod randomMethod,
                               OutfitSelectionMethod personalizedMethod,
                               UserSession userSession) {
        this.closetDataAccess = closetDataAccess;
        this.weatherDataAccess = weatherDataAccess;
        this.presenter = presenter;
        this.randomMethod = randomMethod;
        this.personalizedMethod = personalizedMethod;
        this.userSession = userSession;
    }

    /**
     * Executes the outfit recommendation: fetches weather and closet items,
     * validates style/preference rules, builds candidate outfits, selects one via
     * the chosen strategy, and notifies the presenter.
     *
     * @param inputData the {@link AlgorithmInputData} driving outfit generation
     */
    @Override
    public void execute(AlgorithmInputData inputData) {
        if (inputData == null) {
            presenter.prepareFailView("Could not read outfit request. Please try again.");
            return;
        }

        String username = resolveUsername(inputData);
        if (username == null) {
            presenter.prepareFailView("Could not determine active user. Please log in again.");
            return;
        }

        String zipCode = (inputData != null && inputData.getZipCode() != null && !inputData.getZipCode().isBlank())
                ? inputData.getZipCode() : DEFAULT_ZIP_CODE;
        String countryCode = (inputData != null && inputData.getCountryCode() != null && !inputData.getCountryCode().isBlank())
                ? inputData.getCountryCode() : DEFAULT_COUNTRY_CODE;

        WeatherData weather = weatherDataAccess.getWeather(zipCode, countryCode);
        if (weather == null) {
            presenter.prepareFailView("Could not retrieve current weather data. Please try again.");
            return;
        }

        List<ClothingItem> closetItems = closetDataAccess.getAllItems(username);
        if (closetItems == null || closetItems.isEmpty()) {
            presenter.prepareFailView("Can't style you: your closet has no items yet.");
            return;
        }

        //if the user doesn't set preferences, random mode gets called
        if (!inputData.isRandomMode() && hasNoPreferences(inputData)) {
            inputData.setRandomMode(true);
        }

        List<ClothingItem> eligibleItems = filterItemsForRequest(closetItems, inputData);
        if (eligibleItems == null) {
            // Style threshold rule (< 2 items in selected style) triggered
            presenter.prepareFailView("Can't style you with the selected style. Try another style or add more items.");
            return;
        }

        List<Outfit> candidates = buildCandidateOutfits(eligibleItems, weather, inputData);
        if (candidates.isEmpty()) {
            presenter.prepareFailView("Can't style you for today's weather with these preferences.");
            return;
        }

        OutfitSelectionMethod method = inputData.isRandomMode() ? randomMethod : personalizedMethod;
        Outfit selected = method.selectOutfit(candidates, inputData);
         /*
          Handle a case where no outfit gets picked
         */
        if (selected == null) {
            presenter.prepareFailView("Can't style you right now. Please try again.");
            return;
        }

        List<AlgorithmOutputData.ItemData> unpackedItems = unpackOutfit(selected);
        String message = "Outfit generated for " + weather.getCondition() + " (" + weather.getTemperature() + "°C).";
        presenter.prepareSuccessView(new AlgorithmOutputData(unpackedItems, message));
    }

    private String resolveUsername(AlgorithmInputData inputData) {
        if (inputData.getUsername() != null && !inputData.getUsername().isBlank()) {
            return inputData.getUsername().trim();
        }
        if (userSession != null
                && userSession.isLoggedIn()
                && userSession.getCurrentUsername() != null
                && !userSession.getCurrentUsername().isBlank()) {
            return userSession.getCurrentUsername().trim();
        }
        return null;
    }

    private List<AlgorithmOutputData.ItemData> unpackOutfit(Outfit outfit) {
        List<AlgorithmOutputData.ItemData> items = new ArrayList<>();

        ClothingItem top = outfit.getTop();
        items.add(new AlgorithmOutputData.ItemData(top.getId(), top.getName(), top.getImagePath()));

        ClothingItem bottom = outfit.getBottom();
        if (bottom != null) {
            items.add(new AlgorithmOutputData.ItemData(bottom.getId(), bottom.getName(), bottom.getImagePath()));
        }

        for (ClothingItem layer : outfit.getLayers()) {
            items.add(new AlgorithmOutputData.ItemData(layer.getId(), layer.getName(), layer.getImagePath()));
        }

        return items;
    }

    /**
     * Checks whether the user left all personalized filters unset or at their default
     * placeholder values so the request can fall back to random mode.
     *
     * @param inputData the {@link AlgorithmInputData} containing style, color, and layering choices
     * @return {@code true} if no specific preference was chosen, {@code false} otherwise
     */
    private boolean hasNoPreferences(AlgorithmInputData inputData) {
        return isUnspecifiedPreference(inputData.getStyle(), "Any", "Choose!")
                && isUnspecifiedPreference(inputData.getTopColor(), "Any", "Choose Top!")
                && isUnspecifiedPreference(inputData.getBottomColor(), "Any", "Choose Bottom!")
                && isUnspecifiedLayering(inputData.getLayeringPreference());
    }

    /**
     * Checks whether a preference string is missing, blank, or matches a default/placeholder
     * option (case-insensitively).
     *
     * @param value        the preference value to check
     * @param placeholders default or prompt labels treated as unset (e.g., "Any", "Choose!")
     * @return {@code true} if {@code value} is unset or matches a placeholder, {@code false} otherwise
     */
    private boolean isUnspecifiedPreference(String value, String... placeholders) {
        if (value == null || value.isBlank()) {
            return true;
        }
        String trimmed = value.trim();
        for (String placeholder : placeholders) {
            if (placeholder.equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether the layering preference is unset or set to an automatic/flexible option
     * such as "Either" or "Choose for me".
     *
     * @param layering the layering preference string to evaluate
     * @return {@code true} if layering is unspecified or flexible, {@code false} if "Yes" or "No" was chosen
     */
    private boolean isUnspecifiedLayering(String layering) {
        if (layering == null || layering.isBlank()) {
            return true;
        }
        String trimmed = layering.trim();
        return "Either".equalsIgnoreCase(trimmed)
                || "Choose for me".equalsIgnoreCase(trimmed)
                || "Choose for me ;p".equalsIgnoreCase(trimmed);
    }

    /**
     * Filters closet items according to mode and user answers.
     * Returns {@code null} when a selected style has fewer than two matching items.
     *
     * @param items     all items from the closet
     * @param inputData user input data and mode flag
     * @return filtered list of {@link ClothingItem}s, or {@code null} if style count rule fails
     */
    private List<ClothingItem> filterItemsForRequest(List<ClothingItem> items,
                                                     AlgorithmInputData inputData) {
        if (inputData.isRandomMode()) {
            return new ArrayList<>(items);
        }

        String style = inputData.getStyle();
        if (style != null && !style.isBlank() && !"Any".equalsIgnoreCase(style)) {
            int matchingStyleCount = 0;
            for (ClothingItem item : items) {
                if (style.equalsIgnoreCase(item.getStyle())) {
                    matchingStyleCount++;
                }
            }
            if (matchingStyleCount < 2) {
                return null;
            }
        }

        List<ClothingItem> filtered = new ArrayList<>();
        for (ClothingItem item : items) {
            boolean matchesStyle = style == null || style.isBlank() || "Any".equalsIgnoreCase(style)
                    || style.equalsIgnoreCase(item.getStyle());
            if (matchesStyle) {
                filtered.add(item);
            }
        }
        return filtered;

    }

    /**
     * Builds valid candidate outfits (top + bottom + layering/see-through rules)
     * that satisfy warmth requirements.
     *
     * @param eligibleItems filtered closet items
     * @param weather       current {@link WeatherData}
     * @param inputData     user preference input data
     * @return list of valid candidate {@link Outfit} objects
     */

    private List<Outfit> buildCandidateOutfits(List<ClothingItem> eligibleItems,
                                               WeatherData weather,
                                               AlgorithmInputData inputData) {
        List<ClothingItem> baseTops = new ArrayList<>();
        List<ClothingItem> layerItems = new ArrayList<>();
        List<ClothingItem> bottoms = new ArrayList<>();

        for (ClothingItem item : eligibleItems) {
            if (item.getCategory() == Category.TOP) {
                if (item.isDress()) {
                    baseTops.add(item);
                } else if (item.isLayer()) {
                    layerItems.add(item);
                } else {
                    baseTops.add(item);
                }
            } else if (item.getCategory() == Category.BOTTOM) {
                bottoms.add(item);
            }
        }

        //determining whether the user wants layers for the outfit
        String pref = inputData.isRandomMode() ? "Either" : inputData.getLayeringPreference();
        boolean requireLayer = "Yes".equalsIgnoreCase(pref);
        boolean allowNoLayer = !"Yes".equalsIgnoreCase(pref);
        boolean allowLayers = !"No".equalsIgnoreCase(pref);

        List<Outfit> allValidOutfits = new ArrayList<>();
        for (ClothingItem top : baseTops) {
            if (top.isDress()) {
                if (allowNoLayer) {
                    addOutfitIfValid(allValidOutfits, new Outfit(top, null), false);
                }
                if (allowLayers) {
                    for (ClothingItem layer : layerItems) {
                        addOutfitIfValid(allValidOutfits, new Outfit(top, null, List.of(layer)), true);
                    }
                }
                continue;
            }

            for (ClothingItem bottom : bottoms) {
                if (allowNoLayer) {
                    addOutfitIfValid(allValidOutfits, new Outfit(top, bottom), false);
                }
                if (allowLayers) {
                    for (ClothingItem layer : layerItems) {
                        addOutfitIfValid(allValidOutfits, new Outfit(top, bottom, List.of(layer)), true);
                    }
                }
            }
        }

        if (requireLayer) {
            List<Outfit> layeredOnly = new ArrayList<>();
            for (Outfit outfit : allValidOutfits) {
                if (!outfit.getLayers().isEmpty()) {
                    layeredOnly.add(outfit);
                }
            }
            allValidOutfits = layeredOnly;
        }

        return selectOutfitsForWeatherWarmth(allValidOutfits, weather);
    }

    //helper for determining whether the outfit is a valid candidate for selection
    private void addOutfitIfValid(List<Outfit> target, Outfit candidate, boolean hasLayer) {
        if (!hasLayer) {
            if (candidate.getBottom() == null) {
                if (candidate.containsCategory(Category.TOP)) {
                    target.add(candidate);
                }
            } else if (candidate.containsCategory(Category.TOP) && candidate.containsCategory(Category.BOTTOM)) {
                target.add(candidate);
            }
            return;
        }

        if (candidate.getBottom() == null) {
            if (candidate.containsCategory(Category.TOP)) {
                target.add(candidate);
            }
        } else if (candidate.containsCategory(Category.TOP) && candidate.containsCategory(Category.BOTTOM)) {
            target.add(candidate);
        }
    }

    /**
     * Filters outfits to those matching {@code weather.getWarmthLevels()}. If none match,
     * falls back to the warmest outfits when too cold or the coolest outfits when too hot.
     *
     * @param outfits all valid candidate outfits
     * @param weather current {@link WeatherData}
     * @return selected candidate outfits for the method to pick from
     */
    private List<Outfit> selectOutfitsForWeatherWarmth(List<Outfit> outfits, WeatherData weather) {
        if (outfits.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> targetWarmthLevels = weather.getWarmthLevels();
        List<Outfit> matching = new ArrayList<>();
        for (Outfit outfit : outfits) {
            if (outfit.supportsAnyWarmthLevel(targetWarmthLevels)) {
                matching.add(outfit);
            }
        }
        if (!matching.isEmpty()) {
            return matching;
        }

        if (targetWarmthLevels == null || targetWarmthLevels.isEmpty()) {
            return outfits;
        }

        int targetMin = Collections.min(targetWarmthLevels);
        int targetMax = Collections.max(targetWarmthLevels);

        // If weather warmth targets are on the cold side, fall back to outfits with highest warmth support
        if (targetMax <= 0) {
            return findWarmestOutfits(outfits);
        }
        // If weather warmth targets are on the warm side, fall back to outfits with lowest warmth support
        if (targetMin >= 0) {
            return findCoolestOutfits(outfits);
        }

        return outfits;
    }

    private List<Outfit> findWarmestOutfits(List<Outfit> outfits) {
        int maxWarmth = Integer.MIN_VALUE;
        for (Outfit outfit : outfits) {
            int max = outfit.getMaxWarmthLevel();
            if (max != Integer.MIN_VALUE && max > maxWarmth) {
                maxWarmth = max;
            }
        }
        if (maxWarmth == Integer.MIN_VALUE) {
            return outfits;
        }
        List<Outfit> warmest = new ArrayList<>();
        for (Outfit outfit : outfits) {
            if (outfit.getMaxWarmthLevel() == maxWarmth) {
                warmest.add(outfit);
            }
        }
        return warmest;
    }

    private List<Outfit> findCoolestOutfits(List<Outfit> outfits) {
        int minWarmth = Integer.MAX_VALUE;
        for (Outfit outfit : outfits) {
            int min = outfit.getMinWarmthLevel();
            if (min != Integer.MAX_VALUE && min < minWarmth) {
                minWarmth = min;
            }
        }
        if (minWarmth == Integer.MAX_VALUE) {
            return outfits;
        }
        List<Outfit> coolest = new ArrayList<>();
        for (Outfit outfit : outfits) {
            if (outfit.getMinWarmthLevel() == minWarmth) {
                coolest.add(outfit);
            }
        }
        return coolest;
    }
}