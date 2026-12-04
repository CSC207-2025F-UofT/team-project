package use_case.food_bank.import_food;

import java.io.IOException;
import java.util.List;

/**
 * Data access boundary for searching foods from an external
 * nutritional database.
 *
 * <p>Defines the operations required by the Import Food
 * use case to retrieve food information without depending
 * on a specific external API or HTTP implementation.</p>
 *
 * <p>Implementations are responsible for communicating with
 * the external provider and converting its responses into
 * application-defined {@link ExternalFoodSearchResult}
 * objects.</p>
 *
 * <p>All nutritional values returned by implementations
 * must be normalized to amounts per 100 grams so that
 * external foods are compatible with the existing
 * NutriTrack Food Bank.</p>
 *
 * <p>This interface does not provide operations for saving
 * or modifying local foods. Importing a selected food into
 * the local repository is handled by the existing Add Food
 * use case.</p>
 */
public interface ExternalFoodDataAccessInterface {

    /**
     * Searches the external nutritional database for foods
     * whose names match the supplied query.
     *
     * <p>The returned results contain the information
     * required to display matching foods and preview
     * their nutritional values.</p>
     *
     * <p>Implementations should return an empty list when
     * no matching foods are found. Connection errors and
     * invalid API responses should be reported using
     * {@link IOException}, rather than being represented
     * as empty search results.</p>
     *
     * @param query food name or search keywords
     * @return matching foods with normalized nutritional data,
     *         or an empty list if no matches are found
     * @throws IOException if the external service is unavailable,
     *                     returns invalid data, or the request fails
     * @throws InterruptedException if the request is interrupted
     */
    List<ExternalFoodSearchResult> searchFoods(String query)
            throws IOException, InterruptedException;
}
