package com.courier.shipment.dto;

public record TrackingEventDto(Long id, String trackingNumber, String status, String location) {
}
