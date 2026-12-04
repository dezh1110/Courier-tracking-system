package com.courier.customer.client;

public record ShipmentDto(Long id, String trackingNumber, Long customerId, String destination) {
}
