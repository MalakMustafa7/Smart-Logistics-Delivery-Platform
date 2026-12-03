package com.example.smartlogistics.security.session;

import com.example.smartlogistics.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Setter
@Getter
@Table(name = "user_session")
public class UserSession {
    @Id
    private UUID id;

    @Column(name = "current_access_token_version", nullable = false)
    private Long CurrentAccessTokenVersion;

    @Column(nullable = false)
    private boolean revoked;

    private Instant createdAt;

    private Instant expiredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id" , nullable = false)
    private User user;

}
