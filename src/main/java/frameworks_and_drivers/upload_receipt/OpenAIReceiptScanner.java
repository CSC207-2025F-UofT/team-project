
package frameworks_and_drivers.upload_receipt;

import org.json.JSONObject;

import use_case.upload_receipt.ReceiptScanOutputData;
import use_case.upload_receipt.ReceiptScannerDataAccessInterface;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Base64;

/**
 * Uses OpenAI's vision API to extract information from receipt images.
 */
public class OpenAIReceiptScanner implements ReceiptScannerDataAccessInterface {

    private static final String API_URL =
            "https://api.openai.com/v1/chat/completions";

    private static final String MODEL = "gpt-4o-mini";

    private final HttpClient httpClient;

    public OpenAIReceiptScanner() {
        this.httpClient = HttpClient.newHttpClient();
    }

    @Override
    public ReceiptScanOutputData scanReceipt(
            byte[] imageBytes, String mimeType) throws IOException {

        String apiKey = System.getenv("OPENAI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IOException("OpenAI API key is not configured.");
        }

        String base64Image =
                Base64.getEncoder().encodeToString(imageBytes);

        String imageData = "data:" + mimeType + ";base64," + base64Image;

        JSONObject requestBody = new JSONObject();

        requestBody.put("model", MODEL);

        requestBody.put("response_format",
                new JSONObject().put("type", "json_object"));

        requestBody.put("messages", new org.json.JSONArray()
                .put(new JSONObject()
                        .put("role", "system")
                        .put("content",


                                "You extract financial information from receipt images and pay stubs. " +
                                        "Identify the merchant or employer, the relevant monetary amount, date, and currency. " +

                                        "For purchase receipts, extract the final total paid after taxes and discounts, not the subtotal. " +

                                        "For pay stubs, extract the employee's actual take-home pay after deductions. " +
                                        "IMPORTANT: Never use GROSS PAY, GROSS WAGES, CURRENT TOTAL, or TOTAL EARNINGS as the final amount. " +
                                        "Find the amount explicitly labelled NET PAY for the current pay period. " +
                                        "On earnings statements with a bottom summary row, the correct amount is the value under the far-right NET PAY column. " +
                                        "Ignore YTD NET PAY because it represents accumulated earnings, not the current pay period. " +
                                        "Ignore CURRENT TOTAL because it represents gross earnings before deductions. " +
                                        "Ignore CURRENT DEDUCTIONS because this is the amount subtracted from gross earnings. " +
                                        "If the NET PAY amount is difficult to read, calculate it by subtracting CURRENT DEDUCTIONS from CURRENT TOTAL, but only when both values are clearly identified. " +
                                        "Verify that the extracted NET PAY approximately equals CURRENT TOTAL minus CURRENT DEDUCTIONS. " +
                                        "If the values cannot be identified confidently, return null instead of guessing. " +

                                        "Return only JSON with these fields: merchant, total, date, currency. " +
                                        "The total must be a number. " +
                                        "The date must use YYYY-MM-DD format. " +
                                        "Currency must use a three-letter ISO currency code when identifiable. " +
                                        "Use null if a field cannot be identified confidently. " +
                                        "Do not guess missing information."

                        ))
                .put(new JSONObject()
                        .put("role", "user")
                        .put("content", new org.json.JSONArray()
                                .put(new JSONObject()
                                        .put("type", "text")
                                        .put("text",
                                                "Extract the merchant, final total paid, " +
                                                        "receipt date, and currency from this receipt."))
                                .put(new JSONObject()
                                        .put("type", "image_url")
                                        .put("image_url",
                                                new JSONObject()
                                                        .put("url", imageData))))));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response;

        try {
            response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Receipt scanning was interrupted.", exception);
        }

        if (response.statusCode() != 200) {
            throw new IOException("OpenAI API error (" +
                    response.statusCode() + "): " + response.body());
        }

        JSONObject apiResponse = new JSONObject(response.body());

        String extractedContent = apiResponse
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");

        JSONObject receiptData = new JSONObject(extractedContent);

        String merchant = receiptData.isNull("merchant")
                ? null : receiptData.getString("merchant");

        BigDecimal total = receiptData.isNull("total")
                ? null : new BigDecimal(receiptData.get("total").toString());

        LocalDate date = receiptData.isNull("date")
                ? null : LocalDate.parse(receiptData.getString("date"));

        String currency = receiptData.isNull("currency")
                ? null : receiptData.getString("currency");

        return new ReceiptScanOutputData(
                merchant,
                total,
                date,
                currency
        );
    }
}
