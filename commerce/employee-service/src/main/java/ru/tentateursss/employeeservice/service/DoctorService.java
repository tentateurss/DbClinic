package ru.tentateursss.employeeservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.tentateursss.employeeservice.dto.DoctorDto;

public interface DoctorService {

    DoctorDto getDoctorById(Long id);

    Page<DoctorDto> getAllDoctors(Pageable pageable);

    Page<DoctorDto> getDoctorsByClinicId(Long clinicId, Pageable pageable);

    Page<DoctorDto> getDoctorsBySpecialization(String specialization, Pageable pageable);
}