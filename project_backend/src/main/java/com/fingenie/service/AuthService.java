package com.fingenie.service;

import com.fingenie.service.interfaces.AuthServiceInterface;
import com.fingenie.dto.AuthRequest;
import com.fingenie.dto.AuthResponse;
import com.fingenie.dto.OtpVerifyRequest;
import com.fingenie.dto.RegisterRequest;
import com.fingenie.entity.Account;
import com.fingenie.entity.User;
import com.fingenie.exception.BadRequestException;
import com.fingenie.repository.AccountRepository;
import com.fingenie.repository.UserRepository;
import com.fingenie.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService implements AuthServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private OtpService otpService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        logger.info("Registering new user: {}", request.getUsername());
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setRole(User.Role.CUSTOMER);
        userRepository.save(user);

        Account account = new Account();
        account.setUser(user);
        account.setAccountNumber("ACC" + System.currentTimeMillis());
        account.setAccountType(Account.AccountType.SAVINGS);
        accountRepository.save(account);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(userDetails);
        logger.info("User registered successfully: {}", user.getUsername());
        return new AuthResponse(token, user.getUsername(), user.getRole().name(), user.getId());
    }

    @Override
    public String login(AuthRequest request) {
        logger.info("Login attempt for user: {}", request.getUsername());

        if (!userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is incorrect");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (Exception e) {
            logger.error("Login failed for user: {} - bad credentials", request.getUsername());
            throw new BadRequestException("Password is incorrect");
        }

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Username is incorrect"));

        String otp = otpService.generateOtp(user.getUsername());
        logger.info("Login credentials verified for user: {}", user.getUsername());
        return otp;
    }

    @Override
    public AuthResponse verifyOtp(OtpVerifyRequest request) {
        logger.info("OTP verification attempt for user: {}", request.getUsername());
        if (!otpService.validateOtp(request.getUsername(), request.getOtp())) {
            throw new BadRequestException("Invalid or expired OTP");
        }

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("User not found"));
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(userDetails);
        logger.info("OTP verified and login completed for user: {}", user.getUsername());
        return new AuthResponse(token, user.getUsername(), user.getRole().name(), user.getId());
    }
}
