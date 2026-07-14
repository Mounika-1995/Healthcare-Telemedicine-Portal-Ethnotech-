package com.telemed.portal.service;

import com.telemed.portal.dto.PrescriptionRequest;
import com.telemed.portal.model.Appointment;
import com.telemed.portal.model.Prescription;
import com.telemed.portal.model.User;
import com.telemed.portal.repository.AppointmentRepository;
import com.telemed.portal.repository.PrescriptionRepository;
import com.telemed.portal.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                                AppointmentRepository appointmentRepository,
                                UserRepository userRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    public Prescription issue(String doctorEmail, PrescriptionRequest req) {
        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found."));

        Appointment appointment = appointmentRepository.findById(req.getAppointmentId())
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found."));

        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new IllegalArgumentException("This appointment does not belong to you.");
        }

        Prescription prescription = new Prescription();
        prescription.setAppointment(appointment);
        prescription.setDoctor(doctor);
        prescription.setPatient(appointment.getPatient());
        prescription.setDiagnosis(req.getDiagnosis());
        prescription.setMedicines(req.getMedicines());
        prescription.setInstructions(req.getInstructions());

        appointment.setStatus(Appointment.Status.COMPLETED);
        appointmentRepository.save(appointment);

        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> getForPatient(String patientEmail) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found."));
        return prescriptionRepository.findByPatientOrderByIssuedAtDesc(patient);
    }

    public List<Prescription> getForDoctor(String doctorEmail) {
        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found."));
        return prescriptionRepository.findByDoctorOrderByIssuedAtDesc(doctor);
    }
}
