package com.courier.shipment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.courier.shipment.controller.ShipmentController;
import com.courier.shipment.dto.CreateShipmentRequest;
import com.courier.shipment.dto.CustomerDto;
import com.courier.shipment.dto.ShipmentDetailsResponse;
import com.courier.shipment.dto.TrackingEventDto;
import com.courier.shipment.model.Shipment;
import com.courier.shipment.service.ShipmentService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ShipmentController.class)
class ShipmentControllerTest {

    @Autowired MockMvc mvc;
    @MockBean ShipmentService service;

    @Test
    void createShipment_returns201() throws Exception {
        when(service.create(any(CreateShipmentRequest.class))).thenReturn(new Shipment(1L, "CRR12345678", 1L, "Mysuru"));

        mvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"destination\":\"Mysuru\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.trackingNumber").value("CRR12345678"));
    }

    @Test
    void createShipment_missingDestination_returns400() throws Exception {
        mvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void details_returnsAggregatedResponse() throws Exception {
        when(service.getDetails("CRR12345678")).thenReturn(new ShipmentDetailsResponse(
                new Shipment(1L, "CRR12345678", 1L, "Mysuru"),
                new CustomerDto(1L, "Asha", "a@b.com", "999"),
                List.of(new TrackingEventDto(1L, "CRR12345678", "CREATED", "Origin Hub"))));

        mvc.perform(get("/api/shipments/CRR12345678/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer.name").value("Asha"))
                .andExpect(jsonPath("$.events[0].status").value("CREATED"));
    }

    @Test
    void updateShipment_returns200() throws Exception {
        when(service.updateDestination("CRR12345678", "Hubballi")).thenReturn(new Shipment(1L, "CRR12345678", 1L, "Hubballi"));

        mvc.perform(put("/api/shipments/CRR12345678")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"destination\":\"Hubballi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destination").value("Hubballi"));
    }

    @Test
    void updateShipment_blankDestination_returns400() throws Exception {
        mvc.perform(put("/api/shipments/CRR12345678")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"destination\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteShipment_returns204() throws Exception {
        mvc.perform(delete("/api/shipments/CRR12345678")).andExpect(status().isNoContent());
    }
}
