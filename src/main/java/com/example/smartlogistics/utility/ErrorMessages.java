package com.example.smartlogistics.utility;

public class ErrorMessages {
    public static final String ORS_NULL_RESPONSE =
            "OpenRouteService returned a null response.";

    public static final String ORS_NO_ROUTES =
            "OpenRouteService returned no routes.";

    public static final String ORS_INVALID_ROUTE_SUMMARY =
            "OpenRouteService returned an invalid route summary.";

    public static final String ORS_INCOMPLETE_SUMMARY =
            "OpenRouteService returned incomplete route summary data.";


    public static final String QUOTE_TOKEN_EXPIRED =
            "Quote token has expired";

    public static final String QUOTE_TOKEN_INVALID =
            "Quote token is invalid";

    public static final String INVALID_QUOTE_TOKEN_TYPE =
            "Token is not a valid shipment quote";

    public static final String QUOTE_TOKEN_MISSING_CLAIMS =
            "Quote token is missing required claims";

    public static final String QUOTE_TOKEN_INVALID_ID =
            "Quote token contains an invalid quote ID";

    public static final String QUOTE_TOKEN_INVALID_CUSTOMER_ID =
            "Quote token contains an invalid customer ID";

    public static final String QUOTE_TOKEN_INVALID_DATA =
            "Quote token contains invalid data";

    public static final String QUOTE_DOES_NOT_BELONG_TO_CUSTOMER =
            "This quote does not belong to the authenticated customer";

    public static final String USER_NOT_FOUND =
            "Customer not found";

    public static final String QUOTE_ALREADY_USED =
            "This quote has already been used to create a shipment";

    public static final String NO_AVAILABLE_AGENT=
            "No available delivery agent found";

    public static final String SHIPMENT_NOT_FOUND =
            "Shipment not found";

    public static final String SHIPMENT_NOT_PENDING =
            "Shipment is not in PENDING status and cannot be assigned";

    public static final String INVALID_SHIPMENT_STATUS_TRANSITION =
            "Cannot transition shipment status from %s to %s.";

    public static final String SHIPMENT_NOT_ASSIGNED_TO_AGENT =
            "You are not authorized to perform actions on this shipment.";

    public static final String DELIVERY_AGENT_NOT_FOUND =
            "Delivery agent not found.";

    public static final String SHIPMENT_NOT_ASSIGNED =
            "Shipment has not been assigned to a delivery agent.";

    public static final String EMAIL_ALREADY_EXISTS =
            "error.email.already.exists";


    public static final String INVALID_AGENT_APPROVAL_STATE =
            "Agent approval can only be changed from PENDING. Current status: %s";

    public static final String INVALID_EMAIL_OR_PASSWORD =
            "Invalid email or password";

}
