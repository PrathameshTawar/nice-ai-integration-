package com.nice.avishkar;

public class ScheduleEntry {
    private String source;
    private String destination;
    private String mode;
    private String departureTime;
    private String arrivalTime;
    private int cost;

    public ScheduleEntry(String source, String destination, String mode, String departureTime, String arrivalTime, int cost) {
        this.source = source;
        this.destination = destination;
        this.mode = mode;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.cost = cost;
    }

    // Getters
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getMode() { return mode; }
    public String getDepartureTime() { return departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public int getCost() { return cost; }

    // Calculate travel time in minutes
    public int getTravelTimeMinutes() {
        return timeToMinutes(arrivalTime) - timeToMinutes(departureTime);
    }

    // Calculate waiting time from previous arrival
    public int getWaitingTimeMinutes(String previousArrivalTime) {
        if (previousArrivalTime == null) return 0;
        int prevArrival = timeToMinutes(previousArrivalTime);
        int dep = timeToMinutes(departureTime);
        return Math.max(0, dep - prevArrival);
    }

    private int timeToMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }
}
