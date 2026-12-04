package com.courier.tracking.controller;

import com.courier.tracking.model.TrackingEvent;
import com.courier.tracking.model.TrackingEventUpdateRequest;
import com.courier.tracking.service.TrackingService;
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
@RequestMapping("/api/tracking")
public class TrackingController {

    private final TrackingService service;

    public TrackingController(TrackingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrackingEvent addEvent(@Valid @RequestBody TrackingEvent event) {
        return service.addEvent(event);
    }

    @PutMapping("/{id}")
    public TrackingEvent update(@PathVariable Long id, @Valid @RequestBody TrackingEventUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @DeleteMapping("/shipment/{trackingNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHistory(@PathVariable String trackingNumber) {
        service.deleteHistory(trackingNumber);
    }

    @GetMapping("/{trackingNumber}")
    public List<TrackingEvent> history(@PathVariable String trackingNumber) {
        return service.getHistory(trackingNumber);
    }
}
