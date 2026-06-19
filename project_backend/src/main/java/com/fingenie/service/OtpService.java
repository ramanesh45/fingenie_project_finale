package com.fingenie.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static final Logger logger = LoggerFactory.getLogger(OtpService.class);
    private static final int OTP_LENGTH = 6;
    private static final long OTP_VALIDITY_MS = 5 * 60 * 1000; // 5 minutes

    private final ConcurrentHashMap<String, OtpEntry> otpStore = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public String generateOtp(String username) {
        String otp = generateRandomOtp();
        otpStore.put(username, new OtpEntry(otp, System.currentTimeMillis()));
        logger.info("OTP generated for user: {}", username);
        return otp;
    }

    public boolean validateOtp(String username, String otp) {
        OtpEntry entry = otpStore.get(username);
        if (entry == null) {
            logger.warn("No OTP found for user: {}", username);
            return false;
        }

        if (System.currentTimeMillis() - entry.createdAt > OTP_VALIDITY_MS) {
            otpStore.remove(username);
            logger.warn("OTP expired for user: {}", username);
            return false;
        }

        if (!entry.otp.equals(otp)) {
            logger.warn("Invalid OTP for user: {}", username);
            return false;
        }

        otpStore.remove(username);
        logger.info("OTP validated successfully for user: {}", username);
        return true;
    }

    private String generateRandomOtp() {
        int bound = (int) Math.pow(10, OTP_LENGTH);
        int number = random.nextInt(bound);
        return String.format("%0" + OTP_LENGTH + "d", number);
    }

    private static class OtpEntry {
        final String otp;
        final long createdAt;

        OtpEntry(String otp, long createdAt) {
            this.otp = otp;
            this.createdAt = createdAt;
        }
    }
}
