package ru.tentateursss.employeeservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tentateursss.employeeservice.client.ClinicClient;
import ru.tentateursss.employeeservice.dto.EmployeeDto;
import ru.tentateursss.employeeservice.dto.NewEmployeeDto;
import ru.tentateursss.employeeservice.entity.Employee;
import ru.tentateursss.employeeservice.enums.EmployeeRole;
import ru.tentateursss.employeeservice.mapper.EmployeeMapper;
import ru.tentateursss.employeeservice.repository.EmployeeRepository;
import ru.tentateursss.shared.exception.ConflictException;
import ru.tentateursss.shared.exception.NotFoundException;
import ru.tentateursss.shared.exception.ValidateException;
import ru.tentateursss.shared.util.Utils;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final ClinicClient clinicClient;


    @Override
    @Transactional
    public EmployeeDto createEmployee(NewEmployeeDto dto) {
        validateEmployeeRole(dto);

        if (employeeRepository.existsByEmail(dto.email())) {
            throw new ConflictException("Сотрудник с такой почтой уже существует");
        }

        if (employeeRepository.existsByPhone(dto.phone())) {
            throw new ConflictException("Сотрудник с таким номером телефона уже существует");
        }

        if (dto.licenseNumber() != null && employeeRepository.existsByLicenseNumber(dto.licenseNumber())) {
            throw new ConflictException("Сотрудник с таким номером лицензии уже существует");
        }

        validateClinic(dto.clinicId());

        Employee employee = EmployeeMapper.toEntity(dto);
        employee.setFullName(Utils.splitBio(dto.fullName()));

        Employee savedEmployee = employeeRepository.save(employee);

        log.info("Создан сотрудник с ID: {} для клиники с ID: {}", savedEmployee.getId(), savedEmployee.getClinicId());

        return EmployeeMapper.toDto(savedEmployee);
    }

    @Override
    @Transactional
    public EmployeeDto updateEmployee(Long id, NewEmployeeDto dto) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Сотрудник с ID " + id + " не найден"));

        validateEmployeeRole(dto);

        if (!Objects.equals(employee.getEmail(), dto.email()) && employeeRepository.existsByEmail(dto.email())) {
            throw new ConflictException("Сотрудник с такой почтой уже существует");
        }

        if (!Objects.equals(employee.getPhone(), dto.phone()) && employeeRepository.existsByPhone(dto.phone())) {
            throw new ConflictException("Сотрудник с таким номером телефона уже существует");
        }

        if (dto.licenseNumber() != null && !Objects.equals(employee.getLicenseNumber(), dto.licenseNumber()) &&
                employeeRepository.existsByLicenseNumber(dto.licenseNumber())) {
            throw new ConflictException("Сотрудник с таким номером лицензии уже существует");
        }

        validateClinic(dto.clinicId());

        EmployeeMapper.updateEntity(employee, dto);
        employee.setFullName(Utils.splitBio(dto.fullName()));

        Employee updatedEmployee = employeeRepository.save(employee);

        log.info("Обновлен сотрудник с ID: {}", updatedEmployee.getId());

        return EmployeeMapper.toDto(updatedEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee newEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Сотрудник не найден"));

        employeeRepository.delete(newEmployee);
        log.info("Удален сотрудник с ID: {}", id);
    }

    @Override
    public EmployeeDto getEmployeeById(Long id) {
        Employee newEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Сотрудник не найден"));


        return EmployeeMapper.toDto(newEmployee);
    }

    @Override
    public Page<EmployeeDto> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable).map(EmployeeMapper::toDto);
    }

    @Override
    public Page<EmployeeDto> getEmployeesByClinicId(Long clinicId, Pageable pageable) {
        validateClinic(clinicId);
        return employeeRepository.findByClinicId(clinicId, pageable).map(EmployeeMapper::toDto);
    }

    @Override
    public Page<EmployeeDto> getEmployeesByRole(EmployeeRole role, Pageable pageable) {
        return employeeRepository.findByRole(role, pageable).map(EmployeeMapper::toDto);
    }

    @Override
    public Page<EmployeeDto> getEmployeesByClinicIdAndRole(Long clinicId, EmployeeRole role, Pageable pageable) {

        validateClinic(clinicId);

        return employeeRepository.findByClinicIdAndRole(clinicId, role, pageable).map(EmployeeMapper::toDto);
    }

    @Override
    public Page<EmployeeDto> getEmployeesBySpecializationContainingIgnoreCase(String specialization, Pageable pageable) {
        return employeeRepository.findBySpecializationContainingIgnoreCase(specialization, pageable).map(EmployeeMapper::toDto);
    }

    @Override
    public boolean existsById(Long id) {
        return employeeRepository.existsById(id);
    }

    @Override
    public boolean existsByClinicId(Long clinicId) {
        return employeeRepository.existsByClinicId(clinicId);
    }

    private void validateClinic(Long clinicId) {
        if (!clinicClient.existsById(clinicId)) {
            throw new NotFoundException("Клиника с ID " + clinicId + " не найдена");
        }
    }

    private void validateEmployeeRole(NewEmployeeDto dto) {
        if (dto.role() == EmployeeRole.DOCTOR) {

            if (dto.specialization() == null || dto.specialization().isBlank()) {
                throw new ValidateException("Специализация врача обязательна");
            }

            if (dto.licenseNumber() == null || dto.licenseNumber().isBlank()) {
                throw new ValidateException("Номер лицензии врача обязателен");
            }
        } else {

            if (dto.specialization() != null || dto.licenseNumber() != null) {
                throw new ValidateException("Специализация и номер лицензии доступны только врачам");
            }
        }
    }
}
