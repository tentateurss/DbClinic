package ru.tentateursss.patientservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.tentateursss.patientservice.client.ClinicClient;
import ru.tentateursss.patientservice.dto.NewPatientDto;
import ru.tentateursss.patientservice.dto.PatientDto;
import ru.tentateursss.patientservice.dto.PatientInternalDto;
import ru.tentateursss.patientservice.entity.Patient;
import ru.tentateursss.patientservice.repository.PatientRepository;
import ru.tentateursss.shared.exception.ConflictException;
import ru.tentateursss.shared.exception.NotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private ClinicClient clinicClient;

    @InjectMocks
    private PatientServiceImpl patientService;

    private NewPatientDto newPatientDto;

    private Patient patient;

    @BeforeEach
    void setUp() {
        newPatientDto = new NewPatientDto(
                "Ivanov Ivan Ivanovich",
                "+79001234567",
                "patient@example.com",
                LocalDate.of(1995, 5, 15),
                "Test patient",
                1L
        );

        patient = Patient.builder()
                .id(1L)
                .fullName("Ivanov Ivan Ivanovich")
                .phone("+79001234567")
                .email("patient@example.com")
                .birthDate(LocalDate.of(1995, 5, 15))
                .registrationDate(LocalDate.of(2025, 1, 1))
                .medicalCardNumber("MC-001")
                .notes("Test patient")
                .clinicId(1L)
                .build();
    }

    @Test
    void createPatientSuccess() {
        when(clinicClient.existsById(1L)).thenReturn(true);

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> {
                    Patient patient = invocation.getArgument(0);
                    patient.setId(1L);
                    patient.setRegistrationDate(LocalDate.now());
                    return patient;
                });

        PatientDto result = patientService.createPatient(newPatientDto);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(newPatientDto.fullName(), result.fullName());
        assertEquals(newPatientDto.phone(), result.phone());
        assertEquals(newPatientDto.email(), result.email());
        assertEquals(1L, result.clinicId());

        assertNotNull(result.medicalCardNumber());
        assertTrue(result.medicalCardNumber().startsWith("MC-"));
        assertEquals(39, result.medicalCardNumber().length());

        verify(clinicClient).existsById(1L);
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void createPatientThrowsConflictWhenPhoneExists() {
        when(patientRepository.existsByPhone(newPatientDto.phone()))
                .thenReturn(true);

        assertThrows(ConflictException.class,
                () -> patientService.createPatient(newPatientDto));

        verify(patientRepository, never()).existsByEmail(anyString());
        verify(patientRepository, never()).save(any(Patient.class));
        verifyNoInteractions(clinicClient);
    }

    @Test
    void createPatientThrowsConflictWhenEmailExists() {
        when(patientRepository.existsByEmail(newPatientDto.email()))
                .thenReturn(true);

        assertThrows(ConflictException.class,
                () -> patientService.createPatient(newPatientDto));

        verify(patientRepository, never()).save(any(Patient.class));
        verifyNoInteractions(clinicClient);
    }

    @Test
    void createPatientThrowsNotFoundWhenClinicDoesNotExist() {
        when(clinicClient.existsById(1L)).thenReturn(false);

        assertThrows(NotFoundException.class,
                () -> patientService.createPatient(newPatientDto));

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void createPatientRegeneratesMedicalCardNumberOnCollision() {
        when(clinicClient.existsById(1L)).thenReturn(true);

        when(patientRepository.existsByMedicalCardNumber(anyString()))
                .thenReturn(true, false);

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PatientDto result = patientService.createPatient(newPatientDto);

        assertNotNull(result.medicalCardNumber());
        assertTrue(result.medicalCardNumber().startsWith("MC-"));

        verify(patientRepository, times(2))
                .existsByMedicalCardNumber(anyString());

        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void updatePatientSuccess() {
        NewPatientDto updateDto = new NewPatientDto(
                "Petrov Petr Petrovich",
                "+79007654321",
                "updated@example.com",
                LocalDate.of(1995, 5, 15),
                "Updated patient",
                1L
        );

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PatientDto result = patientService.updatePatient(1L, updateDto);

        assertEquals(1L, result.id());
        assertEquals(updateDto.fullName(), result.fullName());
        assertEquals(updateDto.phone(), result.phone());
        assertEquals(updateDto.email(), result.email());
        assertEquals(updateDto.notes(), result.notes());

        assertEquals("MC-001", result.medicalCardNumber());
        assertEquals(LocalDate.of(2025, 1, 1), result.registrationDate());

        verify(patientRepository).existsByPhone(updateDto.phone());
        verify(patientRepository).existsByEmail(updateDto.email());
        verify(patientRepository).save(patient);
        verifyNoInteractions(clinicClient);
    }

    @Test
    void updatePatientWithUnchangedFields() {
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PatientDto result = patientService.updatePatient(1L, newPatientDto);

        assertEquals(1L, result.id());

        verify(patientRepository, never()).existsByPhone(anyString());
        verify(patientRepository, never()).existsByEmail(anyString());
        verifyNoInteractions(clinicClient);
    }

    @Test
    void updatePatientThrowsNotFoundWhenPatientDoesNotExist() {
        when(patientRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> patientService.updatePatient(999L, newPatientDto));

        verify(patientRepository, never()).save(any(Patient.class));
        verifyNoInteractions(clinicClient);
    }

    @Test
    void updatePatientThrowsConflictWhenPhoneExists() {
        NewPatientDto updateDto = new NewPatientDto(
                patient.getFullName(),
                "+79009999999",
                patient.getEmail(),
                patient.getBirthDate(),
                patient.getNotes(),
                patient.getClinicId()
        );

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(patientRepository.existsByPhone(updateDto.phone()))
                .thenReturn(true);

        assertThrows(ConflictException.class,
                () -> patientService.updatePatient(1L, updateDto));

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void updatePatientThrowsConflictWhenEmailExists() {
        NewPatientDto updateDto = new NewPatientDto(
                patient.getFullName(),
                patient.getPhone(),
                "duplicate@example.com",
                patient.getBirthDate(),
                patient.getNotes(),
                patient.getClinicId()
        );

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(patientRepository.existsByEmail(updateDto.email()))
                .thenReturn(true);

        assertThrows(ConflictException.class,
                () -> patientService.updatePatient(1L, updateDto));

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void updatePatientWithChangedClinic() {
        NewPatientDto updateDto = new NewPatientDto(
                patient.getFullName(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getBirthDate(),
                patient.getNotes(),
                2L
        );

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(clinicClient.existsById(2L)).thenReturn(true);

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PatientDto result = patientService.updatePatient(1L, updateDto);

        assertEquals(2L, result.clinicId());

        verify(clinicClient).existsById(2L);
        verify(patientRepository).save(patient);
    }

    @Test
    void updatePatientThrowsNotFoundWhenNewClinicDoesNotExist() {
        NewPatientDto updateDto = new NewPatientDto(
                patient.getFullName(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getBirthDate(),
                patient.getNotes(),
                999L
        );

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(clinicClient.existsById(999L)).thenReturn(false);

        assertThrows(NotFoundException.class,
                () -> patientService.updatePatient(1L, updateDto));

        assertEquals(1L, patient.getClinicId());

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void deletePatientSuccess() {
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        patientService.deletePatient(1L);

        verify(patientRepository).delete(patient);
        verifyNoInteractions(clinicClient);
    }

    @Test
    void deletePatientThrowsNotFoundWhenPatientDoesNotExist() {
        when(patientRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> patientService.deletePatient(999L));

        verify(patientRepository, never()).delete(any(Patient.class));
    }

    @Test
    void getPatientByIdSuccess() {
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        PatientDto result = patientService.getPatientById(1L);

        assertEquals(1L, result.id());
        assertEquals(patient.getFullName(), result.fullName());

        verifyNoInteractions(clinicClient);
    }

    @Test
    void getPatientByIdThrowsNotFound() {
        when(patientRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> patientService.getPatientById(999L));
    }

    @Test
    void getPatientByPhoneSuccess() {
        when(patientRepository.findByPhone(patient.getPhone()))
                .thenReturn(Optional.of(patient));

        PatientDto result =
                patientService.getPatientByPhone(patient.getPhone());

        assertEquals(1L, result.id());
        assertEquals(patient.getPhone(), result.phone());
    }

    @Test
    void getPatientByPhoneThrowsNotFound() {
        when(patientRepository.findByPhone(anyString()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> patientService.getPatientByPhone("+79000000000"));
    }

    @Test
    void getPatientByEmailSuccess() {
        when(patientRepository.findByEmail(patient.getEmail()))
                .thenReturn(Optional.of(patient));

        PatientDto result =
                patientService.getPatientByEmail(patient.getEmail());

        assertEquals(1L, result.id());
        assertEquals(patient.getEmail(), result.email());
    }

    @Test
    void getPatientByEmailThrowsNotFound() {
        when(patientRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> patientService.getPatientByEmail("unknown@example.com"));
    }

    @Test
    void getPatientByMedicalCardNumberSuccess() {
        when(patientRepository.findByMedicalCardNumber("MC-001"))
                .thenReturn(Optional.of(patient));

        PatientDto result =
                patientService.getPatientByMedicalCardNumber("MC-001");

        assertEquals(1L, result.id());
        assertEquals("MC-001", result.medicalCardNumber());
    }

    @Test
    void getPatientByMedicalCardNumberThrowsNotFound() {
        when(patientRepository.findByMedicalCardNumber("MC-999"))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> patientService.getPatientByMedicalCardNumber("MC-999"));
    }

    @Test
    void getAllPatientsSuccess() {
        Pageable pageable = PageRequest.of(0, 20);

        when(patientRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(patient), pageable, 1));

        Page<PatientDto> result =
                patientService.getAllPatients(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().id());

        verifyNoInteractions(clinicClient);
    }

    @Test
    void getAllPatientsReturnsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 20);

        when(patientRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        Page<PatientDto> result =
                patientService.getAllPatients(pageable);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    void getPatientsByClinicIdSuccess() {
        Pageable pageable = PageRequest.of(0, 20);

        when(clinicClient.existsById(1L)).thenReturn(true);

        when(patientRepository.findByClinicId(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(patient), pageable, 1));

        Page<PatientDto> result =
                patientService.getPatientsByClinicId(1L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().clinicId());

        verify(clinicClient).existsById(1L);
        verify(patientRepository).findByClinicId(1L, pageable);
    }

    @Test
    void getPatientsByClinicIdThrowsNotFound() {
        Pageable pageable = PageRequest.of(0, 20);

        when(clinicClient.existsById(999L)).thenReturn(false);

        assertThrows(NotFoundException.class,
                () -> patientService.getPatientsByClinicId(999L, pageable));

        verify(patientRepository, never())
                .findByClinicId(anyLong(), any(Pageable.class));
    }

    @Test
    void getPatientsByFullNameSuccess() {
        Pageable pageable = PageRequest.of(0, 20);

        when(patientRepository.findByFullNameContainingIgnoreCase(
                "ivanov", pageable))
                .thenReturn(new PageImpl<>(List.of(patient), pageable, 1));

        Page<PatientDto> result =
                patientService.getPatientsByFullName("ivanov", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(patient.getFullName(),
                result.getContent().getFirst().fullName());
    }

    @Test
    void getInternalPatientByIdSuccess() {
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        PatientInternalDto result =
                patientService.getInternalPatientById(1L);

        assertEquals(1L, result.id());
        assertEquals(1L, result.clinicId());

        verifyNoInteractions(clinicClient);
    }

    @Test
    void getInternalPatientByIdThrowsNotFound() {
        when(patientRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> patientService.getInternalPatientById(999L));
    }

    @Test
    void existsByIdReturnsTrue() {
        when(patientRepository.existsById(1L)).thenReturn(true);

        assertTrue(patientService.existsById(1L));

        verifyNoInteractions(clinicClient);
    }

    @Test
    void existsByIdReturnsFalse() {
        when(patientRepository.existsById(999L)).thenReturn(false);

        assertFalse(patientService.existsById(999L));

        verifyNoInteractions(clinicClient);
    }

    @Test
    void existsByClinicIdReturnsTrue() {
        when(patientRepository.existsByClinicId(1L)).thenReturn(true);

        assertTrue(patientService.existsByClinicId(1L));

        verifyNoInteractions(clinicClient);
    }

    @Test
    void existsByClinicIdReturnsFalse() {
        when(patientRepository.existsByClinicId(999L)).thenReturn(false);

        assertFalse(patientService.existsByClinicId(999L));

        verifyNoInteractions(clinicClient);
    }

    @Test
    void countByClinicIdSuccess() {
        when(patientRepository.countByClinicId(1L)).thenReturn(5L);

        assertEquals(5L, patientService.countByClinicId(1L));

        verifyNoInteractions(clinicClient);
    }
}