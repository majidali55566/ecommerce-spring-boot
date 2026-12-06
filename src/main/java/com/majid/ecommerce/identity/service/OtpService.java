package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.common.exceptions.InvalidOtpException;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.common.exceptions.TooManyRequestsException;
import com.majid.ecommerce.identity.dto.OtpType;
import com.majid.ecommerce.identity.entity.OtpToken;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.event.OtpEmailEvent;
import com.majid.ecommerce.identity.repository.OtpTokenRepository;
import com.majid.ecommerce.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OtpService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 5;

    private final OtpTokenRepository otpTokenRepository;
    private final OtpHasher otpHasher;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;

    @Transactional
    public void createAndSend(Long userId, OtpType otpType) {
       User user= userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found"));

        String rawOtp = String.format("%06d", RANDOM.nextInt(1_000_000));
        createOtp(userId, otpType, rawOtp);

        eventPublisher.publishEvent(new OtpEmailEvent(
                user.getEmail(), rawOtp, otpType
        ));
    }

    @Transactional
    public void createOtp(Long  userId, OtpType otpType, String rawOtp) {

        Optional<OtpToken> latestOtp = otpTokenRepository
                .findUserLastestTokenByType(userId, otpType);

        if(latestOtp.isPresent()){
            OtpToken last=latestOtp.get();
            OffsetDateTime now=OffsetDateTime.now();
            if(last.getLockedUntil() !=null && last.getLockedUntil().isAfter(now)){
                throw new TooManyRequestsException("Too many requests");
            }
            if(last.getCreatedAt() !=null && last.getCreatedAt().isAfter(now.minusSeconds(60))) {
                throw new TooManyRequestsException("Please wait requesting an other code");
            }
        }
        otpTokenRepository.invalidateActiveOtps(userId, otpType, OffsetDateTime.now());

        OtpToken otpTokenToSave = new OtpToken();
        otpTokenToSave.setUser(userRepository.getReferenceById(userId));
        otpTokenToSave.setTokenType(otpType);
        otpTokenToSave.setOtpCode(otpHasher.hash(userId,otpType.name(),rawOtp));
        otpTokenToSave.setExpiresAt(OffsetDateTime.now().plusMinutes(15));
        otpTokenRepository.save(otpTokenToSave);
    }

    @Transactional(noRollbackFor = InvalidOtpException.class)
    public void verifyOtp(Long userId,OtpType otpType, String submittedOtp) {
        OffsetDateTime now=OffsetDateTime.now();
        OtpToken otpToken = otpTokenRepository.findUserLastestTokenByType(userId, otpType)
                .orElseThrow(() -> new InvalidOtpException("Invalid or expired otp"));

        if (otpToken.getLockedUntil() != null
                && otpToken.getLockedUntil().isAfter(now)) {
            throw new TooManyRequestsException("Too many requests");
        }

        if (otpToken.getUsedAt() != null
                || otpToken.getExpiresAt().isBefore(now)
                || otpToken.getAttempts() >= MAX_ATTEMPTS) {
            throw new InvalidOtpException("Invalid or expired otp");
        }


        if (!otpHasher.matches(userId,otpType.name(),submittedOtp,otpToken.getOtpCode())) {
            otpToken.setAttempts(otpToken.getAttempts()+1);
            if (otpToken.getAttempts() >= MAX_ATTEMPTS ){
                otpToken.setLockedUntil(now.plusMinutes(15));
                otpToken.setUsedAt(now);
            }
            throw new InvalidOtpException("Invalid or expired otp");
        }
          otpToken.setUsedAt(OffsetDateTime.now());
    }

}
