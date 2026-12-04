package com.courier.tracking.service;

import com.courier.tracking.client.ShipmentClient;
import com.courier.tracking.model.TrackingEvent;
import com.courier.tracking.model.TrackingEventUpdateRequest;
import com.courier.tracking.repository.TrackingEventRepository;
import feign.FeignException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TrackingService {

    private final TrackingEventRepository repository;
    private final ShipmentClient shipmentClient;

    public TrackingService(TrackingEventRepository repository, ShipmentClient shipmentClient) {
        this.repository = repository;
        this.shipmentClient = shipmentClient;
    }

    public TrackingEvent addEvent(TrackingEvent event) {
        verifyShipmentExists(event.getTrackingNumber());
        event.setId(null);
        return repository.save(event);
    }

    public List<TrackingEvent> getHistory(String trackingNumber) {
        return repository.findByTrackingNumberOrderByIdAsc(trackingNumber);
    }

    public TrackingEvent update(Long id, TrackingEventUpdateRequest request) {
        TrackingEvent event = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tracking event " + id + " not found"));
        event.setStatus(request.status());
        event.setLocation(request.location());
        return repository.save(event);
    }

    public void delete(Long id) {
        TrackingEvent event = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tracking event " + id + " not found"));
        repository.delete(event);
    }

    /** Called by shipment-service when a shipment is deleted: removes the whole tracking history. */
    @Transactional
    public void deleteHistory(String trackingNumber) {
        repository.deleteByTrackingNumber(trackingNumber);
    }

    private void verifyShipmentExists(String trackingNumber) {
        try {
            shipmentClient.getShipment(trackingNumber);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment " + trackingNumber + " not found");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Shipment service unavailable");
        }
    }
}
