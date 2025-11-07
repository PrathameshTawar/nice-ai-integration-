package com.nice.pathways;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application class for the AI Summary Generator
 */
public class MainApp {
    private static final String INPUT_FILE = "route_output.json";
    private static final String OUTPUT_FILE = "summary_output.json";
    
    // Get API token from environment variable or use a real token
    // Set HUGGING_FACE_API_TOKEN environment variable with your token
    private static final String HF_API_TOKEN = System.getenv("HUGGING_FACE_API_TOKEN") != null 
            ? System.getenv("HUGGING_FACE_API_TOKEN") 
            : "hf_VkFJTnVvRndvclRXa2JLZ3ZtcnVHRGpTZ2JqTXNHbHVwdw==";

    public static void main(String[] args) {
        try {
            System.out.println("🚀 Starting AI Summary Generator for Nice Pathways...");
            
            // Force use AI model
            boolean useAI = true;
            
            // Check API token
            if (HF_API_TOKEN.equals("hf_VkFJTnVvRndvclRXa2JLZ3ZtcnVHRGpTZ2JqTXNHbHVwdw==")) {
                System.out.println("✅ Using Hugging Face API token for AI summaries.\n");
            } else {
                System.out.println("⚠️  Warning: API token not found. For actual API calls, set HUGGING_FACE_API_TOKEN environment variable.");
                System.out.println("   The application will use fallback summaries if API calls fail.\n");
            }
            
            // Read input data
            List<RouteData> routeDataList = readInputFile();
            System.out.println("📖 Read " + routeDataList.size() + " route entries from " + INPUT_FILE);
            
            // Generate summaries
            System.out.println("\n🤖 Generating summaries...");
            List<SummaryOutput> summaries = generateSummaries(routeDataList);
            System.out.println("✅ Generated " + summaries.size() + " summaries");
            
            // Write output data
            writeOutputFile(summaries);
            System.out.println("💾 Summaries written to " + OUTPUT_FILE);
            
            // Print output summary
            System.out.println("\n📋 Summary Output:");
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            System.out.println(gson.toJson(summaries));
            
            System.out.println("\n✨ Summaries generated successfully!");
            
        } catch (IOException e) {
            System.err.println("❌ Error processing files: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Reads route data from the input JSON file
     * @return List of RouteData objects
     * @throws IOException If file reading fails
     */
    private static List<RouteData> readInputFile() throws IOException {
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(INPUT_FILE)) {
            Type routeListType = new TypeToken<ArrayList<RouteData>>(){}.getType();
            return gson.fromJson(reader, routeListType);
        }
    }

    /**
     * Generates summaries for each route data entry
     * @param routeDataList List of route data
     * @return List of summary outputs
     */
    private static List<SummaryOutput> generateSummaries(List<RouteData> routeDataList) {
        SummaryGenerator generator = new SummaryGenerator(HF_API_TOKEN);
        List<SummaryOutput> summaries = new ArrayList<>();
        
        for (RouteData routeData : routeDataList) {
            String summary = generator.generateSummary(routeData);
            summaries.add(new SummaryOutput(routeData.getRequestId(), summary));
            System.out.println("  ✓ Generated summary for request ID: " + routeData.getRequestId());
        }
        
        return summaries;
    }

    /**
     * Writes summary outputs to the output JSON file
     * @param summaries List of summary outputs
     * @throws IOException If file writing fails
     */
    private static void writeOutputFile(List<SummaryOutput> summaries) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(OUTPUT_FILE)) {
            gson.toJson(summaries, writer);
        }
    }

    /**
     * Static method for integration with other modules
     * @param inputText The text to summarize
     * @return The generated summary
     */
    public static String generateSummary(String inputText) {
        SummaryGenerator generator = new SummaryGenerator(HF_API_TOKEN);
        // Parse the input text to create a RouteData object
        // This is a simplified implementation
        RouteData dummyData = new RouteData();
        return generator.generateSummary(dummyData);
    }

    /**
     * Inner class for summary output
     */
    static class SummaryOutput {
        private final int requestId;
        private final String summary;

        public SummaryOutput(int requestId, String summary) {
            this.requestId = requestId;
            this.summary = summary;
        }

        public int getRequestId() {
            return requestId;
        }

        public String getSummary() {
            return summary;
        }
    }
}