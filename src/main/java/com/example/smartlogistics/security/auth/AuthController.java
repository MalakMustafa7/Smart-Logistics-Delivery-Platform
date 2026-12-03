package com.example.smartlogistics.security.auth;

import com.example.smartlogistics.dto.DeliveryAgentRegistrationResponse;
import com.example.smartlogistics.dto.RegistrationRequest;
import com.example.smartlogistics.dto.CustomerRegistrationResponse;
import com.example.smartlogistics.security.refreshtoken.RefreshRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshRequest request){
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register/customer")
    public ResponseEntity<CustomerRegistrationResponse> registerCustomer(
            @Valid @RequestBody RegistrationRequest request) {

        CustomerRegistrationResponse response =
                authService.registerCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/register/delivery-agent")
    public ResponseEntity<DeliveryAgentRegistrationResponse> registerDeliveryAgent(
            @Valid @RequestBody RegistrationRequest request) {

        DeliveryAgentRegistrationResponse response =
                authService.registerDeliveryAgent(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}