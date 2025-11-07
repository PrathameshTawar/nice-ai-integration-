package com.nice.avishkar;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

public class TestMain {
    public static void main(String[] args) throws IOException {
        System.out.println("Starting TestMain...");
        try {
            // Test with TestCase-1
            System.out.println("Creating ResourceInfo...");
            ResourceInfo resourceInfo = new ResourceInfo(
                Paths.get("src/main/resources/TestCase-1/Schedules.csv"),
                Paths.get("src/main/resources/TestCase-1/CustomerRequests.csv")
            );

            System.out.println("Checking if files exist...");
            if (!Files.exists(resourceInfo.getTransportSchedulePath())) {
                System.out.println("Schedules file does not exist: " + resourceInfo.getTransportSchedulePath());
                return;
            }
            if (!Files.exists(resourceInfo.getCustomerRequestPath())) {
                System.out.println("Requests file does not exist: " + resourceInfo.getCustomerRequestPath());
                return;
            }

            System.out.println("Creating TravelOptimizerImpl...");
            TravelOptimizerImpl optimizer = new TravelOptimizerImpl(false);

            System.out.println("Calling getOptimalTravelOptions...");
            Map<String, OptimalTravelSchedule> results = optimizer.getOptimalTravelOptions(resourceInfo);

            System.out.println("Results map: " + results);
            if (results == null) {
                System.out.println("Results is null");
                return;
            }
            System.out.println("Results size: " + results.size());
            for (Map.Entry<String, OptimalTravelSchedule> entry : results.entrySet()) {
                System.out.println("Request " + entry.getKey() + ": " +
                    entry.getValue().getCriteria() + " = " + entry.getValue().getValue() +
                    ", Routes: " + entry.getValue().getRoutes().size() +
                    ", Summary: " + entry.getValue().getSummary());
            }
            System.out.println("TestMain finished successfully.");
        } catch (Exception e) {
            System.out.println("Exception occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
