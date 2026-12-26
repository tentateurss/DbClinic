package ru.tentateursss.employeeservice.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ru.tentateursss.employeeservice.entity.Employee;
import ru.tentateursss.employeeservice.enums.EmployeeRole;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "eureka.client.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee createEmployee(
            int number, EmployeeRole role, Long clinicId) {

        return Employee.builder()
                .fullName("Test Employee " + number)
                .phone(String.format("+7900%07d", number))
                .email("employee" + number + "@example.com")
                .hireDate(LocalDate.of(2025, 1, 15))
                .role(role)
                .clinicId(clinicId)
                .specialization(role == EmployeeRole.DOCTOR
                        ? "Neurosurgeon" : null)
                .licenseNumber(role == EmployeeRole.DOCTOR
                        ? "LIC-" + number : null)
                .build();
    }

    @Test
    void findByIdAndRole_returnsOnlyDoctor() {
        Employee doctor = employeeRepository.saveAndFlush(
                createEmployee(1, EmployeeRole.DOCTOR, 1L));

        Employee accountant = employeeRepository.saveAndFlush(
                createEmployee(2, EmployeeRole.ACCOUNTANT, 1L));

        assertThat(employeeRepository.findByIdAndRole(
                doctor.getId(), EmployeeRole.DOCTOR))
                .isPresent();

        assertThat(employeeRepository.findByIdAndRole(
                accountant.getId(), EmployeeRole.DOCTOR))
                .isEmpty();
    }

    @Test
    void findByRole_returnsDoctorsWithPagination() {
        employeeRepository.saveAndFlush(
                createEmployee(1, EmployeeRole.DOCTOR, 1L));

        employeeRepository.saveAndFlush(
                createEmployee(2, EmployeeRole.DOCTOR, 1L));

        employeeRepository.saveAndFlush(
                createEmployee(3, EmployeeRole.ACCOUNTANT, 1L));

        Page<Employee> result = employeeRepository.findByRole(
                EmployeeRole.DOCTOR,
                PageRequest.of(0, 1, Sort.by("id")));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getContent().getFirst().getRole())
                .isEqualTo(EmployeeRole.DOCTOR);
    }

    @Test
    void findByClinicIdAndRole_returnsDoctorsFromSelectedClinic() {
        employeeRepository.saveAndFlush(
                createEmployee(1, EmployeeRole.DOCTOR, 1L));

        employeeRepository.saveAndFlush(
                createEmployee(2, EmployeeRole.DOCTOR, 2L));

        employeeRepository.saveAndFlush(
                createEmployee(3, EmployeeRole.ACCOUNTANT, 1L));

        Page<Employee> result =
                employeeRepository.findByClinicIdAndRole(
                        1L, EmployeeRole.DOCTOR,
                        PageRequest.of(0, 20));

        assertThat(result.getContent()).hasSize(1);

        Employee employee = result.getContent().getFirst();

        assertThat(employee.getClinicId()).isEqualTo(1L);
        assertThat(employee.getRole()).isEqualTo(EmployeeRole.DOCTOR);
    }

    @Test
    void findBySpecialization_ignoresCase() {
        employeeRepository.saveAndFlush(
                createEmployee(1, EmployeeRole.DOCTOR, 1L));

        Employee therapist =
                createEmployee(2, EmployeeRole.DOCTOR, 1L);

        therapist.setSpecialization("Therapist");

        employeeRepository.saveAndFlush(therapist);

        Page<Employee> result = employeeRepository
                .findByRoleAndSpecializationContainingIgnoreCase(
                        EmployeeRole.DOCTOR,
                        "SURGEON",
                        PageRequest.of(0, 20));

        assertThat(result.getContent()).hasSize(1);

        assertThat(result.getContent().getFirst().getSpecialization())
                .isEqualTo("Neurosurgeon");
    }

    @Test
    void saveEmployee_duplicateEmail_throwsException() {
        Employee first = employeeRepository.saveAndFlush(
                createEmployee(1, EmployeeRole.DOCTOR, 1L));

        Employee second =
                createEmployee(2, EmployeeRole.DOCTOR, 1L);

        second.setEmail(first.getEmail());

        assertThatThrownBy(() ->
                employeeRepository.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void saveEmployee_duplicatePhone_throwsException() {
        Employee first = employeeRepository.saveAndFlush(
                createEmployee(1, EmployeeRole.DOCTOR, 1L));

        Employee second =
                createEmployee(2, EmployeeRole.DOCTOR, 1L);

        second.setPhone(first.getPhone());

        assertThatThrownBy(() ->
                employeeRepository.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void saveEmployee_duplicateLicense_throwsException() {
        Employee first = employeeRepository.saveAndFlush(
                createEmployee(1, EmployeeRole.DOCTOR, 1L));

        Employee second =
                createEmployee(2, EmployeeRole.DOCTOR, 1L);

        second.setLicenseNumber(first.getLicenseNumber());

        assertThatThrownBy(() ->
                employeeRepository.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void saveEmployees_multipleNullLicenses_allowed() {
        employeeRepository.saveAndFlush(
                createEmployee(1, EmployeeRole.ACCOUNTANT, 1L));

        employeeRepository.saveAndFlush(
                createEmployee(2, EmployeeRole.MANAGER, 1L));

        assertThat(employeeRepository.count()).isEqualTo(2);
    }
}