package com.courier.tracking.client;

public record ShipmentDto(Long id, String trackingNumber, Long customerId, String destination) {
}
