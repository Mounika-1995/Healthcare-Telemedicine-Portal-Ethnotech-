package com.telemed.portal.repository;

import com.telemed.portal.model.Prescription;
import com.telemed.portal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByPatientOrderByIssuedAtDesc(User patient);
    List<Prescription> findByDoctorOrderByIssuedAtDesc(User doctor);
}
