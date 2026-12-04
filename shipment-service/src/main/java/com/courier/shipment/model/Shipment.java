package com.courier.shipment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "shipments")
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                       // field 1

    @Column(unique = true, nullable = false)
    private String trackingNumber;         // field 2

    private Long customerId;               // field 3 (refers to a customer in customer-service)

    private String destination;            // field 4

    public Shipment() {}

    public Shipment(Long id, String trackingNumber, Long customerId, String destination) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.customerId = customerId;
        this.destination = destination;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
}
