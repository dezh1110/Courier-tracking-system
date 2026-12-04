package com.courier.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.courier.customer.client.ShipmentClient;
import com.courier.customer.client.ShipmentDto;
import com.courier.customer.model.Customer;
import com.courier.customer.repository.CustomerRepository;
import com.courier.customer.service.CustomerService;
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
class CustomerServiceTest {

    @Mock CustomerRepository repository;
    @Mock ShipmentClient shipmentClient;
    @InjectMocks CustomerService service;

    @Test
    void create_savesAndReturnsCustomer() {
        Customer input = new Customer(null, "Asha", "asha@mail.com", "9876543210");
        when(repository.save(any(Customer.class))).thenReturn(new Customer(1L, "Asha", "asha@mail.com", "9876543210"));

        Customer saved = service.create(input);

        assertEquals(1L, saved.getId());
        assertEquals("Asha", saved.getName());
    }

    @Test
    void findById_whenMissing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.findById(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void findShipments_callsShipmentService() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Customer(1L, "Asha", "a@b.com", "999")));
        when(shipmentClient.getByCustomer(1L)).thenReturn(List.of(new ShipmentDto(5L, "CRR12345678", 1L, "Mysuru")));

        List<ShipmentDto> result = service.findShipments(1L);

        assertEquals(1, result.size());
        assertEquals("CRR12345678", result.get(0).trackingNumber());
    }

    @Test
    void update_changesFieldsAndSaves() {
        Customer existing = new Customer(1L, "Asha", "asha@mail.com", "111");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer result = service.update(1L, new Customer(null, "Asha K", "new@mail.com", "222"));

        assertEquals("Asha K", result.getName());
        assertEquals("new@mail.com", result.getEmail());
        assertEquals("222", result.getPhone());
        assertEquals(1L, result.getId());
    }

    @Test
    void update_whenMissing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.update(99L, new Customer(null, "A", "a@b.com", "1")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void delete_withoutShipments_deletesCustomer() {
        Customer c = new Customer(1L, "Asha", "a@b.com", "1");
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        when(shipmentClient.getByCustomer(1L)).thenReturn(List.of());

        service.delete(1L);

        verify(repository).delete(c);
    }

    @Test
    void delete_withShipments_throwsConflict_andKeepsCustomer() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Customer(1L, "Asha", "a@b.com", "1")));
        when(shipmentClient.getByCustomer(1L)).thenReturn(List.of(new ShipmentDto(5L, "CRR1", 1L, "Mysuru")));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.delete(1L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repository, never()).delete(any(Customer.class));
    }
}
