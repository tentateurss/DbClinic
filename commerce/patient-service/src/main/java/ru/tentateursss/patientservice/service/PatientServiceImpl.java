package ru.tentateursss.patientservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tentateursss.patientservice.client.ClinicClient;
import ru.tentateursss.patientservice.dto.NewPatientDto;
import ru.tentateursss.patientservice.dto.PatientDto;
import ru.tentateursss.patientservice.dto.PatientInternalDto;
import ru.tentateursss.patientservice.entity.Patient;
import ru.tentateursss.patientservice.mapper.PatientMapper;
import ru.tentateursss.patientservice.repository.PatientRepository;
import ru.tentateursss.shared.exception.ConflictException;
import ru.tentateursss.shared.exception.NotFoundException;
import ru.tentateursss.shared.util.Utils;

import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final ClinicClient clinicClient;

    @Override
    @Transactional
    public PatientDto createPatient(NewPatientDto dto) {

        if (patientRepository.existsByPhone(dto.phone())) {
            throw new ConflictException("Клиент с данным номером уже существует");
        }

        if (patientRepository.existsByEmail(dto.email())) {
            throw new ConflictException("Клиент с таким Email уже существует");
        }

        validateClinic(dto.clinicId());

        Patient patient = PatientMapper.toEntity(dto);
        patient.setFullName(Utils.splitBio(dto.fullName()));
        patient.setMedicalCardNumber(generateMedicalCardNumber());

        Patient savedPatient = patientRepository.save(patient);

        log.info("Создан пациент с ID: {}", savedPatient.getId());

        return PatientMapper.toDto(savedPatient);
    }

    @Override
    @Transactional
    public PatientDto updatePatient(Long id, NewPatientDto dto) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пациент с ID " + id + " не найден"));

        if (!Objects.equals(patient.getPhone(), dto.phone()) && patientRepository.existsByPhone(dto.phone())) {
            throw new ConflictException("Пациент с таким телефоном уже существует");
        }

        if (!Objects.equals(patient.getEmail(), dto.email()) && patientRepository.existsByEmail(dto.email())) {
            throw new ConflictException("Пациент с таким email уже существует");
        }

        if (!Objects.equals(patient.getClinicId(), dto.clinicId())) {
            validateClinic(dto.clinicId());
        }

        PatientMapper.updateEntity(patient, dto);
        patient.setFullName(Utils.splitBio(dto.fullName()));

        Patient savedPatient = patientRepository.save(patient);

        log.info("Обновлён пациент с ID: {}", savedPatient.getId());

        return PatientMapper.toDto(savedPatient);
    }

    @Override
    @Transactional
    public void deletePatient(Long id) {
        Patient patient = patientRepository.findById(id).orElseThrow(() -> new NotFoundException(
                        "Пациент с ID " + id + " не найден"));

        patientRepository.delete(patient);

        log.info("Пациент с ID: {} удален", patient.getId());
    }

    @Override
    public PatientDto getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пациент с ID " + id + " не найден"));

        return PatientMapper.toDto(patient);
    }

    @Override
    public PatientDto getPatientByPhone(String phone) {
        Patient patient = patientRepository.findByPhone(phone)
                .orElseThrow(() -> new NotFoundException("Пациент с указанным номером не найден"));

        return PatientMapper.toDto(patient);
    }

    @Override
    public PatientDto getPatientByEmail(String email) {
        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Пациент с указанным Email не найден"));

        return PatientMapper.toDto(patient);
    }

    @Override
    public PatientDto getPatientByMedicalCardNumber(String medicalCardNumber) {
        Patient patient = patientRepository.findByMedicalCardNumber(medicalCardNumber)
                .orElseThrow(() -> new NotFoundException("Пациент с указанной мед. картой не найден"));

        return PatientMapper.toDto(patient);
    }

    @Override
    public Page<PatientDto> getAllPatients(Pageable pageable) {

        return patientRepository.findAll(pageable).map(PatientMapper::toDto);
    }

    @Override
    public Page<PatientDto> getPatientsByClinicId(Long clinicId, Pageable pageable) {

        validateClinic(clinicId);

        return patientRepository.findByClinicId(clinicId, pageable).map(PatientMapper::toDto);
    }

    @Override
    public Page<PatientDto> getPatientsByFullName(String fullName, Pageable pageable) {

        return patientRepository.findByFullNameContainingIgnoreCase(fullName, pageable).map(PatientMapper::toDto);
    }

    @Override
    public boolean existsById(Long id) {
        return patientRepository.existsById(id);
    }

    @Override
    public boolean existsByClinicId(Long clinicId) {
        return patientRepository.existsByClinicId(clinicId);
    }

    @Override
    public long countByClinicId(Long clinicId) {
        return patientRepository.countByClinicId(clinicId);
    }

    @Override
    public PatientInternalDto getInternalPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Пациент с ID " + id + " не найден"));

        return PatientMapper.toInternalDto(patient);
    }

    private void validateClinic(Long clinicId) {
        if (!clinicClient.existsById(clinicId)) {
            throw new NotFoundException("Клиника с ID " + clinicId + " не найдена");
        }
    }

    private String generateMedicalCardNumber() {
        String medicalCardNumber;

        do {
            medicalCardNumber = "MC-" + UUID.randomUUID();
        } while (patientRepository.existsByMedicalCardNumber(medicalCardNumber));

        return medicalCardNumber;
    }
}
