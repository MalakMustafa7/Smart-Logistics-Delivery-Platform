package com.example.smartlogistics.repository;

import com.example.smartlogistics.domain.Shipment;
import com.example.smartlogistics.enums.ShipmentStatus;
import jdk.jfr.Registered;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment,Long> {
    boolean existsByQuoteId(UUID quoteId);

    boolean existsById(Long id);

    @Query("""
    SELECT s.id
    FROM Shipment s
    WHERE s.status = :status
    ORDER BY s.createdAt ASC
    """)
    List<Long> findShipmentIdsByStatus(
            @Param("status") ShipmentStatus status,
            Pageable pageable
    );

    Page<Shipment> findAllByDeliveryAgent_Id(
            Long deliveryAgentId,
            Pageable pageable
    );

    Optional<Shipment> findByIdAndDeliveryAgent_Id(
            Long shipmentId,
            Long deliveryAgentId
    );
    Page<Shipment> findAllByCustomer_Id(
            Long customerId,
            Pageable pageable
    );

    Optional<Shipment> findByIdAndCustomer_Id(
            Long shipmentId,
            Long customerId
    );
}
