package com.courier.shipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.courier.shipment.client.CustomerClient;
import com.courier.shipment.client.TrackingClient;
import com.courier.shipment.dto.CreateShipmentRequest;
import com.courier.shipment.dto.CustomerDto;
import com.courier.shipment.dto.ShipmentDetailsResponse;
import com.courier.shipment.dto.TrackingEventDto;
import com.courier.shipment.model.Shipment;
import com.courier.shipment.repository.ShipmentRepository;
import com.courier.shipment.service.ShipmentService;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ShipmentServiceTest {

    @Mock ShipmentRepository repository;
    @Mock CustomerClient customerClient;
    @Mock TrackingClient trackingClient;
    @InjectMocks ShipmentService service;

    private FeignException.NotFound notFound() {
        Request request = Request.create(Request.HttpMethod.GET, "/x", Collections.emptyMap(), null,
                StandardCharsets.UTF_8, new RequestTemplate());
        return new FeignException.NotFound("not found", request, null, Collections.emptyMap());
    }

    @Test
    void create_success_savesShipmentAndCreatesFirstTrackingEvent() {
        when(customerClient.getCustomer(1L)).thenReturn(new CustomerDto(1L, "Asha", "a@b.com", "999"));
        when(repository.save(any(Shipment.class))).thenAnswer(inv -> {
            Shipment s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        Shipment result = service.create(new CreateShipmentRequest(1L, "Mysuru"));

        assertTrue(result.getTrackingNumber().startsWith("CRR"));
        assertEquals(1L, result.getCustomerId());
        ArgumentCaptor<TrackingEventDto> captor = ArgumentCaptor.forClass(TrackingEventDto.class);
        verify(trackingClient).addEvent(captor.capture());
        assertEquals("CREATED", captor.getValue().status());
        assertEquals(result.getTrackingNumber(), captor.getValue().trackingNumber());
    }

    @Test
    void create_unknownCustomer_throwsBadRequest_andSavesNothing() {
        when(customerClient.getCustomer(99L)).thenThrow(notFound());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.create(new CreateShipmentRequest(99L, "Mysuru")));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repository, never()).save(any());
        verifyNoInteractions(trackingClient);
    }

    @Test
    void create_trackingServiceDown_rollsBackShipment() {
        FeignException down = mock(FeignException.class);
        when(customerClient.getCustomer(1L)).thenReturn(new CustomerDto(1L, "Asha", "a@b.com", "999"));
        when(repository.save(any(Shipment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(trackingClient.addEvent(any(TrackingEventDto.class))).thenThrow(down);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.create(new CreateShipmentRequest(1L, "Mysuru")));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
        verify(repository).delete(any(Shipment.class));
    }

    @Test
    void getDetails_combinesDataFromAllServices() {
        Shipment shipment = new Shipment(1L, "CRR12345678", 1L, "Mysuru");
        when(repository.findByTrackingNumber("CRR12345678")).thenReturn(Optional.of(shipment));
        when(customerClient.getCustomer(1L)).thenReturn(new CustomerDto(1L, "Asha", "a@b.com", "999"));
        when(trackingClient.getHistory("CRR12345678"))
                .thenReturn(List.of(new TrackingEventDto(1L, "CRR12345678", "CREATED", "Origin Hub")));

        ShipmentDetailsResponse details = service.getDetails("CRR12345678");

        assertEquals("Asha", details.customer().name());
        assertEquals(1, details.events().size());
        assertEquals("Mysuru", details.shipment().getDestination());
    }

    @Test
    void updateDestination_changesDestination() {
        Shipment shipment = new Shipment(1L, "CRR1", 1L, "Mysuru");
        when(repository.findByTrackingNumber("CRR1")).thenReturn(Optional.of(shipment));
        when(repository.save(any(Shipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Shipment result = service.updateDestination("CRR1", "Hubballi");

        assertEquals("Hubballi", result.getDestination());
        assertEquals("CRR1", result.getTrackingNumber());
    }

    @Test
    void updateDestination_unknownShipment_throwsNotFound() {
        when(repository.findByTrackingNumber("BAD")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.updateDestination("BAD", "Hubballi"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void delete_removesTrackingHistoryThenShipment() {
        Shipment shipment = new Shipment(1L, "CRR1", 1L, "Mysuru");
        when(repository.findByTrackingNumber("CRR1")).thenReturn(Optional.of(shipment));

        service.delete("CRR1");

        verify(trackingClient).deleteHistory("CRR1");
        verify(repository).delete(shipment);
    }

    @Test
    void delete_trackingServiceDown_keepsShipment() {
        FeignException down = mock(FeignException.class);
        when(repository.findByTrackingNumber("CRR1")).thenReturn(Optional.of(new Shipment(1L, "CRR1", 1L, "Mysuru")));
        doThrow(down).when(trackingClient).deleteHistory("CRR1");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.delete("CRR1"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
        verify(repository, never()).delete(any(Shipment.class));
    }
}
