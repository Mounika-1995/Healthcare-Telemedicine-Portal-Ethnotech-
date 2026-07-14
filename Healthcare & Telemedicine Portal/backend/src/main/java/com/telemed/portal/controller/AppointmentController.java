package com.telemed.portal.controller;

import com.telemed.portal.dto.AppointmentRequest;
import com.telemed.portal.model.Appointment;
import com.telemed.portal.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<?> book(Authentication auth, @RequestBody AppointmentRequest req) {
        try {
            Appointment appt = appointmentService.book(auth.getName(), req);
            return ResponseEntity.ok(toView(appt));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> myAppointments(Authentication auth) {
        // Works for both patients and doctors: tries patient list first, falls back to doctor list.
        String role = auth.getAuthorities().iterator().next().getAuthority();
        List<Appointment> list = role.contains("DOCTOR")
                ? appointmentService.getForDoctor(auth.getName())
                : appointmentService.getForPatient(auth.getName());

        return ResponseEntity.ok(list.stream().map(this::toView).toList());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            Appointment appt = appointmentService.updateStatus(id, body.get("status"));
            return ResponseEntity.ok(toView(appt));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private Map<String, Object> toView(Appointment a) {
        return Map.of(
                "id", a.getId(),
                "patientName", a.getPatient().getName(),
                "doctorName", a.getDoctor().getName(),
                "doctorId", a.getDoctor().getId(),
                "date", a.getAppointmentDate().toString(),
                "time", a.getAppointmentTime().toString(),
                "status", a.getStatus().name(),
                "reason", a.getReason() == null ? "" : a.getReason()
        );
    }
}
