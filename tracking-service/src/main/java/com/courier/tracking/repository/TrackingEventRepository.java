package com.courier.tracking.repository;

import com.courier.tracking.model.TrackingEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackingEventRepository extends JpaRepository<TrackingEvent, Long> {
    List<TrackingEvent> findByTrackingNumberOrderByIdAsc(String trackingNumber);

    void deleteByTrackingNumber(String trackingNumber);
}
