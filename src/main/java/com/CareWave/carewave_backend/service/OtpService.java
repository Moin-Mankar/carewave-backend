package com.CareWave.carewave_backend.service;

import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private final ConcurrentHashMap<String, OtpRecord> otpCache = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    @Getter
    @Setter
    public static class OtpRecord {
        private String otp;
        private LocalDateTime createdAt;
        private LocalDateTime lastSentAt;
        private int attempts;

        public OtpRecord(String otp, LocalDateTime createdAt, LocalDateTime lastSentAt, int attempts) {
            this.otp = otp;
            this.createdAt = createdAt;
            this.lastSentAt = lastSentAt;
            this.attempts = attempts;
        }
    }

    public String generateAndStoreOtp(String email) {
        LocalDateTime now = LocalDateTime.now();
        OtpRecord existingRecord = otpCache.get(email);

        if (existingRecord != null) {
            long secondsSinceLastSent = ChronoUnit.SECONDS.between(existingRecord.getLastSentAt(), now);
            if (secondsSinceLastSent < 30) {
                log.info("[OTP] Cooldown Active");
                throw new IllegalStateException("COOLDOWN_ACTIVE");
            }
        }

        // Generate 6 digit numeric code
        String otp = String.format("%06d", random.nextInt(1000000));
        log.info("[OTP] Generated");

        OtpRecord newRecord = new OtpRecord(otp, now, now, 0);
        otpCache.put(email, newRecord);
        log.info("[OTP] Sent");

        return otp;
    }

    public VerificationResult verifyOtp(String email, String code) {
        OtpRecord record = otpCache.get(email);

        if (record == null) {
            log.info("[OTP] Verification Failed");
            return VerificationResult.invalid();
        }

        LocalDateTime now = LocalDateTime.now();

        // Check if exceeded max attempts (3)
        if (record.getAttempts() >= 3) {
            log.info("[OTP] Too Many Attempts");
            otpCache.remove(email); // Invalidate immediately
            return VerificationResult.tooManyAttempts();
        }

        // Check expiry (5 minutes)
        long minutesSinceCreated = ChronoUnit.MINUTES.between(record.getCreatedAt(), now);
        if (minutesSinceCreated >= 5) {
            log.info("[OTP] Expired");
            otpCache.remove(email); // Invalidate immediately
            return VerificationResult.expired();
        }

        // Check code
        if (!record.getOtp().equals(code)) {
            record.setAttempts(record.getAttempts() + 1);
            log.info("[OTP] Verification Failed");

            // Check if we hit the limit after this attempt
            if (record.getAttempts() >= 3) {
                log.info("[OTP] Too Many Attempts");
                otpCache.remove(email);
                return VerificationResult.tooManyAttempts();
            }
            return VerificationResult.invalid();
        }

        // Valid OTP
        log.info("[OTP] Verification Success");
        otpCache.remove(email); // Consume/invalidate on successful validation
        return VerificationResult.success();
    }

    // Direct access to cache (useful for testing or manual eviction)
    public void setOtpForTesting(String email, OtpRecord record) {
        otpCache.put(email, record);
    }

    public void clearOtpForTesting(String email) {
        otpCache.remove(email);
    }

    @Getter
    public static class VerificationResult {
        private final boolean verified;
        private final String reason;

        private VerificationResult(boolean verified, String reason) {
            this.verified = verified;
            this.reason = reason;
        }

        public static VerificationResult success() {
            return new VerificationResult(true, null);
        }

        public static VerificationResult invalid() {
            return new VerificationResult(false, "INVALID_OTP");
        }

        public static VerificationResult expired() {
            return new VerificationResult(false, "OTP_EXPIRED");
        }

        public static VerificationResult tooManyAttempts() {
            return new VerificationResult(false, "TOO_MANY_ATTEMPTS");
        }
    }
}
