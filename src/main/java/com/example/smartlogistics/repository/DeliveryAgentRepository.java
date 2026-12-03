package com.example.smartlogistics.repository;

import com.example.smartlogistics.domain.DeliveryAgent;
import com.example.smartlogistics.dto.NearestAgentDTO;
import com.example.smartlogistics.enums.AgentApprovalStatus;
import com.example.smartlogistics.enums.AgentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent,Long> {
    Optional<DeliveryAgent> findByUserId(Long userId);

    Optional<DeliveryAgent> findByUserIdAndApprovalStatus(
            Long userId,
            AgentApprovalStatus approvalStatus
    );

    @Query(value = """
             SELECT
              da.id,
              da.current_latitude,
              da.current_longitude,
              ST_Distance_Sphere(
                  POINT(da.current_longitude, da.current_latitude),
                  POINT(:pickupLongitude, :pickupLatitude)
                   )AS distanceInMeters
              From delivery_agents da
              WHERE da.status = 'AVAILABLE'
              AND da.approval_status = 'APPROVED'
              AND da.current_latitude IS NOT NULL
              AND da.current_longitude IS NOT NULL
              AND da.last_location_updated_at > :freshAfter
              HAVING distanceInMeters <= :maxDistanceMeters
              ORDER BY distanceInMeters ASC
              LIMIT :limit
            """ ,
            nativeQuery = true)
    List<NearestAgentDTO> findNearestAvailableAgents(
            @Param("pickupLongitude") Double pickupLongitude,
            @Param("pickupLatitude") Double pickupLatitude,
            @Param("freshAfter") Instant freshAfter,
            @Param("maxDistanceMeters") Double maxDistanceMeters,
            @Param("limit") int limit);

    @Modifying
    @Query("update DeliveryAgent a set a.status = :to where a.id = :id and a.status = :from")
    int compareAndSetStatus(@Param("id") Long id,
                            @Param("from") AgentStatus from,
                            @Param("to") AgentStatus to);

    @Modifying
    @Query("""
        UPDATE DeliveryAgent a
        SET a.approvalStatus = :approvalStatus,
            a.status = :agentStatus
        WHERE a.id = :id
          AND a.approvalStatus = :expectedApprovalStatus
        """)
    int transitionApprovalStatus(
            @Param("id") Long id,
            @Param("expectedApprovalStatus") AgentApprovalStatus expectedApprovalStatus,
            @Param("approvalStatus") AgentApprovalStatus approvalStatus,
            @Param("agentStatus") AgentStatus agentStatus
    );
}
