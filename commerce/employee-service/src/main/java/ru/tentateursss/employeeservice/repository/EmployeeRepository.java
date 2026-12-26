package ru.tentateursss.employeeservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tentateursss.employeeservice.entity.Employee;
import ru.tentateursss.employeeservice.enums.EmployeeRole;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Page<Employee> findByClinicId(Long clinicId, Pageable pageable);

    Page<Employee> findByRole(EmployeeRole role, Pageable pageable);

    Page<Employee> findByClinicIdAndRole(Long clinicId, EmployeeRole role, Pageable pageable);

    Page<Employee> findBySpecializationContainingIgnoreCase(String specialization, Pageable pageable);

    Optional<Employee> findByIdAndRole(Long id, EmployeeRole role);

    Page<Employee> findByRoleAndSpecializationContainingIgnoreCase(EmployeeRole role, String specialization, Pageable pageable);

    Optional<Employee> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByClinicId(Long clinicId);
}
