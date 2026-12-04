package com.courier.shipment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateShipmentRequest(
        @NotNull(message = "customerId is required") Long customerId,
        @NotBlank(message = "destination is required") String destination) {
}
