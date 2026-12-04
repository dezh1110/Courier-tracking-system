package com.courier.tracking;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.courier.tracking.controller.TrackingController;
import com.courier.tracking.model.TrackingEvent;
import com.courier.tracking.model.TrackingEventUpdateRequest;
import com.courier.tracking.service.TrackingService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TrackingController.class)
class TrackingControllerTest {

    @Autowired MockMvc mvc;
    @MockBean TrackingService service;

    @Test
    void addEvent_returns201() throws Exception {
        when(service.addEvent(any(TrackingEvent.class))).thenReturn(new TrackingEvent(1L, "CRR1", "IN_TRANSIT", "Bengaluru Hub"));

        mvc.perform(post("/api/tracking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trackingNumber\":\"CRR1\",\"status\":\"IN_TRANSIT\",\"location\":\"Bengaluru Hub\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("IN_TRANSIT"));
    }

    @Test
    void addEvent_invalidStatus_returns400() throws Exception {
        mvc.perform(post("/api/tracking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trackingNumber\":\"CRR1\",\"status\":\"LOST_IN_SPACE\",\"location\":\"Hub\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void history_returnsList() throws Exception {
        when(service.getHistory("CRR1")).thenReturn(List.of(
                new TrackingEvent(1L, "CRR1", "CREATED", "Origin Hub"),
                new TrackingEvent(2L, "CRR1", "DELIVERED", "Mysuru")));

        mvc.perform(get("/api/tracking/CRR1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].status").value("DELIVERED"));
    }

    @Test
    void updateEvent_returns200() throws Exception {
        when(service.update(eq(2L), any(TrackingEventUpdateRequest.class)))
                .thenReturn(new TrackingEvent(2L, "CRR1", "IN_TRANSIT", "Bengaluru Hub"));

        mvc.perform(put("/api/tracking/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_TRANSIT\",\"location\":\"Bengaluru Hub\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Bengaluru Hub"));
    }

    @Test
    void updateEvent_invalidStatus_returns400() throws Exception {
        mvc.perform(put("/api/tracking/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"NOPE\",\"location\":\"Hub\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteEvent_returns204() throws Exception {
        mvc.perform(delete("/api/tracking/2")).andExpect(status().isNoContent());
    }

    @Test
    void deleteHistory_returns204() throws Exception {
        mvc.perform(delete("/api/tracking/shipment/CRR1")).andExpect(status().isNoContent());
    }
}
