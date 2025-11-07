package com.nice.avishkar;

import java.util.*;

public class RouteOptimizer {
    private List<ScheduleEntry> schedules;
    private Map<String, List<ScheduleEntry>> graph;

    public RouteOptimizer(List<ScheduleEntry> schedules) {
        this.schedules = schedules;
        buildGraph();
    }

    private void buildGraph() {
        graph = new HashMap<>();
        for (ScheduleEntry entry : schedules) {
            graph.computeIfAbsent(entry.getSource(), k -> new ArrayList<>()).add(entry);
        }
    }

    public List<List<ScheduleEntry>> findAllRoutes(String source, String destination) {
        List<List<ScheduleEntry>> allRoutes = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        findRoutesRecursive(source, destination, new ArrayList<>(), visited, allRoutes);
        return allRoutes;
    }

    private void findRoutesRecursive(String current, String destination, List<ScheduleEntry> currentPath,
                                   Set<String> visited, List<List<ScheduleEntry>> allRoutes) {
        if (current.equals(destination)) {
            allRoutes.add(new ArrayList<>(currentPath));
            return;
        }

        if (!graph.containsKey(current) || visited.contains(current)) {
            return;
        }

        visited.add(current);
        for (ScheduleEntry entry : graph.get(current)) {
            currentPath.add(entry);
            findRoutesRecursive(entry.getDestination(), destination, currentPath, visited, allRoutes);
            currentPath.remove(currentPath.size() - 1);
        }
        visited.remove(current);
    }

    public OptimalTravelSchedule findOptimalRoute(String source, String destination, String criteria) {
        List<List<ScheduleEntry>> allRoutes = findAllRoutes(source, destination);

        if (allRoutes.isEmpty()) {
            return new OptimalTravelSchedule(new ArrayList<>(), criteria, 0, "No routes available");
        }

        OptimalTravelSchedule best = null;
        for (List<ScheduleEntry> route : allRoutes) {
            OptimalTravelSchedule candidate = evaluateRoute(route, criteria);
            if (best == null || isBetter(candidate, best, criteria)) {
                best = candidate;
            }
        }

        return best;
    }

    private OptimalTravelSchedule evaluateRoute(List<ScheduleEntry> route, String criteria) {
        List<Route> routeList = new ArrayList<>();
        int totalTime = 0;
        int totalCost = 0;
        String prevArrival = null;

        for (ScheduleEntry entry : route) {
            int waitingTime = entry.getWaitingTimeMinutes(prevArrival);
            totalTime += entry.getTravelTimeMinutes() + waitingTime;
            totalCost += entry.getCost();

            routeList.add(new Route(entry.getSource(), entry.getDestination(), entry.getMode(),
                                  entry.getDepartureTime(), entry.getArrivalTime()));

            prevArrival = entry.getArrivalTime();
        }

        long value = criteria.equalsIgnoreCase("time") ? totalTime :
                    criteria.equalsIgnoreCase("cost") ? totalCost : route.size();

        return new OptimalTravelSchedule(routeList, criteria, value, "");
    }

    private boolean isBetter(OptimalTravelSchedule candidate, OptimalTravelSchedule best, String criteria) {
        if (candidate.getValue() < best.getValue()) return true;
        if (candidate.getValue() > best.getValue()) return false;

        // Tie-breaking rules
        if (criteria.equalsIgnoreCase("time")) {
            // Prefer lower cost, then fewer hops
            int candidateCost = calculateTotalCost(candidate.getRoutes());
            int bestCost = calculateTotalCost(best.getRoutes());
            if (candidateCost < bestCost) return true;
            if (candidateCost > bestCost) return false;
            return candidate.getRoutes().size() < best.getRoutes().size();
        } else if (criteria.equalsIgnoreCase("cost")) {
            // Prefer less time, then fewer hops
            int candidateTime = calculateTotalTime(candidate.getRoutes());
            int bestTime = calculateTotalTime(best.getRoutes());
            if (candidateTime < bestTime) return true;
            if (candidateTime > bestTime) return false;
            return candidate.getRoutes().size() < best.getRoutes().size();
        } else { // hops
            // Prefer less time, then lower cost
            int candidateTime = calculateTotalTime(candidate.getRoutes());
            int bestTime = calculateTotalTime(best.getRoutes());
            if (candidateTime < bestTime) return true;
            if (candidateTime > bestTime) return false;
            int candidateCost = calculateTotalCost(candidate.getRoutes());
            int bestCost = calculateTotalCost(best.getRoutes());
            return candidateCost < bestCost;
        }
    }

    private int calculateTotalCost(List<Route> routes) {
        // This is a simplified calculation - in real implementation, we'd need cost data
        // For now, return a dummy value
        return routes.size() * 100;
    }

    private int calculateTotalTime(List<Route> routes) {
        // This is a simplified calculation - in real implementation, we'd need time data
        // For now, return a dummy value
        return routes.size() * 60;
    }
}
