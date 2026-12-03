package use_case.algorithm;

import entity.Category;
import entity.ClothingItem;
import entity.Outfit;
import entity.WeatherData;
//import Profile entity once carmen is done
import java.util.ArrayList;
import java.util.List;

/**
 * Interactor implementing the outfit recommendation use case
 * and the {@link OutfitSelectionMethod} pattern.
 */

/**
 * TODO: SOFIAA
 */
public class AlgorithmInteractor implements AlgorithmInputBoundary {
    private final AlgorithmDataAccessInterface closetDataAccess;
    private final WeatherDataAccessInterface weatherDataAccess;
    private final AlgorithmOutputBoundary presenter;
    private final OutfitSelectionMethod randomMethod;
    private final OutfitSelectionMethod personalizedMethod;

    /**
     * Constructs an {@code AlgorithmInteractor} with its required dependencies.
     *
     * @param closetDataAccess     data access gateway for closet items
     * @param weatherDataAccess    data access gateway for current weather
     * @param presenter            output boundary for presenting results or errors
     * @param randomMethod         method used in random mode
     * @param personalizedMethod   method used in personalized mode
     */
    public AlgorithmInteractor(AlgorithmDataAccessInterface closetDataAccess,
                               WeatherDataAccessInterface weatherDataAccess,
                               AlgorithmOutputBoundary presenter,
                               OutfitSelectionMethod randomMethod,
                               OutfitSelectionMethod personalizedMethod) {
        this.closetDataAccess = closetDataAccess;
        this.weatherDataAccess = weatherDataAccess;
        this.presenter = presenter;
        this.randomMethod = randomMethod;
        this.personalizedMethod = personalizedMethod;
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
        //get the zipCode and coutryCode from the Profile entity by getters (carmen)
        WeatherData weather = weatherDataAccess.getWeather();
        if (weather == null) {
            presenter.prepareFailView("Could not retrieve current weather data. Please try again.");
            return;
        }

        List<ClothingItem> closetItems = closetDataAccess.getAllItems();
        if (closetItems == null || closetItems.isEmpty()) {
            presenter.prepareFailView("Can't style you: your closet has no items yet.");
            return;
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

        AlgorithmOutputData outputData = new AlgorithmOutputData(
                selected,
                true,
                "Outfit generated for " + weather.getCondition() + " (" + weather.getTemperature() + "°C)."
        );
        presenter.prepareSuccessView(outputData);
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

    //THE LAYER PREFERENCES ARE NOT DONE YET
    private List<Outfit> buildCandidateOutfits(List<ClothingItem> eligibleItems,
                                               WeatherData weather,
                                               AlgorithmInputData inputData) {
        List<ClothingItem> tops = new ArrayList<>();
        List<ClothingItem> bottoms = new ArrayList<>();
        for (ClothingItem item : eligibleItems) {
            if (item.getCategory() == Category.TOP) {
                tops.add(item);
            } else if (item.getCategory() == Category.BOTTOM) {
                bottoms.add(item);
            }
        }

        List<Outfit> allValidOutfits = new ArrayList<>();
        for (ClothingItem top : tops) {
            if (top.isDress()) {
                Outfit dressOutfit = new Outfit(top, null);
                if (dressOutfit.containsCategory(Category.TOP)) {
                    allValidOutfits.add(dressOutfit);
                }
                continue;
            }

            for (ClothingItem bottom : bottoms) {
                Outfit candidate = new Outfit(top, bottom);
                if (candidate.containsCategory(Category.TOP)
                        && candidate.containsCategory(Category.BOTTOM)) {
                    allValidOutfits.add(candidate);
                }
            }
        }

        return selectOutfitsForWeatherWarmth(allValidOutfits, weather);
    }
    /**
     * review this part of the code because technically the outfit cannot be outside
     * of the warmth levels
     */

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
            return outfits;
        }

        List<Integer> warmthLevels = weather.getWarmthLevels();

        int minWarmth = warmthLevels.get(0);
        int maxWarmth =  warmthLevels.get(warmthLevels.size() - 1);
        int temp = minWarmth;
        minWarmth = maxWarmth;
        maxWarmth = temp;


        List<Outfit> inRange = new ArrayList<>();
        for (Outfit outfit : outfits) {
            int warmth = outfit.getTotalWarmth();
            if (warmth >= minWarmth && warmth <= maxWarmth) {
                inRange.add(outfit);
            }
        }
        if (!inRange.isEmpty()) {
            return inRange;
        }

        // Check whether all outfits are colder than minWarmth or hotter than maxWarmth
        boolean allTooCold = true;
        boolean allTooHot = true;
        for (Outfit outfit : outfits) {
            int warmth = outfit.getTotalWarmth();
            if (warmth >= minWarmth) {
                allTooCold = false;
            }
            if (warmth <= maxWarmth) {
                allTooHot = false;
            }
        }

        if (allTooCold) {
            return findWarmestOutfits(outfits);
        }
        if (allTooHot) {
            return findCoolestOutfits(outfits);
        }

        return outfits;
    }

    private List<Outfit> findWarmestOutfits(List<Outfit> outfits) {
        int maxTotalWarmth = Integer.MIN_VALUE;
        for (Outfit outfit : outfits) {
            if (outfit.getTotalWarmth() > maxTotalWarmth) {
                maxTotalWarmth = outfit.getTotalWarmth();
            }
        }
        List<Outfit> warmest = new ArrayList<>();
        for (Outfit outfit : outfits) {
            if (outfit.getTotalWarmth() == maxTotalWarmth) {
                warmest.add(outfit);
            }
        }
        return warmest;
    }

    private List<Outfit> findCoolestOutfits(List<Outfit> outfits) {
        int minTotalWarmth = Integer.MAX_VALUE;
        for (Outfit outfit : outfits) {
            if (outfit.getTotalWarmth() < minTotalWarmth) {
                minTotalWarmth = outfit.getTotalWarmth();
            }
        }
        List<Outfit> coolest = new ArrayList<>();
        for (Outfit outfit : outfits) {
            if (outfit.getTotalWarmth() == minTotalWarmth) {
                coolest.add(outfit);
            }
        }
        return coolest;
    }
}