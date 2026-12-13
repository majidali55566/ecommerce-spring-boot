package com.majid.ecommerce.identity.event;

import com.majid.ecommerce.identity.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor

public class OtpEventListener {
    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOtpEmail(OtpEmailEvent otpEmailEvent){
        emailService.sendOtp(otpEmailEvent.email(),otpEmailEvent.otp(),otpEmailEvent.otpType());
    }
}
