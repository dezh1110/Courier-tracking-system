package com.courier.tracking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Tracking-service -> Shipment-service (verify the shipment exists before logging an event)
@FeignClient(name = "shipment-service")
public interface ShipmentClient {

    @GetMapping("/api/shipments/{trackingNumber}")
    ShipmentDto getShipment(@PathVariable("trackingNumber") String trackingNumber);
}
