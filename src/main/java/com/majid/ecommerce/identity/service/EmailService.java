package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.identity.dto.OtpType;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;




    public void sendOtp(String to, String otp, OtpType type){
        SimpleMailMessage message=new SimpleMailMessage();
        message.setFrom("noreply@commerce.local");
        message.setTo(to);
        message.setSubject(
                type == OtpType.EMAIL_VERIFICATION
                        ? "Verify your email"
                        : "Reset your password"
        );
        message.setText("Your OTP is: " + otp);

        mailSender.send(message);
    }

}
