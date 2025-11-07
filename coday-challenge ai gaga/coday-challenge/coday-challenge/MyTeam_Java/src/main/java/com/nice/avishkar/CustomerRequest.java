package com.nice.avishkar;

public class CustomerRequest {
    private String requestId;
    private String customerName;
    private String source;
    private String destination;
    private String criteria;

    public CustomerRequest(String requestId, String customerName, String source, String destination, String criteria) {
        this.requestId = requestId;
        this.customerName = customerName;
        this.source = source;
        this.destination = destination;
        this.criteria = criteria;
    }

    // Getters
    public String getRequestId() { return requestId; }
    public String getCustomerName() { return customerName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getCriteria() { return criteria; }
}
