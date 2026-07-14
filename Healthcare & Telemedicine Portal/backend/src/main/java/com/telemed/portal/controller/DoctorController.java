package com.telemed.portal.controller;

import com.telemed.portal.model.User;
import com.telemed.portal.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final UserRepository userRepository;

    public DoctorController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<?> listDoctors(@RequestParam(required = false) String specialty) {
        List<User> doctors = (specialty == null || specialty.isBlank())
                ? userRepository.findByRole(User.Role.DOCTOR)
                : userRepository.findByRoleAndSpecialtyContainingIgnoreCase(User.Role.DOCTOR, specialty);

        List<Map<String, Object>> result = doctors.stream().map(this::toPublicView).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDoctor(@PathVariable Long id) {
        return userRepository.findById(id)
                .filter(u -> u.getRole() == User.Role.DOCTOR)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(toPublicView(u)))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Doctor not found.")));
    }

    private Map<String, Object> toPublicView(User u) {
        return Map.of(
                "id", u.getId(),
                "name", u.getName(),
                "specialty", u.getSpecialty() == null ? "" : u.getSpecialty(),
                "qualification", u.getQualification() == null ? "" : u.getQualification(),
                "experienceYears", u.getExperienceYears() == null ? 0 : u.getExperienceYears(),
                "consultationFee", u.getConsultationFee() == null ? 0 : u.getConsultationFee(),
                "verified", u.isVerified()
        );
    }
}
