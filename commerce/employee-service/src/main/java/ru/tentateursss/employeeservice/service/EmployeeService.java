package ru.tentateursss.employeeservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.tentateursss.employeeservice.dto.EmployeeDto;
import ru.tentateursss.employeeservice.dto.NewEmployeeDto;
import ru.tentateursss.employeeservice.enums.EmployeeRole;

public interface EmployeeService {

    EmployeeDto createEmployee(NewEmployeeDto dto);

    EmployeeDto updateEmployee(Long id, NewEmployeeDto dto);

    void deleteEmployee(Long id);

    EmployeeDto getEmployeeById(Long id);

    Page<EmployeeDto> getAllEmployees(Pageable pageable);

    Page<EmployeeDto> getEmployeesByClinicId(Long clinicId, Pageable pageable);

    Page<EmployeeDto> getEmployeesByRole(EmployeeRole role, Pageable pageable);

    Page<EmployeeDto> getEmployeesByClinicIdAndRole(Long clinicId, EmployeeRole role, Pageable pageable);

    Page<EmployeeDto> getEmployeesBySpecializationContainingIgnoreCase(String specialization, Pageable pageable);



    boolean existsById(Long id);

    boolean existsByClinicId(Long clinicId);
}