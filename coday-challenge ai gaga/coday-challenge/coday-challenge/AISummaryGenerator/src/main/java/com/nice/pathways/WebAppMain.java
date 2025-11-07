package com.nice.pathways;

import java.io.IOException;

/**
 * Main entry point that starts both the web server and can optionally run summary generation
 */
public class WebAppMain {
    public static void main(String[] args) {
        // Start the web server in a separate thread
        Thread serverThread = new Thread(() -> {
            WebServer server = new WebServer();
            try {
                server.start();
            } catch (IOException e) {
                System.err.println("Failed to start web server: " + e.getMessage());
            } finally {
                server.stop();
            }
        });
        
        serverThread.setDaemon(false);
        serverThread.start();

        // Generate initial summaries if they don't exist
        try {
            java.io.File outputFile = new java.io.File("summary_output.json");
            if (!outputFile.exists() || outputFile.length() == 0) {
                System.out.println("\n📝 Generating initial summaries...");
                String[] mainArgs = {"web"};
                MainApp.main(mainArgs);
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not generate initial summaries: " + e.getMessage());
        }
    }
}

