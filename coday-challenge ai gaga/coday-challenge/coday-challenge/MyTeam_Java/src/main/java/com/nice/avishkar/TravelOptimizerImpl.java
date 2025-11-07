package com.nice.avishkar;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TravelOptimizerImpl implements ITravelOptimizer {

    private boolean generateSummary;
    private SummaryGenerator summaryGenerator;

    TravelOptimizerImpl(boolean generateSummary) {
        this.generateSummary = generateSummary;
        if (generateSummary) {
            // Use the same token as in AISummaryGenerator
            String apiToken = System.getenv("HUGGING_FACE_API_TOKEN") != null
                    ? System.getenv("HUGGING_FACE_API_TOKEN")
                    : "hf_VkFJTnVvRndvclRXa2JLZ3ZtcnVHRGpTZ2JqTXNHbHVwdw==";
            this.summaryGenerator = new SummaryGenerator(apiToken);
        }
    }

    public Map<String, OptimalTravelSchedule> getOptimalTravelOptions(ResourceInfo resourceInfo) throws IOException {
        // Parse CSV files
        List<ScheduleEntry> schedules = parseSchedules(resourceInfo.getTransportSchedulePath());
        List<CustomerRequest> requests = parseRequests(resourceInfo.getCustomerRequestPath());

        // Build graph
        Map<String, List<ScheduleEntry>> graph = buildGraph(schedules);

        // Process each request
        Map<String, OptimalTravelSchedule> results = new HashMap<>();
        for (CustomerRequest request : requests) {
            List<PathInfo> allPaths = findAllPaths(graph, request.getSource(), request.getDestination());
            PathInfo optimalPath = selectOptimalPath(allPaths, request.getCriteria());

            List<Route> routes = new ArrayList<>();
            String summary = "Not generated";

            if (optimalPath != null) {
                routes = createRoutes(optimalPath);
                if (generateSummary) {
                    summary = generateAISummary(request, optimalPath);
                }
            } else {
                summary = "No routes available";
            }

            OptimalTravelSchedule schedule = new OptimalTravelSchedule(
                routes,
                request.getCriteria(),
                optimalPath != null ? optimalPath.getValue(request.getCriteria()) : 0,
                summary
            );
            results.put(request.getRequestId(), schedule);
        }

        return results;
    }



    private static class PathInfo {
        List<ScheduleEntry> legs;
        long totalTime, totalCost;
        int hops;

        PathInfo(List<ScheduleEntry> legs) {
            this.legs = legs;
            this.hops = legs.size() - 1;
            calculateMetrics();
        }

        private void calculateMetrics() {
            totalTime = 0;
            totalCost = 0;

            for (int i = 0; i < legs.size(); i++) {
                ScheduleEntry leg = legs.get(i);
                totalCost += leg.cost;

                long depMinutes = timeToMinutes(leg.departureTime);
                long arrMinutes = timeToMinutes(leg.arrivalTime);

                if (arrMinutes < depMinutes) {
                    arrMinutes += 24 * 60; // Next day
                }

                totalTime += (arrMinutes - depMinutes);

                // Add waiting time for next leg
                if (i < legs.size() - 1) {
                    ScheduleEntry nextLeg = legs.get(i + 1);
                    long nextDepMinutes = timeToMinutes(nextLeg.departureTime);
                    long waiting = nextDepMinutes - arrMinutes;
                    if (waiting < 0) {
                        waiting += 24 * 60; // Next day
                    }
                    totalTime += waiting;
                }
            }
        }

        long getValue(String criteria) {
            switch (criteria.toLowerCase()) {
                case "time": return totalTime;
                case "cost": return totalCost;
                case "hops": return hops;
                default: return 0;
            }
        }
    }

    // CSV parsing
    private List<ScheduleEntry> parseSchedules(Path path) throws IOException {
        List<ScheduleEntry> schedules = new ArrayList<>();
        List<String> lines = Files.readAllLines(path);
        for (int i = 1; i < lines.size(); i++) { // Skip header
            String[] parts = lines.get(i).split(",");
            schedules.add(new ScheduleEntry(
                parts[0], parts[1], parts[2], parts[3], parts[4], Integer.parseInt(parts[5])
            ));
        }
        return schedules;
    }

    private List<CustomerRequest> parseRequests(Path path) throws IOException {
        List<CustomerRequest> requests = new ArrayList<>();
        List<String> lines = Files.readAllLines(path);
        for (int i = 1; i < lines.size(); i++) { // Skip header
            String[] parts = lines.get(i).split(",");
            requests.add(new CustomerRequest(
                parts[0], parts[1], parts[2], parts[3], parts[4]
            ));
        }
        return requests;
    }

    // Graph building
    private Map<String, List<ScheduleEntry>> buildGraph(List<ScheduleEntry> schedules) {
        Map<String, List<ScheduleEntry>> graph = new HashMap<>();
        for (ScheduleEntry schedule : schedules) {
            graph.computeIfAbsent(schedule.source, k -> new ArrayList<>()).add(schedule);
        }
        return graph;
    }

    // Path finding using DFS
    private List<PathInfo> findAllPaths(Map<String, List<ScheduleEntry>> graph, String start, String end) {
        List<PathInfo> paths = new ArrayList<>();
        dfs(graph, start, end, new ArrayList<>(), new HashSet<>(), paths);
        return paths;
    }

    private void dfs(Map<String, List<ScheduleEntry>> graph, String current, String end,
                     List<ScheduleEntry> currentPath, Set<String> visited, List<PathInfo> paths) {
        if (current.equals(end) && !currentPath.isEmpty()) {
            paths.add(new PathInfo(new ArrayList<>(currentPath)));
            return;
        }

        List<ScheduleEntry> neighbors = graph.get(current);
        if (neighbors == null) return;

        for (ScheduleEntry leg : neighbors) {
            if (!visited.contains(leg.destination)) {
                currentPath.add(leg);
                visited.add(leg.destination);
                dfs(graph, leg.destination, end, currentPath, visited, paths);
                visited.remove(leg.destination);
                currentPath.remove(currentPath.size() - 1);
            }
        }
    }

    // Path selection with tie-breaking
    private PathInfo selectOptimalPath(List<PathInfo> paths, String criteria) {
        if (paths.isEmpty()) return null;

        PathInfo best = null;
        for (PathInfo path : paths) {
            if (best == null || isBetter(path, best, criteria)) {
                best = path;
            }
        }
        return best;
    }

    private boolean isBetter(PathInfo candidate, PathInfo current, String criteria) {
        long candValue = candidate.getValue(criteria);
        long currValue = current.getValue(criteria);

        if (candValue != currValue) {
            // Lower is better for all criteria
            return candValue < currValue;
        }

        // Tie-breaking rules
        switch (criteria.toLowerCase()) {
            case "time":
                // Prefer lower cost, then fewer hops
                if (candidate.totalCost != current.totalCost) {
                    return candidate.totalCost < current.totalCost;
                }
                return candidate.hops < current.hops;

            case "cost":
                // Prefer lower time, then fewer hops
                if (candidate.totalTime != current.totalTime) {
                    return candidate.totalTime < current.totalTime;
                }
                return candidate.hops < current.hops;

            case "hops":
                // Prefer lower time, then lower cost
                if (candidate.totalTime != current.totalTime) {
                    return candidate.totalTime < current.totalTime;
                }
                return candidate.totalCost < current.totalCost;

            default:
                return false;
        }
    }

    // Route creation
    private List<Route> createRoutes(PathInfo path) {
        List<Route> routes = new ArrayList<>();
        for (ScheduleEntry leg : path.legs) {
            routes.add(new Route(leg.source, leg.destination, leg.mode, leg.departureTime, leg.arrivalTime));
        }
        return routes;
    }

    // AI Summary generation
    private String generateAISummary(CustomerRequest request, PathInfo path) {
        if (summaryGenerator != null) {
            OptimalTravelSchedule tempSchedule = new OptimalTravelSchedule(
                createRoutes(path), request.getCriteria(), path.getValue(request.getCriteria()), ""
            );
            return summaryGenerator.generateSummary(tempSchedule);
        }
        return "Not generated";
    }

    // Time utilities
    private static long timeToMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }
}
