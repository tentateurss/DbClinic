package ru.tentateursss.employeeservice.mapper;

import lombok.experimental.UtilityClass;
import ru.tentateursss.employeeservice.dto.DoctorDto;
import ru.tentateursss.employeeservice.dto.EmployeeDto;
import ru.tentateursss.employeeservice.dto.NewEmployeeDto;
import ru.tentateursss.employeeservice.entity.Employee;
import ru.tentateursss.employeeservice.enums.EmployeeRole;

@UtilityClass
public class EmployeeMapper {

    public EmployeeDto toDto(Employee employee) {
        if (employee == null) return null;

        boolean isDoctor = employee.getRole() == EmployeeRole.DOCTOR;

        return new EmployeeDto(
                employee.getId(),
                employee.getFullName(),
                employee.getPhone(),
                employee.getEmail(),
                employee.getHireDate(),
                employee.getRole(),
                employee.getClinicId(),
                isDoctor ? employee.getSpecialization() : null,
                isDoctor ? employee.getLicenseNumber() : null
        );
    }

    public Employee toEntity(NewEmployeeDto dto) {
        return Employee.builder()
                .fullName(dto.fullName())
                .phone(dto.phone())
                .email(dto.email())
                .hireDate(dto.hireDate())
                .role(dto.role())
                .clinicId(dto.clinicId())
                .specialization(dto.specialization())
                .licenseNumber(dto.licenseNumber())
                .build();
    }

    public DoctorDto toDoctorDto(Employee employee) {
        if (employee == null) return null;

        return new DoctorDto(
                employee.getId(),
                employee.getFullName(),
                employee.getClinicId(),
                employee.getSpecialization()
        );
    }

    public void updateEntity(Employee employee, NewEmployeeDto dto) {
        employee.setFullName(dto.fullName());
        employee.setPhone(dto.phone());
        employee.setEmail(dto.email());
        employee.setHireDate(dto.hireDate());
        employee.setRole(dto.role());
        employee.setClinicId(dto.clinicId());
        employee.setSpecialization(dto.specialization());
        employee.setLicenseNumber(dto.licenseNumber());
    }

}
