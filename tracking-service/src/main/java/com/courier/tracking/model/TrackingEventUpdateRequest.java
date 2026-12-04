package com.courier.tracking.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TrackingEventUpdateRequest(
        @NotBlank(message = "status is required")
        @Pattern(regexp = "CREATED|PICKED_UP|IN_TRANSIT|OUT_FOR_DELIVERY|DELIVERED",
                 message = "status must be CREATED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY or DELIVERED")
        String status,
        @NotBlank(message = "location is required") String location) {
}
