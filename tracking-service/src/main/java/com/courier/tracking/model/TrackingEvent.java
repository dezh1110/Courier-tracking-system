package com.courier.tracking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "tracking_events")
public class TrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                       // field 1

    @NotBlank(message = "trackingNumber is required")
    private String trackingNumber;         // field 2

    @NotBlank(message = "status is required")
    @Pattern(regexp = "CREATED|PICKED_UP|IN_TRANSIT|OUT_FOR_DELIVERY|DELIVERED",
             message = "status must be CREATED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY or DELIVERED")
    private String status;                 // field 3

    @NotBlank(message = "location is required")
    private String location;               // field 4

    public TrackingEvent() {}

    public TrackingEvent(Long id, String trackingNumber, String status, String location) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.status = status;
        this.location = location;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
