package com.courier.shipment.dto;

import com.courier.shipment.model.Shipment;
import java.util.List;

/** Aggregated view: data from shipment-service + customer-service + tracking-service. */
public record ShipmentDetailsResponse(Shipment shipment, CustomerDto customer, List<TrackingEventDto> events) {
}
