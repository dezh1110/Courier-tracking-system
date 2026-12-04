package com.courier.customer.service;

import com.courier.customer.client.ShipmentClient;
import com.courier.customer.client.ShipmentDto;
import com.courier.customer.model.Customer;
import com.courier.customer.repository.CustomerRepository;
import feign.FeignException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final ShipmentClient shipmentClient;

    public CustomerService(CustomerRepository repository, ShipmentClient shipmentClient) {
        this.repository = repository;
        this.shipmentClient = shipmentClient;
    }

    public Customer create(Customer customer) {
        customer.setId(null);
        return repository.save(customer);
    }

    public List<Customer> findAll() {
        return repository.findAll();
    }

    public Customer findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + id + " not found"));
    }

    public Customer update(Long id, Customer updated) {
        Customer existing = findById(id);
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        return repository.save(existing);
    }

    /** Refuses to delete a customer who still has shipments (asks shipment-service). */
    public void delete(Long id) {
        Customer customer = findById(id);
        List<ShipmentDto> shipments;
        try {
            shipments = shipmentClient.getByCustomer(id);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Shipment service unavailable, cannot verify customer has no shipments");
        }
        if (!shipments.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Customer has " + shipments.size() + " shipment(s). Delete them first.");
        }
        repository.delete(customer);
    }

    /** Inter-service call: ask shipment-service for this customer's shipments. */
    public List<ShipmentDto> findShipments(Long customerId) {
        findById(customerId);
        try {
            return shipmentClient.getByCustomer(customerId);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Shipment service unavailable");
        }
    }
}
