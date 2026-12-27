package ru.tentateursss.patientservice.mapper;

import lombok.experimental.UtilityClass;
import ru.tentateursss.patientservice.dto.NewPatientDto;
import ru.tentateursss.patientservice.dto.PatientDto;
import ru.tentateursss.patientservice.dto.PatientInternalDto;
import ru.tentateursss.patientservice.entity.Patient;

@UtilityClass
public class PatientMapper {

    public PatientDto toDto(Patient patient) {
        if (patient == null) {
            return null;
        }

        return new PatientDto(
                patient.getId(),
                patient.getFullName(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getBirthDate(),
                patient.getRegistrationDate(),
                patient.getMedicalCardNumber(),
                patient.getNotes(),
                patient.getClinicId()
        );
    }

    public Patient toEntity(NewPatientDto dto) {
        return Patient.builder()
                .fullName(dto.fullName())
                .phone(dto.phone())
                .email(dto.email())
                .birthDate(dto.birthDate())
                .notes(dto.notes())
                .clinicId(dto.clinicId())
                .build();
    }

    public void updateEntity(Patient patient, NewPatientDto dto) {
        patient.setFullName(dto.fullName());
        patient.setPhone(dto.phone());
        patient.setEmail(dto.email());
        patient.setBirthDate(dto.birthDate());
        patient.setNotes(dto.notes());
        patient.setClinicId(dto.clinicId());
    }

    public PatientInternalDto toInternalDto(Patient patient) {
        if (patient == null) {
            return null;
        }

        return new PatientInternalDto(
                patient.getId(),
                patient.getClinicId()
        );
    }
}