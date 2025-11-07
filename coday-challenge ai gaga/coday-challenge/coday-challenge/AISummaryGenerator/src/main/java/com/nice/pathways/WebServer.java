package com.nice.pathways;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Simple HTTP server for serving the web frontend and API endpoints
 */
public class WebServer {
    private static final int PORT = 8081;
    private static final String INPUT_FILE = "route_output.json";
    private static final String OUTPUT_FILE = "summary_output.json";
    private final ExecutorService executor;
    private ServerSocket serverSocket;
    private volatile boolean running = false;

    public WebServer() {
        this.executor = Executors.newFixedThreadPool(10);
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(PORT);
        running = true;
        System.out.println("🌐 Web server started at http://localhost:" + PORT);
        System.out.println("📱 Open your browser and navigate to: http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop the server\n");

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                executor.submit(() -> handleRequest(clientSocket));
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error accepting connection: " + e.getMessage());
                }
            }
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing server: " + e.getMessage());
        }
        executor.shutdown();
    }

    private void handleRequest(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            String requestLine = in.readLine();
            if (requestLine == null) return;

            String[] parts = requestLine.split(" ");
            if (parts.length < 2) return;

            String method = parts[0];
            String path = parts[1];

            // Parse headers
            Map<String, String> headers = new HashMap<>();
            String line;
            while ((line = in.readLine()) != null && !line.isEmpty()) {
                int colonIndex = line.indexOf(':');
                if (colonIndex > 0) {
                    String key = line.substring(0, colonIndex).trim();
                    String value = line.substring(colonIndex + 1).trim();
                    headers.put(key.toLowerCase(), value);
                }
            }

            // Handle requests
            if (path.equals("/") || path.equals("/index.html")) {
                serveStaticFile(clientSocket, out, "/index.html", "text/html");
            } else if (path.startsWith("/api/summaries")) {
                handleGetSummaries(out);
            } else if (path.startsWith("/api/generate") && method.equals("POST")) {
                handleGenerateSummaries(out);
            } else if (path.startsWith("/api/upload") && method.equals("POST")) {
                handleFileUpload(clientSocket, out, headers);
            } else if (path.startsWith("/api/")) {
                sendResponse(out, 404, "application/json", "{\"error\":\"Not found\"}");
            } else {
                sendResponse(out, 404, "text/plain", "404 Not Found");
            }

        } catch (IOException e) {
            System.err.println("Error handling request: " + e.getMessage());
        }
    }

    private void serveStaticFile(Socket clientSocket, PrintWriter out, String resourcePath, String contentType) {
        try {
            byte[] content = null;
            
            // Try to load from resources first
            InputStream resourceStream = getClass().getResourceAsStream("/web" + resourcePath);
            if (resourceStream != null) {
                content = resourceStream.readAllBytes();
                resourceStream.close();
            } else {
                // Fallback: try to load from file system
                try {
                    File file = new File("src/main/resources/web" + resourcePath);
                    if (!file.exists()) {
                        file = new File("web" + resourcePath);
                    }
                    if (file.exists()) {
                        content = java.nio.file.Files.readAllBytes(file.toPath());
                    }
                } catch (Exception e) {
                    // Ignore
                }
            }
            
            if (content == null) {
                sendResponse(out, 404, "text/plain", "404 Not Found");
                return;
            }

            out.println("HTTP/1.1 200 OK");
            out.println("Content-Type: " + contentType + "; charset=utf-8");
            out.println("Content-Length: " + content.length);
            out.println("Connection: close");
            out.println();
            out.flush();

            clientSocket.getOutputStream().write(content);
            clientSocket.getOutputStream().flush();

        } catch (IOException e) {
            sendResponse(out, 500, "text/plain", "500 Internal Server Error");
        }
    }

    private void handleGetSummaries(PrintWriter out) {
        try {
            Gson gson = new Gson();
            File outputFile = new File(OUTPUT_FILE);

            if (!outputFile.exists()) {
                sendResponse(out, 200, "application/json", "[]");
                return;
            }

            try (FileReader reader = new FileReader(outputFile)) {
                Type listType = new TypeToken<ArrayList<MainApp.SummaryOutput>>(){}.getType();
                List<MainApp.SummaryOutput> summaries = gson.fromJson(reader, listType);
                
                if (summaries == null) {
                    summaries = new ArrayList<>();
                }
                
                sendResponse(out, 200, "application/json", gson.toJson(summaries));
            }
        } catch (IOException e) {
            sendResponse(out, 500, "application/json", "{\"error\":\"Failed to read summaries\"}");
        }
    }

    private void handleGenerateSummaries(PrintWriter out) {
        try {
            MainApp.main(new String[]{"web"});
            
            // Read the generated summaries
            Gson gson = new Gson();
            File outputFile = new File(OUTPUT_FILE);
            
            if (!outputFile.exists()) {
                sendResponse(out, 200, "application/json", "[]");
                return;
            }

            try (FileReader reader = new FileReader(outputFile)) {
                Type listType = new TypeToken<ArrayList<MainApp.SummaryOutput>>(){}.getType();
                List<MainApp.SummaryOutput> summaries = gson.fromJson(reader, listType);
                
                if (summaries == null) {
                    summaries = new ArrayList<>();
                }
                
                sendResponse(out, 200, "application/json", gson.toJson(summaries));
            }
        } catch (Exception e) {
            sendResponse(out, 500, "application/json", 
                "{\"error\":\"Failed to generate summaries: " + e.getMessage() + "\"}");
        }
    }

    private void handleFileUpload(Socket clientSocket, PrintWriter out, Map<String, String> headers) {
        try {
            // Read Content-Length
            int contentLength = 0;
            String contentLengthHeader = headers.get("content-length");
            if (contentLengthHeader != null) {
                contentLength = Integer.parseInt(contentLengthHeader);
            }

            // Read the request body
            InputStream inputStream = clientSocket.getInputStream();
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[Math.min(contentLength > 0 ? contentLength : 8192, 1024 * 1024)]; // Max 1MB
            int totalRead = 0;
            
            while (totalRead < contentLength || contentLength == 0) {
                int bytesRead = inputStream.read(data);
                if (bytesRead == -1) break;
                buffer.write(data, 0, bytesRead);
                totalRead += bytesRead;
                if (contentLength == 0 && bytesRead < data.length) break;
            }

            String bodyStr = buffer.toString("UTF-8");
            
            // Try to extract JSON from multipart or use direct JSON
            String jsonContent = null;
            int jsonStart = bodyStr.indexOf("[{");
            if (jsonStart >= 0) {
                int jsonEnd = bodyStr.lastIndexOf("}]") + 2;
                jsonContent = bodyStr.substring(jsonStart, jsonEnd);
            } else if (bodyStr.trim().startsWith("[")) {
                jsonContent = bodyStr.trim();
            }
            
            if (jsonContent == null) {
                sendResponse(out, 400, "application/json", "{\"error\":\"No valid JSON data found\"}");
                return;
            }

            // Write to route_output.json
            try (FileWriter writer = new FileWriter(INPUT_FILE)) {
                writer.write(jsonContent);
            }

            // Generate summaries
            handleGenerateSummaries(out);

        } catch (Exception e) {
            sendResponse(out, 500, "application/json", 
                "{\"error\":\"Failed to upload file: " + e.getMessage().replace("\"", "\\\"") + "\"}");
        }
    }

    private void sendResponse(PrintWriter out, int statusCode, String contentType, String body) {
        out.println("HTTP/1.1 " + statusCode + " " + getStatusText(statusCode));
        out.println("Content-Type: " + contentType + "; charset=utf-8");
        out.println("Access-Control-Allow-Origin: *");
        out.println("Content-Length: " + body.getBytes().length);
        out.println("Connection: close");
        out.println();
        out.println(body);
        out.flush();
    }

    private String getStatusText(int statusCode) {
        switch (statusCode) {
            case 200: return "OK";
            case 400: return "Bad Request";
            case 404: return "Not Found";
            case 500: return "Internal Server Error";
            default: return "Unknown";
        }
    }

    public static void main(String[] args) {
        WebServer server = new WebServer();
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
        } finally {
            server.stop();
        }
    }
}

