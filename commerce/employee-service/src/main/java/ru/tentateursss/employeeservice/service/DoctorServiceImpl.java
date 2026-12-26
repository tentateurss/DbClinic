package ru.tentateursss.employeeservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tentateursss.employeeservice.client.ClinicClient;
import ru.tentateursss.employeeservice.dto.DoctorDto;
import ru.tentateursss.employeeservice.entity.Employee;
import ru.tentateursss.employeeservice.enums.EmployeeRole;
import ru.tentateursss.employeeservice.mapper.EmployeeMapper;
import ru.tentateursss.employeeservice.repository.EmployeeRepository;
import ru.tentateursss.shared.exception.NotFoundException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorServiceImpl implements DoctorService {

    private final EmployeeRepository employeeRepository;
    private final ClinicClient clinicClient;

    @Override
    public DoctorDto getDoctorById(Long id) {
        Employee doctor = employeeRepository.findByIdAndRole(id, EmployeeRole.DOCTOR)
                .orElseThrow(() -> new NotFoundException(
                        "Врач с ID " + id + " не найден"));

        return EmployeeMapper.toDoctorDto(doctor);
    }

    @Override
    public Page<DoctorDto> getAllDoctors(Pageable pageable) {
        return employeeRepository.findByRole(EmployeeRole.DOCTOR, pageable).map(EmployeeMapper::toDoctorDto);
    }

    @Override
    public Page<DoctorDto> getDoctorsByClinicId(Long clinicId, Pageable pageable) {

        if (!clinicClient.existsById(clinicId)) {
            throw new NotFoundException("Клиника с ID " + clinicId + " не найдена");
        }

        return employeeRepository.findByClinicIdAndRole(clinicId, EmployeeRole.DOCTOR, pageable).map(EmployeeMapper::toDoctorDto);
    }

    @Override
    public Page<DoctorDto> getDoctorsBySpecialization(String specialization, Pageable pageable) {

        return employeeRepository.findByRoleAndSpecializationContainingIgnoreCase(EmployeeRole.DOCTOR, specialization, pageable)
                .map(EmployeeMapper::toDoctorDto);
    }
}