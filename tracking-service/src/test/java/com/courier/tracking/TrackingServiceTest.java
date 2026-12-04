package com.courier.tracking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.courier.tracking.client.ShipmentClient;
import com.courier.tracking.client.ShipmentDto;
import com.courier.tracking.model.TrackingEvent;
import com.courier.tracking.model.TrackingEventUpdateRequest;
import com.courier.tracking.repository.TrackingEventRepository;
import com.courier.tracking.service.TrackingService;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class TrackingServiceTest {

    @Mock TrackingEventRepository repository;
    @Mock ShipmentClient shipmentClient;
    @InjectMocks TrackingService service;

    @Test
    void addEvent_verifiesShipmentThenSaves() {
        when(shipmentClient.getShipment("CRR1")).thenReturn(new ShipmentDto(1L, "CRR1", 1L, "Mysuru"));
        when(repository.save(any(TrackingEvent.class))).thenAnswer(inv -> {
            TrackingEvent e = inv.getArgument(0);
            e.setId(7L);
            return e;
        });

        TrackingEvent saved = service.addEvent(new TrackingEvent(null, "CRR1", "IN_TRANSIT", "Bengaluru Hub"));

        assertEquals(7L, saved.getId());
        assertEquals("IN_TRANSIT", saved.getStatus());
        verify(shipmentClient).getShipment("CRR1");
    }

    @Test
    void addEvent_unknownShipment_throwsNotFound() {
        Request request = Request.create(Request.HttpMethod.GET, "/x", Collections.emptyMap(), null,
                StandardCharsets.UTF_8, new RequestTemplate());
        when(shipmentClient.getShipment("BAD"))
                .thenThrow(new FeignException.NotFound("not found", request, null, Collections.emptyMap()));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.addEvent(new TrackingEvent(null, "BAD", "IN_TRANSIT", "Hub")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void getHistory_returnsEventsInOrder() {
        when(repository.findByTrackingNumberOrderByIdAsc("CRR1")).thenReturn(List.of(
                new TrackingEvent(1L, "CRR1", "CREATED", "Origin Hub"),
                new TrackingEvent(2L, "CRR1", "IN_TRANSIT", "Bengaluru Hub")));

        List<TrackingEvent> history = service.getHistory("CRR1");

        assertEquals(2, history.size());
        assertEquals("CREATED", history.get(0).getStatus());
    }

    @Test
    void update_changesStatusAndLocation() {
        TrackingEvent existing = new TrackingEvent(2L, "CRR1", "PICKED_UP", "Origin Hub");
        when(repository.findById(2L)).thenReturn(Optional.of(existing));
        when(repository.save(any(TrackingEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        TrackingEvent result = service.update(2L, new TrackingEventUpdateRequest("IN_TRANSIT", "Bengaluru Hub"));

        assertEquals("IN_TRANSIT", result.getStatus());
        assertEquals("Bengaluru Hub", result.getLocation());
        assertEquals("CRR1", result.getTrackingNumber());
    }

    @Test
    void update_unknownEvent_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.update(99L, new TrackingEventUpdateRequest("IN_TRANSIT", "Hub")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void delete_removesEvent() {
        TrackingEvent existing = new TrackingEvent(2L, "CRR1", "IN_TRANSIT", "Hub");
        when(repository.findById(2L)).thenReturn(Optional.of(existing));

        service.delete(2L);

        verify(repository).delete(existing);
    }

    @Test
    void deleteHistory_removesAllEventsOfShipment() {
        service.deleteHistory("CRR1");

        verify(repository).deleteByTrackingNumber("CRR1");
    }
}
