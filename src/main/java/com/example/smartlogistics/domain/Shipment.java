package com.example.smartlogistics.domain;

import com.example.smartlogistics.enums.ShipmentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Setter
@Getter
@NoArgsConstructor
@Table(name = "shipments")
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id",nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_agent_id")
    private DeliveryAgent deliveryAgent;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "governorate", column = @Column(name = "pickup_governorate")),
            @AttributeOverride(name = "city",        column = @Column(name = "pickup_city")),
            @AttributeOverride(name = "street",      column = @Column(name = "pickup_street")),
            @AttributeOverride(name = "latitude",    column = @Column(name = "pickup_latitude")),
            @AttributeOverride(name = "longitude",   column = @Column(name = "pickup_longitude"))
    })
    private AddressSnapshot pickupAddress;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "governorate", column = @Column(name = "delivery_governorate")),
            @AttributeOverride(name = "city",        column = @Column(name = "delivery_city")),
            @AttributeOverride(name = "street",      column = @Column(name = "delivery_street")),
            @AttributeOverride(name = "latitude",    column = @Column(name = "delivery_latitude")),
            @AttributeOverride(name = "longitude",   column = @Column(name = "delivery_longitude"))
    })
    private AddressSnapshot deliveryAddress;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 8, scale = 3)
    private BigDecimal weight;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus status;

    @Column(name = "distance_km", nullable = false, precision = 8, scale = 3)
    private BigDecimal distanceKm;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "rate_per_km_used", nullable = false, precision = 8, scale = 2)
    private BigDecimal ratePerKmUsed;

    @Column(name = "quote_id", nullable = false, unique = true, updatable = false)
    private UUID quoteId;

    @Column(nullable = false, length = 3)
    private String currency;

    @Version
    @Column(nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

}