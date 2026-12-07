package data.product;

import com.azure.cosmos.models.SqlParameter;
import com.azure.cosmos.models.SqlQuerySpec;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Builds parameterized Cosmos DB (NoSQL) queries for products. Values are never inlined into
 * the query text; they are passed separately as named {@link SqlParameter}s.
 *
 * <p>A query runs in exactly one of two modes:
 * <ul>
 *   <li>{@link #first()}: products the database returns, in no
 *       particular order.</li>
 *   <li>{@link #nearest(int, float[])} or {@link #nearest(int, double[])}: the closest
 *       {@code count} products, ordered by
 *       embedding similarity using {@code VectorDistance}.</li>
 * </ul>
 * Any number of hard filters can be added; they are combined with AND and applied in both modes.
 *
 * <p>Example:
 * <pre>{@code
 * SqlQuerySpec query = new ProductQueryBuilder()
 *         .nearest(20, embedding)
 *         .whereEquals("category", "accessories")
 *         .whereArrayElementRange("offers", "price.price", 0, 50)
 *         .build();
 * }</pre>
 */
public class ProductQueryBuilder {
    private static final Pattern FIELD_PATH =
            Pattern.compile("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*");
    private static final String ALIAS = "c";

    private enum Mode { FIRST, NEAREST }
    private Mode mode;
    private int nearestCount;
    // A float[] (text embeddings) or double[] (Oklab histograms); always a private copy.
    private Object embedding;
    private String embeddingField = "embedding";
    // Empty means every field (SELECT *).
    private List<String> selectedFields = new ArrayList<>();

    private final List<String> conditions = new ArrayList<>();
    private final List<SqlParameter> parameters = new ArrayList<>();

    /**
     * Queries products in no particular order. Use database continuation paging to retrieve
     * the complete result set.
     * @return this builder
     */
    public ProductQueryBuilder first() {
        this.mode = Mode.FIRST;
        this.embedding = null;
        return this;
    }

    /**
     * Queries the closest {@code count} products to the given embedding. Cosmos vector searches
     * require a result limit; continuation paging retrieves up to this limit.
     * @param count the maximum number of products to return; must be positive
     * @param embedding the query embedding; must be non-empty
     * @return this builder
     */
    public ProductQueryBuilder nearest(int count, float[] embedding) {
        if (embedding == null || embedding.length == 0) {
            throw new IllegalArgumentException("Embedding must be non-empty");
        }
        return nearestTo(count, embedding.clone());
    }

    /**
     * Queries the closest {@code count} products to the given histogram, such as an Oklab
     * color histogram. Combine with {@link #embeddingField(String)} to choose the field.
     * @param count the maximum number of products to return; must be positive
     * @param embedding the query vector; must be non-empty
     * @return this builder
     */
    public ProductQueryBuilder nearest(int count, double[] embedding) {
        if (embedding == null || embedding.length == 0) {
            throw new IllegalArgumentException("Embedding must be non-empty");
        }
        return nearestTo(count, embedding.clone());
    }

    private ProductQueryBuilder nearestTo(int count, Object embeddingCopy) {
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive");
        }
        this.mode = Mode.NEAREST;
        this.nearestCount = count;
        this.embedding = embeddingCopy;
        return this;
    }

    /**
     * Returns only these top-level fields instead of whole documents. Leaving out large
     * fields such as vectors keeps responses small: a {@code SELECT TOP 200 *} vector search
     * returns every document's embedding and can be too large to arrive before the request
     * times out.
     * @param fields the field paths to return; must be non-empty
     * @return this builder
     */
    public ProductQueryBuilder select(List<String> fields) {
        if (fields == null || fields.isEmpty()) {
            throw new IllegalArgumentException("Fields must be non-empty");
        }
        List<String> validated = new ArrayList<>();
        for (String field : fields) {
            validated.add(validateField(field));
        }
        this.selectedFields = validated;
        return this;
    }

    /**
     * Sets the document field holding the vector embedding (default {@code "embedding"}).
     * @param field the field path, e.g. {@code "embedding"} or {@code "vectors.image"}
     * @return this builder
     */
    public ProductQueryBuilder embeddingField(String field) {
        this.embeddingField = validateField(field);
        return this;
    }

    /**
     * Keeps only products whose field equals the value.
     * @param field the field path
     * @param value the required value
     * @return this builder
     */
    public ProductQueryBuilder whereEquals(String field, Object value) {
        return addComparison(field, "=", value);
    }

    /**
     * Keeps only products whose field does not equal the value.
     * @param field the field path
     * @param value the excluded value
     * @return this builder
     */
    public ProductQueryBuilder whereNotEquals(String field, Object value) {
        return addComparison(field, "!=", value);
    }

    /**
     * Keeps only products whose field equals one of the values.
     * @param field the field path
     * @param values the allowed values; must be non-empty
     * @return this builder
     */
    public ProductQueryBuilder whereIn(String field, Collection<?> values) {
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Values must be non-empty");
        }
        String path = path(field);
        List<String> names = new ArrayList<>();
        for (Object value : values) {
            names.add(addParameter(value));
        }
        conditions.add(path + " IN (" + String.join(", ", names) + ")");
        return this;
    }

    /**
     * Keeps only products whose numeric field is within [min, max]. Either bound may be null
     * to leave that side open.
     * @param field the field path
     * @param min the inclusive lower bound, or null
     * @param max the inclusive upper bound, or null
     * @return this builder
     */
    public ProductQueryBuilder whereRange(String field, Number min, Number max) {
        if (min == null && max == null) {
            throw new IllegalArgumentException("At least one bound must be given");
        }
        if (min != null && max != null && min.doubleValue() > max.doubleValue()) {
            throw new IllegalArgumentException("min must not be greater than max");
        }
        if (min != null) {
            addComparison(field, ">=", min);
        }
        if (max != null) {
            addComparison(field, "<=", max);
        }
        return this;
    }

    /**
     * Keeps products with at least one array element whose numeric field is within
     * [min, max]. Either bound may be null to leave that side open. For example,
     * {@code whereArrayElementRange("offers", "price.price", 20, 50)} matches
     * products having any offer priced between 20 and 50, inclusive.
     *
     * @param arrayField the product field containing an array, e.g. {@code "offers"}
     * @param elementField the numeric field path within each element, e.g. {@code "price.price"}
     * @param min the inclusive lower bound, or null
     * @param max the inclusive upper bound, or null
     * @return this builder
     * @throws IllegalArgumentException if both bounds are null or min is greater than max
     */
    public ProductQueryBuilder whereArrayElementRange(
            String arrayField, String elementField, Number min, Number max) {
        if (min == null && max == null) {
            throw new IllegalArgumentException("At least one bound must be given");
        }
        if (min != null && max != null && min.doubleValue() > max.doubleValue()) {
            throw new IllegalArgumentException("min must not be greater than max");
        }

        String arrayPath = path(arrayField);
        String elementPath = "o." + validateField(elementField);
        List<String> elementConditions = new ArrayList<>();
        if (min != null) {
            elementConditions.add(elementPath + " >= " + addParameter(min));
        }
        if (max != null) {
            elementConditions.add(elementPath + " <= " + addParameter(max));
        }
        conditions.add("EXISTS (SELECT VALUE o FROM o IN " + arrayPath
                + " WHERE " + String.join(" AND ", elementConditions) + ")");
        return this;
    }

    /**
     * Keeps only products whose array field contains the value (e.g. a tag or size).
     * @param field the field path of an array
     * @param value the value the array must contain
     * @return this builder
     */
    public ProductQueryBuilder whereArrayContains(String field, Object value) {
        conditions.add("ARRAY_CONTAINS(" + path(field) + ", " + addParameter(value) + ")");
        return this;
    }

    /**
     * Keeps only products whose string field contains the text, ignoring case.
     * @param field the field path of a string
     * @param text the text to look for
     * @return this builder
     */
    public ProductQueryBuilder whereContainsText(String field, String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text must not be null");
        }
        conditions.add("CONTAINS(" + path(field) + ", " + addParameter(text) + ", true)");
        return this;
    }

    /**
     * Keeps only products whose embedding is strictly between two vector-distance bounds
     * from the supplied embedding.
     * @param field the document field holding the product embedding
     * @param embedding the reference embedding; must be non-empty
     * @param minDistance the exclusive lower distance bound; must be non-negative
     * @param maxDistance the exclusive upper distance bound; must be greater than minDistance
     * @return this builder
     */
    public ProductQueryBuilder whereEmbeddingDistanceRange(
            String field, float[] embedding, double minDistance, double maxDistance) {
        if (embedding == null || embedding.length == 0) {
            throw new IllegalArgumentException("Embedding must be non-empty");
        }
        if (!Double.isFinite(minDistance) || minDistance < 0) {
            throw new IllegalArgumentException("minDistance must be finite and non-negative");
        }
        if (!Double.isFinite(maxDistance) || maxDistance <= minDistance) {
            throw new IllegalArgumentException("maxDistance must be finite and greater than minDistance");
        }

        String distance = "VectorDistance(" + path(field) + ", " + addParameter(embedding.clone()) + ")";
        conditions.add(distance + " > " + addParameter(minDistance));
        conditions.add(distance + " < " + addParameter(maxDistance));
        return this;
    }

    /**
     * Keeps only products whose vector field has at least the given similarity to the
     * reference vector. This assumes the field's vector policy uses cosine or dot-product
     * similarity, where a larger {@code VectorDistance} means more similar.
     * @param field the document field holding the product vector, e.g. {@code "oklab"}
     * @param vector the reference vector; must be non-empty
     * @param minSimilarity the inclusive minimum similarity; must be finite
     * @return this builder
     */
    public ProductQueryBuilder whereVectorSimilarityAtLeast(
            String field, double[] vector, double minSimilarity) {
        if (vector == null || vector.length == 0) {
            throw new IllegalArgumentException("Vector must be non-empty");
        }
        if (!Double.isFinite(minSimilarity)) {
            throw new IllegalArgumentException("minSimilarity must be finite");
        }
        conditions.add("VectorDistance(" + path(field) + ", " + addParameter(vector.clone())
                + ") >= " + addParameter(minSimilarity));
        return this;
    }

    /**
     * Builds the query.
     * @return the parameterized query spec
     * @throws IllegalStateException if neither first nor nearest was chosen
     */
    public SqlQuerySpec build() {
        if (mode == null) {
            throw new IllegalStateException("Call first(...) or nearest(...) before build()");
        }
        List<SqlParameter> allParameters = new ArrayList<>(parameters);
        StringBuilder query = new StringBuilder("SELECT ");
        if (mode == Mode.NEAREST) {
            query.append("TOP ").append(nearestCount).append(' ');
        }
        if (selectedFields.isEmpty()) {
            query.append('*');
        } else {
            List<String> paths = new ArrayList<>();
            for (String field : selectedFields) {
                paths.add(path(field));
            }
            query.append(String.join(", ", paths));
        }
        query.append(" FROM ").append(ALIAS);
        if (!conditions.isEmpty()) {
            query.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        if (mode == Mode.NEAREST) {
            allParameters.add(new SqlParameter("@embedding", copyOf(embedding)));
            query.append(" ORDER BY VectorDistance(").append(path(embeddingField)).append(", @embedding)");
        }

        return new SqlQuerySpec(query.toString(), allParameters);
    }

    private static Object copyOf(Object vector) {
        return vector instanceof float[] ? ((float[]) vector).clone() : ((double[]) vector).clone();
    }

    private ProductQueryBuilder addComparison(String field, String operator, Object value) {
        conditions.add(path(field) + " " + operator + " " + addParameter(value));
        return this;
    }

    private String addParameter(Object value) {
        String name = "@p" + parameters.size();
        parameters.add(new SqlParameter(name, value));
        return name;
    }

    // Field names are inlined into the query text, so only plain identifiers are accepted.
    private static String validateField(String field) {
        if (field == null || !FIELD_PATH.matcher(field).matches()) {
            throw new IllegalArgumentException("Invalid field path: " + field);
        }
        return field;
    }

    private static String path(String field) {
        return ALIAS + "." + validateField(field);
    }
}
