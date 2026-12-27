package ru.tentateursss.patientservice.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import ru.tentateursss.patientservice.entity.Patient;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PatientRepositoryTest {

    @Autowired
    private PatientRepository patientRepository;

    private Patient patient1;
    private Patient patient2;
    private Patient patient3;

    @BeforeEach
    void setUp() {
        patient1 = createPatient(
                "Ivanov Ivan Ivanovich",
                "+79001111111",
                "ivanov@example.com",
                "MC-001",
                1L
        );

        patient2 = createPatient(
                "Petrov Petr Petrovich",
                "+79002222222",
                "petrov@example.com",
                "MC-002",
                1L
        );

        patient3 = createPatient(
                "Sidorov Sidor Sidorovich",
                "+79003333333",
                "sidorov@example.com",
                "MC-003",
                2L
        );

        patientRepository.saveAllAndFlush(
                List.of(patient1, patient2, patient3));
    }

    @Test
    void findByPhoneSuccess() {
        Patient result = patientRepository.findByPhone("+79001111111")
                .orElseThrow();

        assertEquals(patient1.getId(), result.getId());
    }

    @Test
    void findByEmailSuccess() {
        Patient result = patientRepository.findByEmail("petrov@example.com")
                .orElseThrow();

        assertEquals(patient2.getId(), result.getId());
    }

    @Test
    void findByMedicalCardNumberSuccess() {
        Patient result = patientRepository.findByMedicalCardNumber("MC-003")
                .orElseThrow();

        assertEquals(patient3.getId(), result.getId());
    }

    @Test
    void findByFullNameContainingIgnoreCaseSuccess() {
        Page<Patient> result =
                patientRepository.findByFullNameContainingIgnoreCase(
                        "IVANOV", PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        assertEquals(patient1.getId(), result.getContent().getFirst().getId());
    }

    @Test
    void findByClinicIdSuccess() {
        Page<Patient> result = patientRepository.findByClinicId(
                1L, PageRequest.of(0, 20));

        assertEquals(2, result.getTotalElements());

        assertTrue(result.getContent().stream()
                .allMatch(patient -> patient.getClinicId().equals(1L)));
    }

    @Test
    void findByClinicIdWithPagination() {
        Page<Patient> result = patientRepository.findByClinicId(
                1L, PageRequest.of(0, 1));

        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getNumberOfElements());
        assertEquals(2, result.getTotalPages());
    }

    @Test
    void findByClinicIdReturnsEmptyPage() {
        Page<Patient> result = patientRepository.findByClinicId(
                999L, PageRequest.of(0, 20));

        assertTrue(result.isEmpty());
    }

    @Test
    void existsByPhoneSuccess() {
        assertTrue(patientRepository.existsByPhone("+79001111111"));
        assertFalse(patientRepository.existsByPhone("+79009999999"));
    }

    @Test
    void existsByEmailSuccess() {
        assertTrue(patientRepository.existsByEmail("ivanov@example.com"));
        assertFalse(patientRepository.existsByEmail("unknown@example.com"));
    }

    @Test
    void existsByMedicalCardNumberSuccess() {
        assertTrue(patientRepository.existsByMedicalCardNumber("MC-001"));
        assertFalse(patientRepository.existsByMedicalCardNumber("MC-999"));
    }

    @Test
    void existsByClinicIdSuccess() {
        assertTrue(patientRepository.existsByClinicId(1L));
        assertFalse(patientRepository.existsByClinicId(999L));
    }

    @Test
    void countByClinicIdSuccess() {
        assertEquals(2L, patientRepository.countByClinicId(1L));
        assertEquals(1L, patientRepository.countByClinicId(2L));
        assertEquals(0L, patientRepository.countByClinicId(999L));
    }

    @Test
    void savePatientThrowsExceptionWhenPhoneIsDuplicate() {
        Patient duplicate = createPatient(
                "Duplicate Test Patient",
                patient1.getPhone(),
                "unique@example.com",
                "MC-004",
                1L
        );

        assertThrows(DataIntegrityViolationException.class,
                () -> patientRepository.saveAndFlush(duplicate));
    }

    @Test
    void savePatientThrowsExceptionWhenEmailIsDuplicate() {
        Patient duplicate = createPatient(
                "Duplicate Test Patient",
                "+79004444444",
                patient1.getEmail(),
                "MC-004",
                1L
        );

        assertThrows(DataIntegrityViolationException.class,
                () -> patientRepository.saveAndFlush(duplicate));
    }

    @Test
    void savePatientThrowsExceptionWhenMedicalCardNumberIsDuplicate() {
        Patient duplicate = createPatient(
                "Duplicate Test Patient",
                "+79004444444",
                "unique@example.com",
                patient1.getMedicalCardNumber(),
                1L
        );

        assertThrows(DataIntegrityViolationException.class,
                () -> patientRepository.saveAndFlush(duplicate));
    }

    @Test
    void registrationDateIsGeneratedAutomatically() {
        Patient newPatient = createPatient(
                "New Test Patient",
                "+79004444444",
                "new@example.com",
                "MC-004",
                1L
        );

        assertNull(newPatient.getRegistrationDate());

        Patient savedPatient = patientRepository.saveAndFlush(newPatient);

        assertNotNull(savedPatient.getId());
        assertEquals(LocalDate.now(), savedPatient.getRegistrationDate());
    }

    private Patient createPatient(
            String fullName,
            String phone,
            String email,
            String medicalCardNumber,
            Long clinicId) {

        return Patient.builder()
                .fullName(fullName)
                .phone(phone)
                .email(email)
                .birthDate(LocalDate.of(1995, 1, 1))
                .medicalCardNumber(medicalCardNumber)
                .clinicId(clinicId)
                .build();
    }
}