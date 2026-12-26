package ru.tentateursss.employeeservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.tentateursss.employeeservice.client.ClinicClient;
import ru.tentateursss.employeeservice.dto.EmployeeDto;
import ru.tentateursss.employeeservice.dto.NewEmployeeDto;
import ru.tentateursss.employeeservice.entity.Employee;
import ru.tentateursss.employeeservice.enums.EmployeeRole;
import ru.tentateursss.employeeservice.repository.EmployeeRepository;
import ru.tentateursss.shared.exception.ConflictException;
import ru.tentateursss.shared.exception.NotFoundException;
import ru.tentateursss.shared.exception.ValidateException;
import java.util.Optional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ClinicClient clinicClient;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private NewEmployeeDto createDoctorDto() {
        return new NewEmployeeDto(
                "Ivanov Ivan Ivanovich",
                "+79001112233",
                "doctor@example.com",
                LocalDate.of(2025, 1, 15),
                EmployeeRole.DOCTOR,
                1L,
                "Surgeon",
                "LIC-001"
        );
    }

    @Test
    void createEmployee_success() {
        NewEmployeeDto dto = createDoctorDto();

        when(clinicClient.existsById(1L)).thenReturn(true);

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> {
                    Employee employee = invocation.getArgument(0);
                    employee.setId(1L);
                    return employee;
                });

        EmployeeDto result = employeeService.createEmployee(dto);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.fullName()).isEqualTo(dto.fullName());
        assertThat(result.role()).isEqualTo(EmployeeRole.DOCTOR);
        assertThat(result.clinicId()).isEqualTo(1L);
        assertThat(result.specialization()).isEqualTo("Surgeon");

        verify(clinicClient).existsById(1L);
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployee_duplicateEmail_throwsConflictException() {
        NewEmployeeDto dto = createDoctorDto();

        when(employeeRepository.existsByEmail(dto.email()))
                .thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(dto))
                .isInstanceOf(ConflictException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
        verifyNoInteractions(clinicClient);
    }

    @Test
    void createEmployee_clinicNotFound_throwsNotFoundException() {
        NewEmployeeDto dto = createDoctorDto();

        when(clinicClient.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> employeeService.createEmployee(dto))
                .isInstanceOf(NotFoundException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void createEmployee_doctorWithoutSpecialization_throwsValidateException() {
        NewEmployeeDto dto = new NewEmployeeDto(
                "Ivanov Ivan Ivanovich",
                "+79001112233",
                "doctor@example.com",
                LocalDate.of(2025, 1, 15),
                EmployeeRole.DOCTOR,
                1L,
                null,
                "LIC-001"
        );

        assertThatThrownBy(() -> employeeService.createEmployee(dto))
                .isInstanceOf(ValidateException.class);

        verifyNoInteractions(employeeRepository, clinicClient);
    }

    private Employee createExistingEmployee() {
        return Employee.builder()
                .id(1L)
                .fullName("Ivanov Ivan Ivanovich")
                .phone("+79001112233")
                .email("doctor@example.com")
                .hireDate(LocalDate.of(2025, 1, 15))
                .role(EmployeeRole.DOCTOR)
                .clinicId(1L)
                .specialization("Therapist")
                .licenseNumber("LIC-001")
                .build();
    }

    @Test
    void updateEmployee_success() {
        Employee employee = createExistingEmployee();
        NewEmployeeDto dto = createDoctorDto();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(clinicClient.existsById(1L)).thenReturn(true);

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeDto result = employeeService.updateEmployee(1L, dto);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.specialization()).isEqualTo("Surgeon");
        assertThat(result.email()).isEqualTo(dto.email());

        verify(employeeRepository, never()).existsByEmail(anyString());
        verify(employeeRepository, never()).existsByPhone(anyString());
        verify(employeeRepository, never()).existsByLicenseNumber(anyString());

        verify(employeeRepository).save(employee);
    }

    @Test
    void updateEmployee_duplicateEmail_throwsConflictException() {
        Employee employee = createExistingEmployee();
        employee.setEmail("old@example.com");

        NewEmployeeDto dto = createDoctorDto();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.existsByEmail(dto.email()))
                .thenReturn(true);

        assertThatThrownBy(() -> employeeService.updateEmployee(1L, dto))
                .isInstanceOf(ConflictException.class);

        assertThat(employee.getEmail()).isEqualTo("old@example.com");

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployee_notFound_throwsNotFoundException() {
        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                employeeService.updateEmployee(999L, createDoctorDto()))
                .isInstanceOf(NotFoundException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
        verifyNoInteractions(clinicClient);
    }

    @Test
    void deleteEmployee_success() {
        Employee employee = createExistingEmployee();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void deleteEmployee_notFound_throwsNotFoundException() {
        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.deleteEmployee(999L))
                .isInstanceOf(NotFoundException.class);

        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    @Test
    void createEmployee_duplicatePhone_throwsConflictException() {
        NewEmployeeDto dto = createDoctorDto();

        when(employeeRepository.existsByPhone(dto.phone()))
                .thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(dto))
                .isInstanceOf(ConflictException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void createEmployee_duplicateLicense_throwsConflictException() {
        NewEmployeeDto dto = createDoctorDto();

        when(employeeRepository.existsByLicenseNumber(dto.licenseNumber()))
                .thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(dto))
                .isInstanceOf(ConflictException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void createEmployee_doctorWithoutLicense_throwsValidateException() {
        NewEmployeeDto dto = new NewEmployeeDto(
                "Ivanov Ivan Ivanovich",
                "+79001112233",
                "doctor@example.com",
                LocalDate.of(2025, 1, 15),
                EmployeeRole.DOCTOR,
                1L,
                "Surgeon",
                null
        );

        assertThatThrownBy(() -> employeeService.createEmployee(dto))
                .isInstanceOf(ValidateException.class);

        verifyNoInteractions(employeeRepository, clinicClient);
    }

    @Test
    void createEmployee_nonDoctorWithSpecialization_throwsValidateException() {
        NewEmployeeDto dto = new NewEmployeeDto(
                "Petrov Petr Petrovich",
                "+79004445566",
                "accountant@example.com",
                LocalDate.of(2025, 1, 15),
                EmployeeRole.ACCOUNTANT,
                1L,
                "Surgeon",
                null
        );

        assertThatThrownBy(() -> employeeService.createEmployee(dto))
                .isInstanceOf(ValidateException.class);

        verifyNoInteractions(employeeRepository, clinicClient);
    }

    @Test
    void getEmployeeById_success() {
        Employee employee = createExistingEmployee();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        EmployeeDto result = employeeService.getEmployeeById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.fullName()).isEqualTo(employee.getFullName());
        assertThat(result.role()).isEqualTo(EmployeeRole.DOCTOR);
    }

    @Test
    void getEmployeeById_notFound_throwsNotFoundException() {
        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void existsById_returnsTrue() {
        when(employeeRepository.existsById(1L))
                .thenReturn(true);

        assertThat(employeeService.existsById(1L)).isTrue();
    }

    @Test
    void existsByClinicId_returnsTrue() {
        when(employeeRepository.existsByClinicId(1L))
                .thenReturn(true);

        assertThat(employeeService.existsByClinicId(1L)).isTrue();

        verifyNoInteractions(clinicClient);
    }
}