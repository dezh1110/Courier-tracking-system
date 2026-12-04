package com.courier.shipment.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateShipmentRequest(@NotBlank(message = "destination is required") String destination) {
}
