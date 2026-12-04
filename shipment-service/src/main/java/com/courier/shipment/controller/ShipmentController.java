package com.courier.shipment.controller;

import com.courier.shipment.dto.CreateShipmentRequest;
import com.courier.shipment.dto.ShipmentDetailsResponse;
import com.courier.shipment.dto.UpdateShipmentRequest;
import com.courier.shipment.model.Shipment;
import com.courier.shipment.service.ShipmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentService service;

    public ShipmentController(ShipmentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Shipment create(@Valid @RequestBody CreateShipmentRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<Shipment> all() {
        return service.findAll();
    }

    @GetMapping("/customer/{customerId}")
    public List<Shipment> byCustomer(@PathVariable Long customerId) {
        return service.findByCustomer(customerId);
    }

    @GetMapping("/{trackingNumber}")
    public Shipment get(@PathVariable String trackingNumber) {
        return service.findByTrackingNumber(trackingNumber);
    }

    @PutMapping("/{trackingNumber}")
    public Shipment update(@PathVariable String trackingNumber, @Valid @RequestBody UpdateShipmentRequest request) {
        return service.updateDestination(trackingNumber, request.destination());
    }

    @DeleteMapping("/{trackingNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String trackingNumber) {
        service.delete(trackingNumber);
    }

    @GetMapping("/{trackingNumber}/details")
    public ShipmentDetailsResponse details(@PathVariable String trackingNumber) {
        return service.getDetails(trackingNumber);
    }
}
