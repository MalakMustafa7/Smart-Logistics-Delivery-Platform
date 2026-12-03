package com.example.smartlogistics.service;
import com.example.smartlogistics.domain.Shipment;
import com.example.smartlogistics.domain.User;
import com.example.smartlogistics.dto.*;
import com.example.smartlogistics.enums.ShipmentStatus;
import com.example.smartlogistics.exception.QuoteAlreadyUsedException;
import com.example.smartlogistics.exception.QuoteOwnershipException;
import com.example.smartlogistics.exception.UserNotFoundException;
import com.example.smartlogistics.mapper.ShipmentMapper;
import com.example.smartlogistics.repository.ShipmentRepository;
import com.example.smartlogistics.repository.UserRepository;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShipmentService {
    private final QuoteTokenValidator quoteTokenValidator;
    private final ShipmentMapper shipmentMapper;
    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;



    @Transactional
    public ShipmentResponse createShipment(ShipmentRequest shipmentRequest, Long authenticatedCustomerId) {

        ValidatedQuoteData data =
                quoteTokenValidator.validate(shipmentRequest.quoteToken());

        validateQuoteOwnership(data.customerId(), authenticatedCustomerId);

        validateQuoteNotUsed(data.quoteId());

        User customer = userRepository.findById(authenticatedCustomerId)
                .orElseThrow(() -> new UserNotFoundException(ErrorMessages.USER_NOT_FOUND));

        Shipment shipment = shipmentMapper.toEntity(data);


        shipment.setCustomer(customer);
        shipment.setStatus(ShipmentStatus.PENDING);
        shipment.setRatePerKmUsed(data.ratePerKm());
        shipment.setCurrency(data.currency());

        Shipment savedShipment = shipmentRepository.save(shipment);

        applicationEventPublisher.publishEvent(
                new ShipmentCreatedEvent(savedShipment.getId()));


        return shipmentMapper.toResponse(savedShipment);
    }

    private void validateQuoteOwnership(Long quoteCustomerId, Long authenticatedCustomerId) {
        if (!Objects.equals(quoteCustomerId, authenticatedCustomerId)) {
            throw new QuoteOwnershipException(ErrorMessages.QUOTE_DOES_NOT_BELONG_TO_CUSTOMER);
        }
    }

    private void validateQuoteNotUsed(UUID quoteId) {
        if (shipmentRepository.existsByQuoteId(quoteId)) {
            throw new QuoteAlreadyUsedException(
                    ErrorMessages.QUOTE_ALREADY_USED
            );
        }
    }




}
