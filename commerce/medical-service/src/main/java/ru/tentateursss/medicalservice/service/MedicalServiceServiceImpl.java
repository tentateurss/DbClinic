package ru.tentateursss.medicalservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tentateursss.medicalservice.client.ClinicClient;
import ru.tentateursss.medicalservice.dto.MedicalServiceDto;
import ru.tentateursss.medicalservice.dto.MedicalServiceInternalDto;
import ru.tentateursss.medicalservice.dto.NewMedicalServiceDto;
import ru.tentateursss.medicalservice.entity.MedicalService;
import ru.tentateursss.medicalservice.mapper.MedicalServiceMapper;
import ru.tentateursss.medicalservice.repository.MedicalServiceRepository;
import ru.tentateursss.shared.exception.NotFoundException;
import ru.tentateursss.shared.exception.ValidateException;

import java.math.BigDecimal;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedicalServiceServiceImpl implements MedicalServiceService {

    private final MedicalServiceRepository medicalServiceRepository;
    private final ClinicClient clinicClient;

    @Override
    @Transactional
    public MedicalServiceDto createMedicalService(NewMedicalServiceDto dto) {

        validateClinic(dto.clinicId());

        MedicalService entity = MedicalServiceMapper.toEntity(dto);
        MedicalService saved = medicalServiceRepository.save(entity);

        log.info("Медицинская услуга создана: id={}", saved.getId());

        return MedicalServiceMapper.toDto(saved);
    }

    @Override
    @Transactional
    public MedicalServiceDto updateMedicalService(Long id, NewMedicalServiceDto dto) {

        MedicalService entity = findById(id);

        if (!Objects.equals(entity.getClinicId(), dto.clinicId())) {
            validateClinic(dto.clinicId());
        }

        MedicalServiceMapper.updateEntity(entity, dto);

        MedicalService updated = medicalServiceRepository.save(entity);

        log.info("Медицинская услуга обновлена: id={}", updated.getId());

        return MedicalServiceMapper.toDto(updated);
    }

    @Override
    @Transactional
    public void deleteMedicalService(Long id) {

        MedicalService entity = findById(id);

        medicalServiceRepository.delete(entity);

        log.info("Медицинская услуга удалена: id={}", id);
    }

    @Override
    public MedicalServiceDto getMedicalServiceById(Long id) {
        return MedicalServiceMapper.toDto(findById(id));
    }

    @Override
    public Page<MedicalServiceDto> getAllMedicalServices(Pageable pageable) {
        return medicalServiceRepository.findAll(pageable).map(MedicalServiceMapper::toDto);
    }

    @Override
    public Page<MedicalServiceDto> getMedicalServicesByClinicId(Long clinicId, Pageable pageable) {

        validateClinic(clinicId);

        return medicalServiceRepository.findByClinicId(clinicId, pageable).map(MedicalServiceMapper::toDto);
    }

    @Override
    public Page<MedicalServiceDto> getMedicalServicesByTitle(String title, Pageable pageable) {
        return medicalServiceRepository.findByTitleContainingIgnoreCase(title, pageable).map(MedicalServiceMapper::toDto);
    }

    @Override
    public Page<MedicalServiceDto> getMedicalServicesByClinicIdAndTitle(Long clinicId, String title, Pageable pageable) {

        validateClinic(clinicId);

        return medicalServiceRepository.findByClinicIdAndTitleContainingIgnoreCase(clinicId, title, pageable)
                .map(MedicalServiceMapper::toDto);
    }

    @Override
    public Page<MedicalServiceDto> getMedicalServicesByCostBetween(BigDecimal minCost, BigDecimal maxCost,
            Pageable pageable) {

        validateCostRange(minCost, maxCost);

        return medicalServiceRepository.findByCostBetween(minCost, maxCost, pageable)
                .map(MedicalServiceMapper::toDto);
    }

    @Override
    public MedicalServiceInternalDto getInternalMedicalServiceById(Long id) {

        return MedicalServiceMapper.toInternalDto(findById(id));
    }

    @Override
    public boolean existsById(Long id) {
        return medicalServiceRepository.existsById(id);
    }

    @Override
    public boolean existsByClinicId(Long clinicId) {
        return medicalServiceRepository.existsByClinicId(clinicId);
    }

    @Override
    public long countByClinicId(Long clinicId) {
        return medicalServiceRepository.countByClinicId(clinicId);
    }

    private MedicalService findById(Long id) {
        return medicalServiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Медицинская услуга не найдена: " + id));
    }

    private void validateClinic(Long clinicId) {

        if (!clinicClient.existsById(clinicId)) {
            throw new NotFoundException("Клиника не найдена: " + clinicId);
        }
    }

    private void validateCostRange(
            BigDecimal minCost, BigDecimal maxCost) {

        if (minCost == null || maxCost == null) {
            throw new ValidateException("Стоимость услуги не может быть null");
        }

        if (minCost.signum() < 0 || maxCost.signum() < 0) {
            throw new ValidateException("Стоимость услуги не может быть отрицательной");
        }

        if (minCost.compareTo(maxCost) > 0) {
            throw new ValidateException("Меньшая сумма не может быть больше максимальной");
        }
    }
}