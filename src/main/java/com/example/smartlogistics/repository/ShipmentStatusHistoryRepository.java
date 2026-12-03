package com.example.smartlogistics.repository;

import com.example.smartlogistics.domain.ShipmentStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentStatusHistoryRepository extends
        JpaRepository<ShipmentStatusHistory,Long> {

    List<ShipmentStatusHistory>
    findAllByShipment_IdOrderByCreatedAtAscIdAsc(Long shipmentId);
}
