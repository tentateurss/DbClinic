package ru.tentateursss.clinicservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tentateursss.clinicservice.dto.ClinicDto;
import ru.tentateursss.clinicservice.dto.NewClinicDto;
import ru.tentateursss.clinicservice.entity.Clinic;
import ru.tentateursss.clinicservice.mapper.ClinicMapper;
import ru.tentateursss.clinicservice.repository.ClinicRepository;
import ru.tentateursss.shared.exception.ConflictException;
import ru.tentateursss.shared.exception.NotFoundException;
import ru.tentateursss.shared.util.Utils;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ClinicServiceImpl implements ClinicService {
    private final ClinicRepository clinicRepository;

    @Override
    @Transactional
    public ClinicDto createClinic(NewClinicDto dto) {
        if (clinicRepository.existsByInn(dto.inn())) {
            throw new ConflictException("Клиника с ИНН " + dto.inn() + " уже существует");
        }

        Clinic clinic = ClinicMapper.toEntity(dto);

        clinic.setClinicCode(Utils.generateTemporaryClinicCode());
        Clinic savedClinic = clinicRepository.save(clinic);

        String clinicCode = Utils.generateClinicCode(savedClinic.getName(), savedClinic.getId());
        savedClinic.setClinicCode(clinicCode);
        Clinic updatedClinic = clinicRepository.save(savedClinic);

        log.info("Создана клиника с ID: {}, Code: {}, Name: {}",
                updatedClinic.getId(), updatedClinic.getClinicCode(), updatedClinic.getName());

        return ClinicMapper.toDto(updatedClinic);
    }

    @Override
    @Transactional
    public ClinicDto updateClinic(Long id, NewClinicDto dto) {
        Clinic clinic = clinicRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Клиника с ID " + id + " не найдена"));

        if (!clinic.getInn().equals(dto.inn()) && clinicRepository.existsByInn(dto.inn())) {

            throw new ConflictException("Клиника с ИНН " + dto.inn() + " уже существует");
        }

        ClinicMapper.updateEntity(clinic, dto);
        Clinic updatedClinic = clinicRepository.save(clinic);

        log.info("Обновлена клиника с ID: {}, Name: {}", updatedClinic.getId(), updatedClinic.getName());

        return ClinicMapper.toDto(updatedClinic);
    }

    @Override
    @Transactional
    public void deleteClinic(Long id) {
        Clinic clinic = clinicRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Клиника с ID " + id + " не найдена"));

        clinicRepository.delete(clinic);
        log.info("Клиника с ID: {} Name: {} удалена", clinic.getId(), clinic.getName());
    }

    @Override
    public ClinicDto getClinic(Long id) {
        Clinic clinic = clinicRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Клиника с ID " + id + " не найдена"));

        log.debug("Получение клиники с ID: {}", id);
        return ClinicMapper.toDto(clinic);
    }

    @Override
    public Page<ClinicDto> getAllClinics(Pageable pageable) {
        log.debug("Получение всех клиник (страница {}, размер {})",
                pageable.getPageNumber(), pageable.getPageSize());
        return clinicRepository.findAll(pageable).map(ClinicMapper::toDto);
    }

    @Override
    public boolean existsById(Long clinicId) {
        return clinicRepository.existsById(clinicId);
    }
}
