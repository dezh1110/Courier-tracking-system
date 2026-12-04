package com.courier.shipment.client;

import com.courier.shipment.dto.TrackingEventDto;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

// Shipment-service -> Tracking-service
@FeignClient(name = "tracking-service")
public interface TrackingClient {

    @PostMapping("/api/tracking")
    TrackingEventDto addEvent(@RequestBody TrackingEventDto event);

    @DeleteMapping("/api/tracking/shipment/{trackingNumber}")
    void deleteHistory(@PathVariable("trackingNumber") String trackingNumber);

    @GetMapping("/api/tracking/{trackingNumber}")
    List<TrackingEventDto> getHistory(@PathVariable("trackingNumber") String trackingNumber);
}
