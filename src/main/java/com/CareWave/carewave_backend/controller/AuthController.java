package com.CareWave.carewave_backend.controller;


import com.CareWave.carewave_backend.dto.AuthResponse;
import com.CareWave.carewave_backend.dto.LoginRequest;
import com.CareWave.carewave_backend.dto.RegisterRequest;
import com.CareWave.carewave_backend.dto.RegisterResponse;
import com.CareWave.carewave_backend.dto.MobileRegisterRequest;
import com.CareWave.carewave_backend.dto.MobileLoginRequest;
import com.CareWave.carewave_backend.dto.MobileAuthResponse;
import com.CareWave.carewave_backend.entity.User;
import com.CareWave.carewave_backend.repository.UserRepository;
import com.CareWave.carewave_backend.security.SecurityUtils;
import com.CareWave.carewave_backend.service.AuthService;
import com.CareWave.carewave_backend.service.JwtService;
import com.CareWave.carewave_backend.service.EmailService;
import com.CareWave.carewave_backend.service.OtpService;
import com.CareWave.carewave_backend.exception.UserNotFoundException;
import com.CareWave.carewave_backend.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;



@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager
            authenticationManager;

    private final JwtService jwtService;

    private final AuthService authService;

    private final UserRepository userRepository;

    private final SecurityUtils securityUtils;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final OtpService otpService;



    @PostMapping("/check-user")
    public ResponseEntity<?> checkUser(
            @RequestBody java.util.Map<String, String> request
    ) {

        String phoneNumber = request.get("phoneNumber");

        System.out.println("CHECK USER HIT: " + phoneNumber);

        java.util.Optional<User> userOpt =
                authService.findUserByContactNumber(phoneNumber);

        java.util.Map<String, Object> response = new java.util.HashMap<>();

        if (userOpt.isPresent()) {
            response.put("exists", true);
            response.put("email", userOpt.get().getEmail());
        } else {
            response.put("exists", false);
        }

        return ResponseEntity.ok(response);
    }


    @PostMapping("/mobile-register")
    public ResponseEntity<?> mobileRegister(
            @RequestBody MobileRegisterRequest request
    ) {

        if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "First name is required"));
        }

        if (request.getContactNumber() == null || request.getContactNumber().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Contact number is required"));
        }

        if (request.getBloodGroup() == null || request.getBloodGroup().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Blood group is required"));
        }

        if (request.getGender() == null || request.getGender().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Gender is required"));
        }

        User user = new User();
        System.out.println("REGISTER REQUEST FCM TOKEN: " + request.getFcmToken());

        user.setFirstName(request.getFirstName().trim());
        user.setContactNumber(request.getContactNumber().trim());
        user.setFcmToken(request.getFcmToken());
        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            user.setEmail(request.getEmail().trim());
        }


        try {
            String normalizedBloodGroup = request.getBloodGroup()
                    .trim()
                    .replace("+", "_POSITIVE")
                    .replace("-", "_NEGATIVE")
                    .toUpperCase();

            user.setBloodGroup(
                    com.CareWave.carewave_backend.enums.BloodGroup.valueOf(normalizedBloodGroup)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid blood group value"));
        }

        try {
            user.setGender(
                    com.CareWave.carewave_backend.enums.Gender.valueOf(
                            request.getGender().trim().toUpperCase()
                    )
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid gender value"));
        }

        User savedUser = authService.registerMobileUser(user);

        String token =
                jwtService.generateToken(savedUser.getContactNumber());

        MobileAuthResponse response =
                new MobileAuthResponse();

        response.setToken(token);
        response.setUserId(savedUser.getUserId());
        response.setFirstName(savedUser.getFirstName());
        response.setContactNumber(savedUser.getContactNumber());

        return ResponseEntity.ok(response);
    }


    @PostMapping("/mobile-login")
    public ResponseEntity<?> mobileLogin(
            @RequestBody MobileLoginRequest request
    ) {

        System.out.println("EMERGENCY CONTROLLER HIT");
        try {

            System.out.println("STEP 1 - Mobile login hit");

            System.out.println("LOGIN REQUEST FCM TOKEN: " + request.getFcmToken());

            User user = authService.findUserByContactNumber(
                    request.getContactNumber()
            ).orElseThrow(() ->
                    new UserNotFoundException("User not found")
            );

            if (request.getFcmToken() != null
                    && !request.getFcmToken().isBlank()) {

                user.setFcmToken(request.getFcmToken());

                authService.save(user);

                System.out.println("STEP 2A - FCM token updated");
            }

            System.out.println("STEP 2 - User found: " + user.getFirstName());

            String token =
                    jwtService.generateToken(user.getContactNumber());

            System.out.println("STEP 3 - JWT generated");

            MobileAuthResponse response =
                    new MobileAuthResponse();

            response.setToken(token);
            response.setUserId(user.getUserId());
            response.setFirstName(user.getFirstName());
            response.setContactNumber(user.getContactNumber());

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            System.out.println("LOGIN ERROR:");
            e.printStackTrace();

            throw e;
        }
    }



    @PostMapping("/send-email-otp")
    public ResponseEntity<?> sendEmailOtp(@RequestBody java.util.Map<String, String> request) {
        String email = request.get("email");
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "Email field is required"));
        }

        String phoneNumber = request.get("phoneNumber");

        if (userRepository.existsByEmail(email.trim())) {
            boolean isOwnEmail = false;
            if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
                java.util.Optional<User> existingUser = userRepository.findByContactNumber(phoneNumber.trim());
                if (existingUser.isPresent() && email.trim().equalsIgnoreCase(existingUser.get().getEmail())) {
                    isOwnEmail = true;
                }
            }
            if (!isOwnEmail) {
                return ResponseEntity.status(409).body(java.util.Map.of(
                        "success", false,
                        "message", "Email is already associated with another account. Please use a different email or sign in."
                ));
            }
        }

        System.out.println("========== OTP REQUEST ==========");
        System.out.println("OTP EMAIL DESTINATION: " + request.get("email"));
        System.out.println("=================================");
        try {
            String otp = otpService.generateAndStoreOtp(email.trim());
            System.out.println("GENERATED OTP FOR " + email + " = " + otp);
            emailService.sendSimpleEmail(
                    email.trim(),
                    "CareWave Login Verification",
                    "Hello,\n\n"
                            + "Your CareWave verification code is:\n\n"
                            + otp
                            + "\n\n"
                            + "This code will expire in 5 minutes.\n\n"
                            + "If you did not request this code, please ignore this email.\n\n"
                            + "Thank you,\n"
                            + "CareWave Team"

            );
            return ResponseEntity.ok(java.util.Map.of("success", true));

        } catch (IllegalStateException e) {
            if ("COOLDOWN_ACTIVE".equals(e.getMessage())) {
                return ResponseEntity.status(429).body(java.util.Map.of(
                        "success", false,
                        "message", "Resend cooldown active. Please wait 30 seconds."
                ));
            }
            return ResponseEntity.status(500).body(java.util.Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(java.util.Map.of(
                    "success", false,
                    "message", "Failed to send OTP: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/verify-email-otp")
    public ResponseEntity<?> verifyEmailOtp(@RequestBody java.util.Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");

        if (email == null || email.trim().isEmpty() || otp == null || otp.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "Email and OTP are required"));
        }

        OtpService.VerificationResult result = otpService.verifyOtp(email.trim(), otp.trim());

        if (result.isVerified()) {
            return ResponseEntity.ok(java.util.Map.of("verified", true));
        } else {
            return ResponseEntity.ok(java.util.Map.of(
                    "verified", false,
                    "reason", result.getReason()
            ));
        }
    }

    //    old login endpoint
//    @PostMapping("/login")
//    public ResponseEntity<AuthResponse> login(
//            @RequestBody LoginRequest request
//    ){
//
//        authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.getEmail(),
//                        request.getPassword()
//                )
//        );
//
//        String token =
//                jwtService.generateToken(
//                        request.getEmail()
//                );
//
//        AuthResponse response =
//                new AuthResponse();
//
//        response.setToken(token);
//
//        return ResponseEntity.ok(response);
//    }

    // old resgiter endpoint
//    @PostMapping("/register")
//    public ResponseEntity<RegisterResponse> register(
//            @Valid @RequestBody RegisterRequest request
//    ){
//        User user = new User();
//        user.setFirstName(request.getFirstName());
//        user.setLastName(request.getLastName());
//        user.setEmail(request.getEmail());
//        user.setPassword(request.getPassword());
//        user.setBloodGroup(request.getBloodGroup());
//        user.setContactNumber(request.getContactNumber());
//        user.setGender(request.getGender());
//        user.setFcmToken(request.getFcmToken());
//
//        User savedUser =
//                authService.registerUser(user);
//
//        RegisterResponse response = new RegisterResponse();
//        response.setUserId(savedUser.getUserId());
//        response.setFirstName(savedUser.getFirstName());
//        response.setLastName(savedUser.getLastName());
//        response.setEmail(savedUser.getEmail());
//        response.setMessage("User registered successfully");
//
//        return ResponseEntity.ok(response);
//    }
}
