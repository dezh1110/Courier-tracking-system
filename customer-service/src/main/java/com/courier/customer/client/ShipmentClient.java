package com.courier.customer.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Customer-service -> Shipment-service (resolved through Eureka by service name)
@FeignClient(name = "shipment-service")
public interface ShipmentClient {

    @GetMapping("/api/shipments/customer/{customerId}")
    List<ShipmentDto> getByCustomer(@PathVariable("customerId") Long customerId);
}
