package use_case.algorithm;

import entity.Category;
import entity.ClothingItem;
import entity.Outfit;
import entity.WeatherData;
import entity.user.User;
import entity.user.UserSession;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Interactor implementing the outfit recommendation use case and the
 * {@link OutfitSelectionMethod} pattern.
 */
public class AlgorithmInteractor implements AlgorithmInputBoundary {

  /** Default zip code fallback (Ithaca, NY). */
  private static final String DEFAULT_ZIP_CODE = "14853";

  /** Default country code fallback. */
  private static final String DEFAULT_COUNTRY_CODE = "US";

  /** Minimum items required when a specific style is selected. */
  private static final int MIN_STYLE_ITEMS = 2;

  /** Data access gateway for closet items. */
  private final AlgorithmDataAccessInterface closetDataAccess;

  /** Data access gateway for current weather. */
  private final WeatherDataAccessInterface weatherDataAccess;

  /** Output boundary for presenting results or errors. */
  private final AlgorithmOutputBoundary presenter;

  /** Strategy used in random mode. */
  private final OutfitSelectionMethod randomMethod;

  /** Strategy used in personalized mode. */
  private final OutfitSelectionMethod personalizedMethod;

  /** Active user session for resolving current username. */
  private final UserSession userSession;

  /** Data access gateway for user profiles. */
  private final AlgorithmUserDataAccessInterface userDataAccess;

  /**
   * Constructs an {@code AlgorithmInteractor} with its required dependencies.
   *
   * @param closetAccess       data access gateway for closet items
   * @param weatherAccess      data access gateway for current weather
   * @param outputBoundary     output boundary for presenting results or errors
   * @param randomStrategy     method used in random mode
   * @param personalizedStrategy method used in personalized mode
   * @param session            active user session for resolving current username
   * @param userAccess         data access gateway for user profiles
   */
  public AlgorithmInteractor(
      final AlgorithmDataAccessInterface closetAccess,
      final WeatherDataAccessInterface weatherAccess,
      final AlgorithmOutputBoundary outputBoundary,
      final OutfitSelectionMethod randomStrategy,
      final OutfitSelectionMethod personalizedStrategy,
      final UserSession session,
      final AlgorithmUserDataAccessInterface userAccess) {
    this.closetDataAccess = closetAccess;
    this.weatherDataAccess = weatherAccess;
    this.presenter = outputBoundary;
    this.randomMethod = randomStrategy;
    this.personalizedMethod = personalizedStrategy;
    this.userSession = session;
    this.userDataAccess = userAccess;
  }

  /**
   * Executes the outfit recommendation: fetches weather and closet items,
   * validates style/preference rules, builds candidate outfits, selects one via
   * the chosen strategy, and notifies the presenter.
   *
   * @param inputData the {@link AlgorithmInputData} driving outfit generation
   */
  @Override
  public void execute(final AlgorithmInputData inputData) {
    if (inputData == null) {
      presenter.prepareFailView(
          "Could not read outfit request. Please try again.");
      return;
    }

    final String username = resolveUsername(inputData);
    if (username == null) {
      presenter.prepareFailView(
          "Could not determine active user. Please log in again.");
      return;
    }

    final User user = userDataAccess.getUser(username);
    final String zipCode = firstNonBlank(inputData.getZipCode(),
        user == null ? null : user.getZipCode(), DEFAULT_ZIP_CODE);
    final String countryCode = firstNonBlank(
        inputData.getCountryCode(),
        user == null ? null : user.getCountryCode(),
        DEFAULT_COUNTRY_CODE);

    final WeatherData weather = weatherDataAccess.getWeather(
        zipCode, countryCode);
    if (weather == null) {
      presenter.prepareFailView(
          "Could not retrieve current weather data. Please try again.");
      return;
    }

    final List<ClothingItem> closetItems = closetDataAccess.getAllItems(
        username);
    if (closetItems == null || closetItems.isEmpty()) {
      presenter.prepareFailView(
          "Can't style you: your closet has no items yet.");
      return;
    }

    // If the user doesn't set preferences, random mode gets called
    if (!inputData.isRandomMode() && hasNoPreferences(inputData)) {
      inputData.setRandomMode(true);
    }

    final List<ClothingItem> eligibleItems = filterItemsForRequest(
        closetItems, inputData);
    if (eligibleItems == null) {
      // Style threshold rule (< 2 items in selected style) triggered
      presenter.prepareFailView(
          "Can't style you with the selected style. "
              + "Try another style or add more items.");
      return;
    }

    final List<Outfit> candidates = buildCandidateOutfits(
        eligibleItems, weather, inputData);
    if (candidates.isEmpty()) {
      presenter.prepareFailView(
          "Can't style you for today's weather with these preferences.");
      return;
    }

    final OutfitSelectionMethod method = inputData.isRandomMode()
        ? randomMethod : personalizedMethod;
    final Outfit selected = method.selectOutfit(candidates, inputData);
    if (selected == null) {
      presenter.prepareFailView(
          "Can't style you right now. Please try again.");
      return;
    }

    final List<AlgorithmOutputData.ItemData> unpackedItems = unpackOutfit(
        selected);
    final String message = "Outfit generated for " + weather.getCondition()
        + " (" + weather.getTemperature() + "°C).";
    presenter.prepareSuccessView(
        new AlgorithmOutputData(unpackedItems, message));
  }

  /**
   * Returns the first value that isn't null or blank (the last one is the
   * fallback).
   *
   * @param first    primary candidate string
   * @param second   secondary candidate string
   * @param fallback fallback string when both primary and secondary are blank
   * @return first non-blank string or {@code fallback}
   */
  private static String firstNonBlank(final String first,
                                      final String second,
                                      final String fallback) {
    if (first != null && !first.isBlank()) {
      return first;
    }
    if (second != null && !second.isBlank()) {
      return second;
    }
    return fallback;
  }

  private String resolveUsername(final AlgorithmInputData inputData) {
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

  private List<AlgorithmOutputData.ItemData> unpackOutfit(
      final Outfit outfit) {
    final List<AlgorithmOutputData.ItemData> items = new ArrayList<>();

    for (ClothingItem layer : outfit.getLayers()) {
      items.add(new AlgorithmOutputData.ItemData(
          layer.getId(), layer.getName(), layer.getImagePath()));
    }

    final ClothingItem top = outfit.getTop();
    items.add(new AlgorithmOutputData.ItemData(
        top.getId(), top.getName(), top.getImagePath()));

    final ClothingItem bottom = outfit.getBottom();
    if (bottom != null) {
      items.add(new AlgorithmOutputData.ItemData(
          bottom.getId(), bottom.getName(), bottom.getImagePath()));
    }

    return items;
  }

  /**
   * Checks whether the user left all personalized filters unset or at their
   * default placeholder values so the request can fall back to random mode.
   *
   * @param inputData the {@link AlgorithmInputData} containing style, color,
   *                  and layering choices
   * @return {@code true} if no specific preference was chosen, {@code false}
   *         otherwise
   */
  private boolean hasNoPreferences(final AlgorithmInputData inputData) {
    return isUnspecifiedPreference(inputData.getStyle(), "Any", "Choose!")
        && isUnspecifiedPreference(
        inputData.getTopColor(), "Any", "Choose Top!")
        && isUnspecifiedPreference(
        inputData.getBottomColor(), "Any", "Choose Bottom!")
        && isUnspecifiedLayering(inputData.getLayeringPreference());
  }

  /**
   * Checks whether a preference string is missing, blank, or matches a
   * default/placeholder option (case-insensitively).
   *
   * @param value        the preference value to check
   * @param placeholders default or prompt labels treated as unset
   * @return {@code true} if {@code value} is unset or matches a placeholder,
   *         {@code false} otherwise
   */
  private boolean isUnspecifiedPreference(final String value,
                                          final String... placeholders) {
    if (value == null || value.isBlank()) {
      return true;
    }
    final String trimmed = value.trim();
    for (String placeholder : placeholders) {
      if (placeholder.equalsIgnoreCase(trimmed)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Checks whether the layering preference is unset or set to an
   * automatic/flexible option such as "Either" or "Choose for me".
   *
   * @param layering the layering preference string to evaluate
   * @return {@code true} if layering is unspecified or flexible, {@code false}
   *         if "Yes" or "No" was chosen
   */
  private boolean isUnspecifiedLayering(final String layering) {
    if (layering == null || layering.isBlank()) {
      return true;
    }
    final String trimmed = layering.trim();
    return "Either".equalsIgnoreCase(trimmed)
        || "Choose for me".equalsIgnoreCase(trimmed)
        || "Choose for me ;p".equalsIgnoreCase(trimmed);
  }

  /**
   * Filters closet items according to mode and user answers. Returns
   * {@code null} when a selected style has fewer than two matching items.
   *
   * @param items     all items from the closet
   * @param inputData user input data and mode flag
   * @return filtered list of {@link ClothingItem}s, or {@code null} if style
   *         count rule fails
   */
  private List<ClothingItem> filterItemsForRequest(
      final List<ClothingItem> items,
      final AlgorithmInputData inputData) {
    if (inputData.isRandomMode()) {
      return new ArrayList<>(items);
    }

    final String style = inputData.getStyle();
    if (style != null && !style.isBlank() && !"Any".equalsIgnoreCase(style)) {
      int matchingStyleCount = 0;
      for (ClothingItem item : items) {
        if (style.equalsIgnoreCase(item.getStyle())) {
          matchingStyleCount++;
        }
      }
      if (matchingStyleCount < MIN_STYLE_ITEMS) {
        return null;
      }
    }

    final List<ClothingItem> filtered = new ArrayList<>();
    for (ClothingItem item : items) {
      final boolean matchesStyle = style == null || style.isBlank()
          || "Any".equalsIgnoreCase(style)
          || style.equalsIgnoreCase(item.getStyle());

      final String requestedColor = item.getCategory() == Category.TOP
          ? inputData.getTopColor()
          : inputData.getBottomColor();

      final boolean matchesColor = requestedColor == null
          || requestedColor.isBlank()
          || "Any".equalsIgnoreCase(requestedColor)
          || requestedColor.equalsIgnoreCase(item.getColor());

      if (matchesStyle && matchesColor) {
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
  private List<Outfit> buildCandidateOutfits(
      final List<ClothingItem> eligibleItems,
      final WeatherData weather,
      final AlgorithmInputData inputData) {
    final List<ClothingItem> baseTops = new ArrayList<>();
    final List<ClothingItem> layerItems = new ArrayList<>();
    final List<ClothingItem> bottoms = new ArrayList<>();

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

    // Determining whether the user wants layers for the outfit
    final String pref = inputData.isRandomMode()
        ? "Either" : inputData.getLayeringPreference();
    final boolean requireLayer = "Yes".equalsIgnoreCase(pref);
    final boolean allowNoLayer = !"Yes".equalsIgnoreCase(pref);
    final boolean allowLayers = !"No".equalsIgnoreCase(pref);

    List<Outfit> allValidOutfits = new ArrayList<>();
    for (ClothingItem top : baseTops) {
      if (top.isDress()) {
        if (allowNoLayer) {
          addOutfitIfValid(allValidOutfits, new Outfit(top, null), false);
        }
        if (allowLayers) {
          for (ClothingItem layer : layerItems) {
            addOutfitIfValid(
                allValidOutfits, new Outfit(top, null, List.of(layer)), true);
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
            addOutfitIfValid(
                allValidOutfits,
                new Outfit(top, bottom, List.of(layer)),
                true);
          }
        }
      }
    }

    if (requireLayer) {
      final List<Outfit> layeredOnly = new ArrayList<>();
      for (Outfit outfit : allValidOutfits) {
        if (!outfit.getLayers().isEmpty()) {
          layeredOnly.add(outfit);
        }
      }
      allValidOutfits = layeredOnly;
    }

    return selectOutfitsForWeatherWarmth(allValidOutfits, weather);
  }

  private void addOutfitIfValid(final List<Outfit> target,
                                final Outfit candidate,
                                final boolean hasLayer) {
    if (!hasLayer) {
      if (candidate.getBottom() == null) {
        if (candidate.containsCategory(Category.TOP)) {
          target.add(candidate);
        }
      } else if (candidate.containsCategory(Category.TOP)
          && candidate.containsCategory(Category.BOTTOM)) {
        target.add(candidate);
      }
      return;
    }

    if (candidate.getBottom() == null) {
      if (candidate.containsCategory(Category.TOP)) {
        target.add(candidate);
      }
    } else if (candidate.containsCategory(Category.TOP)
        && candidate.containsCategory(Category.BOTTOM)) {
      target.add(candidate);
    }
  }

  /**
   * Filters outfits to those matching {@code weather.getWarmthLevels()}. If none
   * match, falls back to the warmest outfits when too cold or the coolest
   * outfits when too hot.
   *
   * @param outfits all valid candidate outfits
   * @param weather current {@link WeatherData}
   * @return selected candidate outfits for the method to pick from
   */
  private List<Outfit> selectOutfitsForWeatherWarmth(
      final List<Outfit> outfits,
      final WeatherData weather) {
    if (outfits.isEmpty()) {
      return Collections.emptyList();
    }

    final List<Integer> targetWarmthLevels = weather.getWarmthLevels();
    final List<Outfit> matching = new ArrayList<>();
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

    final int targetMin = Collections.min(targetWarmthLevels);
    final int targetMax = Collections.max(targetWarmthLevels);

    // Cold side fallback: highest warmth support
    if (targetMax <= 0) {
      return findWarmestOutfits(outfits);
    }
    // Warm side fallback: lowest warmth support
    if (targetMin >= 0) {
      return findCoolestOutfits(outfits);
    }

    return outfits;
  }

  private List<Outfit> findWarmestOutfits(final List<Outfit> outfits) {
    int maxWarmth = Integer.MIN_VALUE;
    for (Outfit outfit : outfits) {
      final int max = outfit.getMaxWarmthLevel();
      if (max > maxWarmth) {
        maxWarmth = max;
      }
    }
    if (maxWarmth == Integer.MIN_VALUE) {
      return outfits;
    }
    final List<Outfit> warmest = new ArrayList<>();
    for (Outfit outfit : outfits) {
      if (outfit.getMaxWarmthLevel() == maxWarmth) {
        warmest.add(outfit);
      }
    }
    return warmest;
  }

  private List<Outfit> findCoolestOutfits(final List<Outfit> outfits) {
    int minWarmth = Integer.MAX_VALUE;
    for (Outfit outfit : outfits) {
      final int min = outfit.getMinWarmthLevel();
      if (min < minWarmth) {
        minWarmth = min;
      }
    }
    if (minWarmth == Integer.MAX_VALUE) {
      return outfits;
    }
    final List<Outfit> coolest = new ArrayList<>();
    for (Outfit outfit : outfits) {
      if (outfit.getMinWarmthLevel() == minWarmth) {
        coolest.add(outfit);
      }
    }
    return coolest;
  }
}
