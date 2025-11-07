package com.nice.pathways;

import okhttp3.*;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Handles API calls to Hugging Face for generating summaries
 */
public class SummaryGenerator {
    private static final String API_URL = "https://api-inference.huggingface.co/models/facebook/bart-large-cnn";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client;
    private final String apiToken;

    public SummaryGenerator(String apiToken) {
        this.apiToken = apiToken;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Generates a summary for the given route data
     * @param routeData The route data to summarize
     * @return A summary string
     */
    public String generateSummary(RouteData routeData) {
        if (routeData == null || routeData.getRoute() == null || routeData.getRoute().isEmpty()) {
            return "No routes available.";
        }

        String inputText = formatInputText(routeData);
        try {
            System.out.println("Attempting to call Hugging Face API...");
            return callHuggingFaceAPI(inputText);
        } catch (IOException e) {
            System.err.println("Error calling Hugging Face API: " + e.getMessage());
            // Fallback to a simple summary if API call fails
            System.out.println("Using fallback summary generation instead.");
            return generateFallbackSummary(routeData);
        }
    }

    /**
     * Formats the input text for the summarization model
     * @param routeData The route data
     * @return Formatted input text
     */
    private String formatInputText(RouteData routeData) {
        List<String> route = routeData.getRoute();
        String routeString;
        
        if (route.size() > 2) {
            // For routes with intermediate stops, show the path
            routeString = String.join(" → ", route);
        } else {
            // For direct routes
            routeString = String.join(" to ", route);
        }
        
        // Format: "Customer <name> travels from <source> to <destination> via <route>. 
        // Total time <minutes> minutes, cost ₹<cost>. Best route based on <criteria>."
        return String.format("Customer %s travels from %s to %s via route %s. Total time %d minutes, total cost ₹%d. Best route based on %s criteria.",
                routeData.getCustomerName(),
                routeData.getSource(),
                routeData.getDestination(),
                routeString,
                routeData.getTotalTime(),
                routeData.getTotalCost(),
                routeData.getCriteria());
    }

    /**
     * Calls the Hugging Face API for summarization
     * @param inputText The text to summarize
     * @return The generated summary
     * @throws IOException If the API call fails
     */
    private String callHuggingFaceAPI(String inputText) throws IOException {
        JSONObject requestBody = new JSONObject();
        requestBody.put("inputs", inputText);
        JSONObject parameters = new JSONObject();
        parameters.put("max_length", 60);
        parameters.put("min_length", 10);
        requestBody.put("parameters", parameters);

        RequestBody body = RequestBody.create(requestBody.toString(), JSON);
        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .addHeader("Authorization", "Bearer " + apiToken)
                .addHeader("Content-Type", "application/json")
                .build();

        System.out.println("Calling Hugging Face API with token: " + apiToken.substring(0, 5) + "...");
        
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            System.out.println("API Response Code: " + response.code());
            System.out.println("API Response: " + responseBody.substring(0, Math.min(responseBody.length(), 100)) + "...");
            
            if (!response.isSuccessful()) {
                // Check if it's an error response
                if (responseBody.contains("error")) {
                    JSONObject errorJson = new JSONObject(responseBody);
                    String errorMsg = errorJson.optString("error", "Unknown API error");
                    System.err.println("API Error: " + errorMsg);
                    throw new IOException("API Error: " + errorMsg);
                }
                throw new IOException("Unexpected response code: " + response.code() + " - " + responseBody);
            }

            // Parse response - Hugging Face API can return either array or object
            try {
                // Try as JSON array first
                if (responseBody.trim().startsWith("[")) {
                    JSONArray jsonArray = new JSONArray(responseBody);
                    if (jsonArray.length() > 0) {
                        JSONObject firstItem = jsonArray.getJSONObject(0);
                        if (firstItem.has("summary_text")) {
                            return firstItem.getString("summary_text").trim();
                        }
                        // Sometimes it returns the summary directly as a string
                        if (jsonArray.get(0) instanceof String) {
                            return jsonArray.getString(0).trim();
                        }
                    }
                } else {
                    // Try as JSON object
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    if (jsonResponse.has("summary_text")) {
                        return jsonResponse.getString("summary_text").trim();
                    }
                    // Sometimes the summary is in the first element
                    if (jsonResponse.has("0")) {
                        Object obj = jsonResponse.get("0");
                        if (obj instanceof JSONObject) {
                            return ((JSONObject) obj).getString("summary_text").trim();
                        }
                    }
                }
                
                // If we get here, the response format is unexpected
                // Try to extract any text that might be a summary
                return responseBody.trim();
                
            } catch (JSONException e) {
                // If JSON parsing fails, return the raw response
                throw new IOException("Failed to parse API response: " + e.getMessage() + " Response: " + responseBody);
            }
        }
    }

    /**
     * Generates a fallback summary if the API call fails
     * @param routeData The route data
     * @return A simple summary
     */
    private String generateFallbackSummary(RouteData routeData) {
        String criteria = routeData.getCriteria();
        String criteriaDescription;
        
        switch (criteria.toLowerCase()) {
            case "time":
                criteriaDescription = "fastest";
                break;
            case "cost":
                criteriaDescription = "most cost-effective";
                break;
            case "hops":
                criteriaDescription = "most direct";
                break;
            default:
                criteriaDescription = "optimal";
        }
        
        List<String> route = routeData.getRoute();
        String routeDescription;
        if (route.size() > 2) {
            // Show intermediate stops
            String intermediate = String.join(", ", route.subList(1, route.size() - 1));
            routeDescription = String.format("passes through %s", intermediate);
        } else {
            routeDescription = "is direct";
        }
        
        // Convert minutes to hours and minutes
        int totalMinutes = routeData.getTotalTime();
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        
        String timeDescription;
        if (hours > 0 && minutes > 0) {
            // Convert to decimal hours (e.g., 2 hours 30 minutes = 2.5 hours)
            double decimalHours = hours + (minutes / 60.0);
            // Round to 1 decimal place
            decimalHours = Math.round(decimalHours * 10.0) / 10.0;
            // Check if it's a whole number
            if (decimalHours == (int)decimalHours) {
                timeDescription = String.format("about %d hour%s", (int)decimalHours, (int)decimalHours > 1 ? "s" : "");
            } else {
                timeDescription = String.format("about %.1f hours", decimalHours);
            }
        } else if (hours > 0) {
            timeDescription = String.format("about %d hour%s", hours, hours > 1 ? "s" : "");
        } else {
            timeDescription = String.format("around %d minute%s", minutes, minutes != 1 ? "s" : "");
        }
        
        return String.format("The %s route from %s to %s %s, taking %s with a total cost of ₹%d.",
                criteriaDescription,
                routeData.getSource(),
                routeData.getDestination(),
                routeDescription,
                timeDescription,
                routeData.getTotalCost());
    }
}