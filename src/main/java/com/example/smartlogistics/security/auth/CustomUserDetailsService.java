package com.example.smartlogistics.security.auth;

import com.example.smartlogistics.domain.User;
import com.example.smartlogistics.exception.EmailAlreadyExistsException;
import com.example.smartlogistics.exception.UserNotFoundException;
import com.example.smartlogistics.repository.UserRepository;
import com.example.smartlogistics.security.adapter.CustomUserDetails;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UserNotFoundException(
                        ErrorMessages.INVALID_EMAIL_OR_PASSWORD
                ));
        return new CustomUserDetails(user);
    }
}
