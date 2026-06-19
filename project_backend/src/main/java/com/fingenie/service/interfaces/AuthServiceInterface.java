package com.fingenie.service.interfaces;

import com.fingenie.dto.AuthRequest;
import com.fingenie.dto.AuthResponse;
import com.fingenie.dto.OtpVerifyRequest;
import com.fingenie.dto.RegisterRequest;

public interface AuthServiceInterface {
    AuthResponse register(RegisterRequest request);
    String login(AuthRequest request);
    AuthResponse verifyOtp(OtpVerifyRequest request);
}
