package com.example.smartlogistics.mapper;

import com.example.smartlogistics.domain.Shipment;
import com.example.smartlogistics.dto.ShipmentResponse;
import com.example.smartlogistics.dto.ValidatedQuoteData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Mapper(componentModel = "spring",
        uses = AddressMapper.class)
public interface ShipmentMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "deliveryAgent", ignore = true)
    @Mapping(target = "status", ignore = true)

    @Mapping(target = "pickupAddress", source = "pickupAddress")
    @Mapping(target = "deliveryAddress", source = "dropoffAddress")
    @Mapping(target = "ratePerKmUsed", ignore = true)

    @Mapping(
            target = "distanceKm",
            source = "distanceInMeters",
            qualifiedByName = "toKilometers"
    )

    Shipment toEntity(ValidatedQuoteData data);



    @Mapping(target = "dropoffAddress", source = "shipment.deliveryAddress")
    @Mapping(target = "shipmentId" , source = "shipment.id")
    ShipmentResponse toResponse(Shipment shipment);



    @Named("toKilometers")
    default BigDecimal toKilometers(BigDecimal distanceInMeters) {
        return distanceInMeters.divide(
                BigDecimal.valueOf(1000),
                3,
                RoundingMode.HALF_UP
        );
    }

}
