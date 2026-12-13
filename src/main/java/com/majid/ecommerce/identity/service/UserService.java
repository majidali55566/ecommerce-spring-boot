package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.common.exceptions.DuplicateResourceException;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.identity.api.RoleType;
import com.majid.ecommerce.identity.dto.OtpType;
import com.majid.ecommerce.identity.dto.*;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.identity.entity.Role;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.mapper.UserMapper;
import com.majid.ecommerce.identity.repository.RoleRepository;
import com.majid.ecommerce.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
    private final RoleRepository roleRepository;
    private final JwtService jwtService;

    @Transactional
    public UserDto registerUser(RegisterUserRequest request) {

        Optional<User> existingUser = userRepository.findUserByEmail(request.email());
        User userToSave;
        if (existingUser.isPresent()) {
            User existing=existingUser.get();
            if(Boolean.TRUE.equals(existing.getIsVerified())){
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
            userToSave.setIsVerified(false);
            Role role= roleRepository.findByRoleName(RoleType.ROLE_CUSTOMER.name()).orElseThrow(()->
                    new ResourceNotFoundException("Role Name not found"));
            userToSave.getRoles().add(role);
        }

       User savedUser=userRepository.save(userToSave);
        otpService.createAndSend(savedUser.getUserId(), OtpType.EMAIL_VERIFICATION);
        return userMapper.toDto(savedUser);
    }

    public UserDto verifyUserEmail(VerifyEmailRequest request){
        var existingUser=userRepository.findUserByEmail(request.email())
                .orElseThrow(()->
                new ResourceNotFoundException("Email is not registered Please register again"));

        if(existingUser.getIsVerified())
          throw new DuplicateResourceException("Email is already registered");

        otpService.verifyOtp(existingUser.getUserId(),OtpType.EMAIL_VERIFICATION,request.otp());
        existingUser.setIsVerified(true);
        userRepository.save(existingUser);
        return userMapper.toDto(existingUser);
    }

    public void resendOtp(ResendTokenRequest request){
        var existingUser=userRepository.findUserByEmail(request.email())
                .orElseThrow(()->
                new ResourceNotFoundException("Email is not registered Please register again"));

        if(existingUser.getIsVerified())
            throw new DuplicateResourceException("Email is already registered");

        otpService.createAndSend(existingUser.getUserId(),OtpType.EMAIL_VERIFICATION);
    }


    public String refreshAccessToken(String refreshToken){
        Long userId = jwtService.validateRefreshTokenAndGetUserId(refreshToken);

        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        CustomUserPrincipal principal=CustomUserPrincipal.from(user);
        return jwtService.generateAccessToken(principal);
    }

}
