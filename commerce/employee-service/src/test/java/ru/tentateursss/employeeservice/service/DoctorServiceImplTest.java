package ru.tentateursss.employeeservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.tentateursss.employeeservice.client.ClinicClient;
import ru.tentateursss.employeeservice.dto.DoctorDto;
import ru.tentateursss.employeeservice.entity.Employee;
import ru.tentateursss.employeeservice.enums.EmployeeRole;
import ru.tentateursss.employeeservice.repository.EmployeeRepository;
import ru.tentateursss.shared.exception.NotFoundException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ClinicClient clinicClient;

    @InjectMocks
    private DoctorServiceImpl doctorService;

    private final Pageable pageable = PageRequest.of(0, 20);

    private Employee createDoctor() {
        return Employee.builder()
                .id(1L)
                .fullName("Ivanov Ivan Ivanovich")
                .role(EmployeeRole.DOCTOR)
                .clinicId(1L)
                .specialization("Surgeon")
                .build();
    }

    @Test
    void getDoctorById_success() {
        when(employeeRepository.findByIdAndRole(
                1L, EmployeeRole.DOCTOR))
                .thenReturn(Optional.of(createDoctor()));

        DoctorDto result = doctorService.getDoctorById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.fullName()).isEqualTo("Ivanov Ivan Ivanovich");
        assertThat(result.clinicId()).isEqualTo(1L);
        assertThat(result.specialization()).isEqualTo("Surgeon");

        verify(employeeRepository)
                .findByIdAndRole(1L, EmployeeRole.DOCTOR);
    }

    @Test
    void getDoctorById_notFound_throwsNotFoundException() {
        when(employeeRepository.findByIdAndRole(
                2L, EmployeeRole.DOCTOR))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> doctorService.getDoctorById(2L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllDoctors_success() {
        when(employeeRepository.findByRole(
                EmployeeRole.DOCTOR, pageable))
                .thenReturn(new PageImpl<>(
                        List.of(createDoctor()), pageable, 1));

        Page<DoctorDto> result = doctorService.getAllDoctors(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().getFirst().id()).isEqualTo(1L);

        verify(employeeRepository)
                .findByRole(EmployeeRole.DOCTOR, pageable);

        verifyNoInteractions(clinicClient);
    }

    @Test
    void getAllDoctors_emptyPage() {
        when(employeeRepository.findByRole(
                EmployeeRole.DOCTOR, pageable))
                .thenReturn(Page.empty(pageable));

        Page<DoctorDto> result = doctorService.getAllDoctors(pageable);

        assertThat(result.isEmpty()).isTrue();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    void getDoctorsByClinicId_success() {
        when(clinicClient.existsById(1L)).thenReturn(true);

        when(employeeRepository.findByClinicIdAndRole(
                1L, EmployeeRole.DOCTOR, pageable))
                .thenReturn(new PageImpl<>(
                        List.of(createDoctor()), pageable, 1));

        Page<DoctorDto> result =
                doctorService.getDoctorsByClinicId(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().clinicId())
                .isEqualTo(1L);

        verify(clinicClient).existsById(1L);

        verify(employeeRepository)
                .findByClinicIdAndRole(
                        1L, EmployeeRole.DOCTOR, pageable);
    }

    @Test
    void getDoctorsByClinicId_clinicNotFound() {
        when(clinicClient.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() ->
                doctorService.getDoctorsByClinicId(999L, pageable))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(employeeRepository);
    }

    @Test
    void getDoctorsBySpecialization_success() {
        when(employeeRepository
                .findByRoleAndSpecializationContainingIgnoreCase(
                        EmployeeRole.DOCTOR, "surgeon", pageable))
                .thenReturn(new PageImpl<>(
                        List.of(createDoctor()), pageable, 1));

        Page<DoctorDto> result =
                doctorService.getDoctorsBySpecialization(
                        "surgeon", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().specialization())
                .isEqualTo("Surgeon");

        verify(employeeRepository)
                .findByRoleAndSpecializationContainingIgnoreCase(
                        EmployeeRole.DOCTOR, "surgeon", pageable);
    }
}