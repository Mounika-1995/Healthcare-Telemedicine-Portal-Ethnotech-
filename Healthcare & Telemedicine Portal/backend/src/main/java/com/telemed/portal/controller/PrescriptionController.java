package com.telemed.portal.controller;

import com.telemed.portal.dto.PrescriptionRequest;
import com.telemed.portal.model.Prescription;
import com.telemed.portal.service.PrescriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping
    public ResponseEntity<?> issue(Authentication auth, @RequestBody PrescriptionRequest req) {
        try {
            Prescription p = prescriptionService.issue(auth.getName(), req);
            return ResponseEntity.ok(toView(p));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> myPrescriptions(Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority();
        var list = role.contains("DOCTOR")
                ? prescriptionService.getForDoctor(auth.getName())
                : prescriptionService.getForPatient(auth.getName());

        return ResponseEntity.ok(list.stream().map(this::toView).toList());
    }

    private Map<String, Object> toView(Prescription p) {
        return Map.of(
                "id", p.getId(),
                "patientName", p.getPatient().getName(),
                "doctorName", p.getDoctor().getName(),
                "diagnosis", p.getDiagnosis() == null ? "" : p.getDiagnosis(),
                "medicines", p.getMedicines(),
                "instructions", p.getInstructions() == null ? "" : p.getInstructions(),
                "issuedAt", p.getIssuedAt().toString()
        );
    }
}
