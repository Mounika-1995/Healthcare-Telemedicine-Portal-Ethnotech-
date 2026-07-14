package com.telemed.portal.service;

import com.telemed.portal.dto.AppointmentRequest;
import com.telemed.portal.model.Appointment;
import com.telemed.portal.model.User;
import com.telemed.portal.repository.AppointmentRepository;
import com.telemed.portal.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    public Appointment book(String patientEmail, AppointmentRequest req) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found."));

        User doctor = userRepository.findById(req.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found."));

        if (doctor.getRole() != User.Role.DOCTOR) {
            throw new IllegalArgumentException("Selected user is not a doctor.");
        }

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setAppointmentDate(LocalDate.parse(req.getAppointmentDate()));
        appt.setAppointmentTime(LocalTime.parse(req.getAppointmentTime()));
        appt.setReason(req.getReason());
        appt.setStatus(Appointment.Status.PENDING);

        return appointmentRepository.save(appt);
    }

    public List<Appointment> getForPatient(String patientEmail) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found."));
        return appointmentRepository.findByPatientOrderByAppointmentDateDescAppointmentTimeDesc(patient);
    }

    public List<Appointment> getForDoctor(String doctorEmail) {
        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found."));
        return appointmentRepository.findByDoctorOrderByAppointmentDateDescAppointmentTimeDesc(doctor);
    }

    public Appointment updateStatus(Long appointmentId, String status) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found."));
        appt.setStatus(Appointment.Status.valueOf(status.toUpperCase()));
        return appointmentRepository.save(appt);
    }
}
