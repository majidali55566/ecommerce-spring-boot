package com.majid.ecommerce.identity.entity;

import com.majid.ecommerce.identity.OtpType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;

import java.time.OffsetDateTime;

@Entity
@Table(name = "otp_tokens")
@Getter
@Setter
@ToString(exclude = "user")
public class OtpToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long tokenId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @Column(name = "otp_code", nullable = false, length = 256)
    private String otpCode;

    @NotNull
    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;


    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "token_type", nullable = false)
    private OtpType tokenType;

    @Column(name = "used_at")
    private OffsetDateTime usedAt;

    @Column(nullable = false)
    private int attempts = 0;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false,updatable = false)
    private OffsetDateTime createdAt=OffsetDateTime.now();

    @Column(name = "locked_until")
    private OffsetDateTime lockedUntil;

}
