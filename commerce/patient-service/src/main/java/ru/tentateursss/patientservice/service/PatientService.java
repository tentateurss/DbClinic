package ru.tentateursss.patientservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.tentateursss.patientservice.dto.NewPatientDto;
import ru.tentateursss.patientservice.dto.PatientDto;
import ru.tentateursss.patientservice.dto.PatientInternalDto;

public interface PatientService {

    PatientDto createPatient(NewPatientDto dto);

    PatientDto updatePatient(Long id, NewPatientDto dto);

    void deletePatient(Long id);

    PatientDto getPatientById(Long id);

    PatientDto getPatientByPhone(String phone);

    PatientDto getPatientByEmail(String email);

    PatientDto getPatientByMedicalCardNumber(String medicalCardNumber);

    Page<PatientDto> getAllPatients(Pageable pageable);

    Page<PatientDto> getPatientsByClinicId(Long clinicId, Pageable pageable);

    Page<PatientDto> getPatientsByFullName(String fullName, Pageable pageable);

    boolean existsById(Long id);

    boolean existsByClinicId(Long clinicId);

    long countByClinicId(Long clinicId);

    PatientInternalDto getInternalPatientById(Long id);
}