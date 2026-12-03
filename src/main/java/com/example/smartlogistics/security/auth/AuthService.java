package com.example.smartlogistics.security.auth;

import com.example.smartlogistics.domain.DeliveryAgent;
import com.example.smartlogistics.domain.User;
import com.example.smartlogistics.dto.DeliveryAgentRegistrationResponse;
import com.example.smartlogistics.dto.RegistrationRequest;
import com.example.smartlogistics.dto.CustomerRegistrationResponse;
import com.example.smartlogistics.enums.AgentApprovalStatus;
import com.example.smartlogistics.enums.AgentStatus;
import com.example.smartlogistics.enums.Role;
import com.example.smartlogistics.exception.EmailAlreadyExistsException;
import com.example.smartlogistics.repository.DeliveryAgentRepository;
import com.example.smartlogistics.repository.UserRepository;
import com.example.smartlogistics.security.adapter.CustomUserDetails;
import com.example.smartlogistics.security.refreshtoken.CreatedRefreshToken;
import com.example.smartlogistics.security.refreshtoken.RefreshRequest;
import com.example.smartlogistics.security.refreshtoken.RefreshTokenService;
import com.example.smartlogistics.security.refreshtoken.RotatedRefreshToken;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;


@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final DeliveryAgentRepository deliveryAgentRepository;

    public LoginResponse login(LoginRequest request){
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.email(),
                                request.password()
                        ));
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();
        CreatedRefreshToken refreshToken = refreshTokenService.create(user);
        String accessToken = jwtService.generateToken(user,refreshToken.familyId(),1);
        return new LoginResponse(user.getEmail(), accessToken,refreshToken.rawToken());
    }

    public LoginResponse refresh(RefreshRequest request) {
        RotatedRefreshToken rotated = refreshTokenService.rotate(request.refreshToken());
        User user = rotated.user();
        String newAccessToken = jwtService.generateToken(user, rotated.familyId(),rotated.newVersion());
        return new LoginResponse(user.getEmail(), newAccessToken, rotated.rawToken());
    }

    public void logout(RefreshRequest request){
        refreshTokenService.revoke(request.refreshToken());
    }

    @Transactional
    public CustomerRegistrationResponse registerCustomer(RegistrationRequest request) {
        User savedUser = createUser(request ,Role.CUSTOMER);

        return new CustomerRegistrationResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }
    @Transactional
    public DeliveryAgentRegistrationResponse registerDeliveryAgent(RegistrationRequest request) {
        User savedUser = createUser(request ,Role.AGENT);

        DeliveryAgent agent = new DeliveryAgent();
        agent.setUser(savedUser);
        agent.setStatus(AgentStatus.INACTIVE);
        agent.setApprovalStatus(AgentApprovalStatus.PENDING);
        DeliveryAgent savedAgent = deliveryAgentRepository.save(agent);

        return new DeliveryAgentRegistrationResponse(
                savedUser.getId(),
                savedAgent.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedAgent.getApprovalStatus()
        );
    }

    private User createUser(RegistrationRequest request , Role role){
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(
                    ErrorMessages.EMAIL_ALREADY_EXISTS
            );
        }

        User user = new User();

        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setEnabled(true);

        return userRepository.save(user);

    }
}
