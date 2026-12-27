package ru.tentateursss.patientservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tentateursss.patientservice.entity.Patient;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    Page<Patient> findByClinicId(Long clinicId, Pageable pageable);

    Page<Patient> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);

    Optional<Patient> findByPhone(String phone);

    Optional<Patient> findByEmail(String email);

    Optional<Patient> findByMedicalCardNumber(String medicalCardNumber);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByMedicalCardNumber(String medicalCardNumber);

    boolean existsByClinicId(Long clinicId);

    long countByClinicId(Long clinicId);
}