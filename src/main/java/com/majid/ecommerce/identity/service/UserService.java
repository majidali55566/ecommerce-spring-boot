package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.common.exceptions.DuplicateResourceException;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.common.services.EmailService;
import com.majid.ecommerce.identity.OtpType;
import com.majid.ecommerce.identity.dto.RegisterUserRequest;
import com.majid.ecommerce.identity.dto.ResendTokenRequest;
import com.majid.ecommerce.identity.dto.UserDto;
import com.majid.ecommerce.identity.dto.VerifyEmailRequest;
import com.majid.ecommerce.identity.entity.OtpToken;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.mapper.UserMapper;
import com.majid.ecommerce.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final OtpService otpService;

    @Transactional
    public UserDto registerUser(RegisterUserRequest request) {

        Optional<User> existingOpt = userRepository.findUserByEmail(request.email());
        User userToSave;
        if (existingOpt.isPresent()) {
            User existing=existingOpt.get();
            if(Boolean.TRUE.equals(existing.getIsVarified())){
                throw new DuplicateResourceException("Email is already registered");
            }
            userToSave=existing;
            userToSave.setFirstName(request.firstName());
            userToSave.setPassword(passwordEncoder.encode(request.password()));
            userToSave.setPhoneNumber(request.phoneNumber());
        }else {
            userToSave=userMapper.toEntity(request);
            userToSave.setEmail(request.email());
            userToSave.setPhoneNumber(request.phoneNumber());
            userToSave.setFirstName(request.firstName());
            userToSave.setPassword(passwordEncoder.encode(request.password()));
            userToSave.setIsVarified(false);
        }

       User savedUser=userRepository.save(userToSave);

        otpService.createAndSend(savedUser, OtpType.EMAIL_VERIFICATION);
        return userMapper.toDto(savedUser);
    }

    public UserDto verifyUserEmail(VerifyEmailRequest request){
        var existingUser=userRepository.findUserByEmail(request.email()).orElseThrow(()->
                new ResourceNotFoundException("Email is not registered Please register again"));

        if(existingUser.getIsVarified())
          throw new DuplicateResourceException("Email is already registered");

        otpService.verify(existingUser,OtpType.EMAIL_VERIFICATION,request.otp());
        return userMapper.toDto(existingUser);
    }

    public void ressendOtp(ResendTokenRequest request){
        var existingUser=userRepository.findUserByEmail(request.email()).orElseThrow(()->
                new ResourceNotFoundException("Email is not registered Please register again"));

        if(existingUser.getIsVarified())
            throw new DuplicateResourceException("Email is already registered");

        otpService.createAndSend(existingUser,OtpType.EMAIL_VERIFICATION);
    }
}
