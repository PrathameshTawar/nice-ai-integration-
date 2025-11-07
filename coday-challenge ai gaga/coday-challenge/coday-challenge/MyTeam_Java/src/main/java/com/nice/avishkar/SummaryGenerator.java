package com.nice.avishkar;

import okhttp3.*;
import org.json.JSONObject;
import org.json.JSONException;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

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

    public String generateSummary(OptimalTravelSchedule schedule) {
        if (schedule == null || schedule.getRoutes() == null || schedule.getRoutes().isEmpty()) {
            return "No routes available";
        }

        String inputText = formatInputText(schedule);
        try {
            return callHuggingFaceAPI(inputText);
        } catch (IOException e) {
            return generateFallbackSummary(schedule);
        }
    }

    private String formatInputText(OptimalTravelSchedule schedule) {
        List<Route> routes = schedule.getRoutes();
        StringBuilder sb = new StringBuilder();

        sb.append("Travel itinerary from ").append(routes.get(0).getSource())
          .append(" to ").append(routes.get(routes.size()-1).getDestination())
          .append(". ");

        for (int i = 0; i < routes.size(); i++) {
            Route route = routes.get(i);
            sb.append("Segment ").append(i+1).append(": ")
              .append(route.getSource()).append(" to ").append(route.getDestination())
              .append(" by ").append(route.getMode())
              .append(" departing at ").append(route.getDepartureTime())
              .append(" arriving at ").append(route.getArrivalTime()).append(". ");
        }

        sb.append("Total ").append(schedule.getCriteria().toLowerCase())
          .append(" is ").append(schedule.getValue()).append(".");

        return sb.toString();
    }

    private String callHuggingFaceAPI(String inputText) throws IOException {
        JSONObject jsonInput = new JSONObject();
        jsonInput.put("inputs", inputText);
        jsonInput.put("parameters", new JSONObject().put("max_length", 60).put("min_length", 30));

        RequestBody body = RequestBody.create(jsonInput.toString(), JSON);
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + apiToken)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API call failed: " + response.code());
            }

            String responseBody = response.body().string();
            // Parse the response - Hugging Face returns an array of objects
            org.json.JSONArray jsonArray = new org.json.JSONArray(responseBody);
            if (jsonArray.length() > 0) {
                JSONObject result = jsonArray.getJSONObject(0);
                return result.getString("summary_text");
            }
            throw new IOException("Invalid API response format");
        } catch (JSONException e) {
            throw new IOException("Failed to parse API response", e);
        }
    }

    private String generateFallbackSummary(OptimalTravelSchedule schedule) {
        List<Route> routes = schedule.getRoutes();
        if (routes.isEmpty()) return "No routes available";

        String criteria = schedule.getCriteria();
        String criteriaDesc = criteria.equalsIgnoreCase("time") ? "fastest" :
                             criteria.equalsIgnoreCase("cost") ? "most cost-effective" : "most direct";

        StringBuilder sb = new StringBuilder();
        sb.append("The ").append(criteriaDesc).append(" route from ")
          .append(routes.get(0).getSource()).append(" to ")
          .append(routes.get(routes.size()-1).getDestination());

        if (routes.size() > 1) {
            sb.append(" involves ").append(routes.size()).append(" segments");
        } else {
            sb.append(" is direct");
        }

        sb.append(" with a total ").append(criteria.toLowerCase())
          .append(" of ").append(schedule.getValue()).append(".");

        return sb.toString();
    }
}
