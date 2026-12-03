package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.common.exceptions.InvalidOtpException;
import com.majid.ecommerce.common.exceptions.TooManyRequestsException;
import com.majid.ecommerce.identity.OtpType;
import com.majid.ecommerce.identity.entity.OtpToken;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.event.OtpEmailEvent;
import com.majid.ecommerce.identity.repository.OtpTokenRepository;
import com.majid.ecommerce.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 5;

    private final OtpTokenRepository otpTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void createAndSend(User user, OtpType otpType) {

        String rawOtp = String.format("%06d", RANDOM.nextInt(1_000_000));
        createOtp(user, otpType, rawOtp);

        eventPublisher.publishEvent(new OtpEmailEvent(
                user.getEmail(), rawOtp, otpType
        ));
    }

    @Transactional
    public void createOtp(User user, OtpType otpType, String rawOtp) {

        otpTokenRepository.invalidateAllActive(user.getUserId(), otpType);

//        Optional<OtpToken> otpToken = otpTokenRepository.findUserUsedLockedTokenBytype(user.getUserId(), otpType);
//
//        if (otpToken.isPresent() && otpToken.get()
//                .getLockedUntil().isBefore(OffsetDateTime.now())) {
//             throw new TooManyRequestsException("Too many requests");
//        }

        OtpToken otpTokenToSave = new OtpToken();
        otpTokenToSave.setUser(user);
        otpTokenToSave.setTokenType(otpType);
        otpTokenToSave.setOtpCode(passwordEncoder.encode(rawOtp));
        otpTokenToSave.setExpiresAt(OffsetDateTime.now().plusMinutes(15));
        otpTokenRepository.save(otpTokenToSave);
    }

    @Transactional(noRollbackFor = InvalidOtpException.class)
    public void verify(User user, OtpType otpType, String submittedOtp) {
        OtpToken otpToken = otpTokenRepository.findUserLastestTokenByType(user.getUserId(), otpType)
                .orElseThrow(() -> new InvalidOtpException("Invalid or expired otp"));
        log.info("otp db ::", otpToken);
        if (otpToken.getLockedUntil() != null
                && otpToken.getLockedUntil().isAfter(OffsetDateTime.now())) {
            throw new TooManyRequestsException("Too many requests");
        }


        if (otpToken.getExpiresAt().isBefore(OffsetDateTime.now()) ||
                otpToken.getAttempts() >= MAX_ATTEMPTS) {
            throw new InvalidOtpException("Invalid or expired otp");
        }



        if (!passwordEncoder.matches(submittedOtp, otpToken.getOtpCode())) {
            if (otpToken.getAttempts() == 4) {
                otpToken.setLockedUntil(OffsetDateTime.now().plusMinutes(2));
                otpToken.setUsedAt(OffsetDateTime.now());
                otpToken.setAttempts(otpToken.getAttempts() + 1);
                throw new InvalidOtpException("Invalid or expired otp : locked");
            }
            otpToken.setAttempts(otpToken.getAttempts() + 1);
            throw new InvalidOtpException("Invalid or expired otp");
        }


        otpToken.setUsedAt(OffsetDateTime.now());
        user.setIsVarified(true);
    }

}
