package com.example.myapplication;
public class Order {
    private final int id;
    private final String serviceName;
    private final double price;
    private final String status;
    private final String username;

    public Order(int id, String serviceName, double price, String status, String username) {
        this.id = id;
        this.serviceName = serviceName;
        this.price = price;
        this.status = status;
        this.username = username;
    }

    public int getId() { return id; }
    public String getServiceName() { return serviceName; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
    public String getUsername() { return username; }
}
