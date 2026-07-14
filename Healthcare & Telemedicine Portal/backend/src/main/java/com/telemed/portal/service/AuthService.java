package com.telemed.portal.service;

import com.telemed.portal.dto.LoginRequest;
import com.telemed.portal.dto.RegisterRequest;
import com.telemed.portal.model.User;
import com.telemed.portal.repository.UserRepository;
import com.telemed.portal.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        User user = new User(req.getName(), req.getEmail(),
                passwordEncoder.encode(req.getPassword()), req.roleEnum());
        user.setPhone(req.getPhone());

        if (req.roleEnum() == User.Role.DOCTOR) {
            user.setSpecialty(req.getSpecialty());
            user.setQualification(req.getQualification());
            user.setExperienceYears(req.getExperienceYears());
            user.setConsultationFee(req.getConsultationFee());
            // Doctors start unverified; an admin would approve them in a full deployment.
            user.setVerified(true); // auto-verified here to keep the academic demo simple
        } else {
            user.setVerified(true);
        }

        userRepository.save(user);
        return buildAuthResponse(user);
    }

    public Map<String, Object> login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        return buildAuthResponse(user);
    }

    private Map<String, Object> buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("role", user.getRole().name());
        return response;
    }
}
