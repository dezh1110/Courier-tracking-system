package com.courier.shipment.service;

import com.courier.shipment.client.CustomerClient;
import com.courier.shipment.client.TrackingClient;
import com.courier.shipment.dto.CreateShipmentRequest;
import com.courier.shipment.dto.CustomerDto;
import com.courier.shipment.dto.ShipmentDetailsResponse;
import com.courier.shipment.dto.TrackingEventDto;
import com.courier.shipment.model.Shipment;
import com.courier.shipment.repository.ShipmentRepository;
import feign.FeignException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ShipmentService {

    private final ShipmentRepository repository;
    private final CustomerClient customerClient;
    private final TrackingClient trackingClient;

    public ShipmentService(ShipmentRepository repository, CustomerClient customerClient, TrackingClient trackingClient) {
        this.repository = repository;
        this.customerClient = customerClient;
        this.trackingClient = trackingClient;
    }

    // NOTE: deliberately NOT @Transactional. tracking-service calls back into this service to verify the
    // shipment exists, so the row must already be committed when we call it (repository.save commits on its own).
    public Shipment create(CreateShipmentRequest request) {
        // 1) shipment -> customer : does the customer exist?
        try {
            customerClient.getCustomer(request.customerId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer " + request.customerId() + " does not exist");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Customer service unavailable");
        }

        Shipment shipment = repository.save(
                new Shipment(null, generateTrackingNumber(), request.customerId(), request.destination()));

        // 2) shipment -> tracking : record the first tracking event
        try {
            trackingClient.addEvent(new TrackingEventDto(null, shipment.getTrackingNumber(), "CREATED", "Origin Hub"));
        } catch (FeignException e) {
            repository.delete(shipment);   // compensate so we never keep a shipment with no tracking
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Tracking service unavailable, shipment not created");
        }
        return shipment;
    }

    public List<Shipment> findAll() {
        return repository.findAll();
    }

    public List<Shipment> findByCustomer(Long customerId) {
        return repository.findByCustomerId(customerId);
    }

    public Shipment findByTrackingNumber(String trackingNumber) {
        return repository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment " + trackingNumber + " not found"));
    }

    public Shipment updateDestination(String trackingNumber, String destination) {
        Shipment shipment = findByTrackingNumber(trackingNumber);
        shipment.setDestination(destination);
        return repository.save(shipment);
    }

    /** Deletes the shipment and (via tracking-service) its whole tracking history. */
    public void delete(String trackingNumber) {
        Shipment shipment = findByTrackingNumber(trackingNumber);
        try {
            trackingClient.deleteHistory(trackingNumber);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Tracking service unavailable, shipment not deleted");
        }
        repository.delete(shipment);
    }

    /** Combines data from all three services into one response. */
    public ShipmentDetailsResponse getDetails(String trackingNumber) {
        Shipment shipment = findByTrackingNumber(trackingNumber);
        try {
            CustomerDto customer = customerClient.getCustomer(shipment.getCustomerId());
            List<TrackingEventDto> events = trackingClient.getHistory(trackingNumber);
            return new ShipmentDetailsResponse(shipment, customer, events);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "A dependent service is unavailable");
        }
    }

    private String generateTrackingNumber() {
        return "CRR" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
