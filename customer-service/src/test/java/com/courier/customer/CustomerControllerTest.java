package com.courier.customer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.courier.customer.controller.CustomerController;
import com.courier.customer.model.Customer;
import com.courier.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired MockMvc mvc;
    @MockBean CustomerService service;

    @Test
    void createCustomer_returns201() throws Exception {
        when(service.create(any(Customer.class))).thenReturn(new Customer(1L, "Asha", "asha@mail.com", "9876543210"));

        mvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"email\":\"asha@mail.com\",\"phone\":\"9876543210\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Asha"));
    }

    @Test
    void createCustomer_invalidEmail_returns400() throws Exception {
        mvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"email\":\"not-an-email\",\"phone\":\"9876543210\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCustomer_notFound_returns404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer 99 not found"));

        mvc.perform(get("/api/customers/99")).andExpect(status().isNotFound());
    }

    @Test
    void updateCustomer_returns200() throws Exception {
        when(service.update(eq(1L), any(Customer.class))).thenReturn(new Customer(1L, "Asha K", "asha@mail.com", "9876543210"));

        mvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha K\",\"email\":\"asha@mail.com\",\"phone\":\"9876543210\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha K"));
    }

    @Test
    void deleteCustomer_returns204() throws Exception {
        mvc.perform(delete("/api/customers/1")).andExpect(status().isNoContent());
    }

    @Test
    void deleteCustomer_withShipments_returns409() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Customer has 1 shipment(s)"))
                .when(service).delete(1L);

        mvc.perform(delete("/api/customers/1")).andExpect(status().isConflict());
    }
}
