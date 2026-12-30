package ru.tentateursss.medicalservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.tentateursss.medicalservice.client.ClinicClient;
import ru.tentateursss.medicalservice.dto.MedicalServiceDto;
import ru.tentateursss.medicalservice.dto.MedicalServiceInternalDto;
import ru.tentateursss.medicalservice.dto.NewMedicalServiceDto;
import ru.tentateursss.medicalservice.entity.MedicalService;
import ru.tentateursss.medicalservice.repository.MedicalServiceRepository;
import ru.tentateursss.shared.exception.NotFoundException;
import ru.tentateursss.shared.exception.ValidateException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicalServiceServiceImplTest {

    @Mock
    private MedicalServiceRepository medicalServiceRepository;

    @Mock
    private ClinicClient clinicClient;

    @InjectMocks
    private MedicalServiceServiceImpl medicalServiceService;

    private MedicalService medicalService;
    private NewMedicalServiceDto newMedicalServiceDto;
    private Pageable pageable;

    @BeforeEach
    void setUp() {

        medicalService = MedicalService.builder()
                .id(1L)
                .title("Therapist consultation")
                .description("Primary consultation")
                .cost(new BigDecimal("1500.50"))
                .durationMinutes(30)
                .clinicId(1L)
                .build();

        newMedicalServiceDto = new NewMedicalServiceDto(
                "Therapist consultation",
                "Primary consultation",
                new BigDecimal("1500.50"),
                30,
                1L
        );

        pageable = PageRequest.of(0, 20);
    }

    // CREATE

    @Test
    void createMedicalServiceSuccess() {

        when(clinicClient.existsById(1L)).thenReturn(true);

        when(medicalServiceRepository.save(any(MedicalService.class)))
                .thenAnswer(invocation -> {
                    MedicalService entity = invocation.getArgument(0);
                    entity.setId(1L);
                    return entity;
                });

        MedicalServiceDto result = medicalServiceService
                .createMedicalService(newMedicalServiceDto);

        assertEquals(1L, result.id());
        assertEquals(newMedicalServiceDto.title(), result.title());
        assertEquals(newMedicalServiceDto.description(), result.description());
        assertEquals(newMedicalServiceDto.cost(), result.cost());
        assertEquals(30, result.durationMinutes());
        assertEquals(1L, result.clinicId());

        verify(clinicClient).existsById(1L);
        verify(medicalServiceRepository).save(any(MedicalService.class));
    }

    @Test
    void createMedicalServiceClinicNotFound() {

        when(clinicClient.existsById(1L)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
                medicalServiceService.createMedicalService(
                        newMedicalServiceDto));

        verifyNoInteractions(medicalServiceRepository);
    }

    // UPDATE

    @Test
    void updateMedicalServiceWithoutClinicChange() {

        NewMedicalServiceDto updatedDto = new NewMedicalServiceDto(
                "Updated consultation",
                "Extended consultation",
                new BigDecimal("1800.99"),
                45,
                1L
        );

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.of(medicalService));

        when(medicalServiceRepository.save(medicalService))
                .thenReturn(medicalService);

        MedicalServiceDto result = medicalServiceService
                .updateMedicalService(1L, updatedDto);

        assertEquals(1L, result.id());
        assertEquals(updatedDto.title(), result.title());
        assertEquals(updatedDto.description(), result.description());
        assertEquals(updatedDto.cost(), result.cost());
        assertEquals(45, result.durationMinutes());
        assertEquals(1L, result.clinicId());

        verifyNoInteractions(clinicClient);
        verify(medicalServiceRepository).save(medicalService);
    }

    @Test
    void updateMedicalServiceWithClinicChange() {

        NewMedicalServiceDto updatedDto = new NewMedicalServiceDto(
                "Therapist consultation",
                "Primary consultation",
                new BigDecimal("1500.50"),
                30,
                2L
        );

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.of(medicalService));

        when(clinicClient.existsById(2L)).thenReturn(true);

        when(medicalServiceRepository.save(medicalService))
                .thenReturn(medicalService);

        MedicalServiceDto result = medicalServiceService
                .updateMedicalService(1L, updatedDto);

        assertEquals(2L, result.clinicId());

        verify(clinicClient).existsById(2L);
        verify(medicalServiceRepository).save(medicalService);
    }

    @Test
    void updateMedicalServiceClinicNotFound() {

        NewMedicalServiceDto updatedDto = new NewMedicalServiceDto(
                "Therapist consultation",
                null,
                new BigDecimal("1500.50"),
                30,
                999L
        );

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.of(medicalService));

        when(clinicClient.existsById(999L)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
                medicalServiceService.updateMedicalService(1L, updatedDto));

        assertEquals(1L, medicalService.getClinicId());

        verify(medicalServiceRepository, never())
                .save(any(MedicalService.class));
    }

    @Test
    void updateMedicalServiceNotFound() {

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                medicalServiceService.updateMedicalService(
                        1L, newMedicalServiceDto));

        verifyNoInteractions(clinicClient);

        verify(medicalServiceRepository, never())
                .save(any(MedicalService.class));
    }

    // DELETE

    @Test
    void deleteMedicalServiceSuccess() {

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.of(medicalService));

        medicalServiceService.deleteMedicalService(1L);

        verify(medicalServiceRepository).delete(medicalService);
        verifyNoInteractions(clinicClient);
    }

    @Test
    void deleteMedicalServiceNotFound() {

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                medicalServiceService.deleteMedicalService(1L));

        verify(medicalServiceRepository, never())
                .delete(any(MedicalService.class));
    }

    // GET BY ID

    @Test
    void getMedicalServiceByIdSuccess() {

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.of(medicalService));

        MedicalServiceDto result = medicalServiceService
                .getMedicalServiceById(1L);

        assertEquals(1L, result.id());
        assertEquals(medicalService.getTitle(), result.title());
        assertEquals(medicalService.getCost(), result.cost());

        verifyNoInteractions(clinicClient);
    }

    @Test
    void getMedicalServiceByIdNotFound() {

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                medicalServiceService.getMedicalServiceById(1L));
    }

    // GET ALL

    @Test
    void getAllMedicalServicesSuccess() {

        when(medicalServiceRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(medicalService)));

        Page<MedicalServiceDto> result = medicalServiceService
                .getAllMedicalServices(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().id());

        verifyNoInteractions(clinicClient);
    }

    @Test
    void getAllMedicalServicesEmpty() {

        when(medicalServiceRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        Page<MedicalServiceDto> result = medicalServiceService
                .getAllMedicalServices(pageable);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    // GET BY CLINIC

    @Test
    void getMedicalServicesByClinicIdSuccess() {

        when(clinicClient.existsById(1L)).thenReturn(true);

        when(medicalServiceRepository.findByClinicId(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(medicalService)));

        Page<MedicalServiceDto> result = medicalServiceService
                .getMedicalServicesByClinicId(1L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().clinicId());
    }

    @Test
    void getMedicalServicesByClinicIdNotFound() {

        when(clinicClient.existsById(999L)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
                medicalServiceService.getMedicalServicesByClinicId(
                        999L, pageable));

        verifyNoInteractions(medicalServiceRepository);
    }

    // SEARCH BY TITLE

    @Test
    void getMedicalServicesByTitleSuccess() {

        when(medicalServiceRepository
                .findByTitleContainingIgnoreCase("consultation", pageable))
                .thenReturn(new PageImpl<>(List.of(medicalService)));

        Page<MedicalServiceDto> result = medicalServiceService
                .getMedicalServicesByTitle("consultation", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(medicalService.getTitle(),
                result.getContent().getFirst().title());

        verifyNoInteractions(clinicClient);
    }

    // SEARCH BY CLINIC AND TITLE

    @Test
    void getMedicalServicesByClinicIdAndTitleSuccess() {

        when(clinicClient.existsById(1L)).thenReturn(true);

        when(medicalServiceRepository
                .findByClinicIdAndTitleContainingIgnoreCase(
                        1L, "consultation", pageable))
                .thenReturn(new PageImpl<>(List.of(medicalService)));

        Page<MedicalServiceDto> result = medicalServiceService
                .getMedicalServicesByClinicIdAndTitle(
                        1L, "consultation", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().clinicId());
    }

    @Test
    void getMedicalServicesByClinicIdAndTitleClinicNotFound() {

        when(clinicClient.existsById(999L)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
                medicalServiceService.getMedicalServicesByClinicIdAndTitle(
                        999L, "consultation", pageable));

        verifyNoInteractions(medicalServiceRepository);
    }

    // COST FILTER

    @Test
    void getMedicalServicesByCostBetweenSuccess() {

        BigDecimal minCost = new BigDecimal("1000");
        BigDecimal maxCost = new BigDecimal("2000");

        when(medicalServiceRepository.findByCostBetween(
                minCost, maxCost, pageable))
                .thenReturn(new PageImpl<>(List.of(medicalService)));

        Page<MedicalServiceDto> result = medicalServiceService
                .getMedicalServicesByCostBetween(
                        minCost, maxCost, pageable);

        assertEquals(1, result.getTotalElements());

        assertEquals(new BigDecimal("1500.50"),
                result.getContent().getFirst().cost());

        verifyNoInteractions(clinicClient);
    }

    @Test
    void getMedicalServicesByCostBetweenInvalidRange() {

        assertThrows(ValidateException.class, () ->
                medicalServiceService.getMedicalServicesByCostBetween(
                        new BigDecimal("5000"),
                        new BigDecimal("1000"),
                        pageable));

        verifyNoInteractions(medicalServiceRepository);
    }

    @Test
    void getMedicalServicesByCostBetweenNegativeMin() {

        assertThrows(ValidateException.class, () ->
                medicalServiceService.getMedicalServicesByCostBetween(
                        new BigDecimal("-100"),
                        new BigDecimal("5000"),
                        pageable));

        verifyNoInteractions(medicalServiceRepository);
    }

    @Test
    void getMedicalServicesByCostBetweenNegativeMax() {

        assertThrows(ValidateException.class, () ->
                medicalServiceService.getMedicalServicesByCostBetween(
                        BigDecimal.ZERO,
                        new BigDecimal("-100"),
                        pageable));

        verifyNoInteractions(medicalServiceRepository);
    }

    @Test
    void getMedicalServicesByCostBetweenNullMin() {

        assertThrows(ValidateException.class, () ->
                medicalServiceService.getMedicalServicesByCostBetween(
                        null,
                        new BigDecimal("5000"),
                        pageable));

        verifyNoInteractions(medicalServiceRepository);
    }

    @Test
    void getMedicalServicesByCostBetweenNullMax() {

        assertThrows(ValidateException.class, () ->
                medicalServiceService.getMedicalServicesByCostBetween(
                        BigDecimal.ZERO,
                        null,
                        pageable));

        verifyNoInteractions(medicalServiceRepository);
    }

    @Test
    void getMedicalServicesByCostBetweenEqualValues() {

        BigDecimal cost = new BigDecimal("1500.50");

        when(medicalServiceRepository.findByCostBetween(
                cost, cost, pageable))
                .thenReturn(new PageImpl<>(List.of(medicalService)));

        Page<MedicalServiceDto> result = medicalServiceService
                .getMedicalServicesByCostBetween(cost, cost, pageable);

        assertEquals(1, result.getTotalElements());
    }

    // INTERNAL DTO

    @Test
    void getInternalMedicalServiceByIdSuccess() {

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.of(medicalService));

        MedicalServiceInternalDto result = medicalServiceService
                .getInternalMedicalServiceById(1L);

        assertEquals(1L, result.id());
        assertEquals(1L, result.clinicId());
        assertEquals(new BigDecimal("1500.50"), result.cost());
        assertEquals(30, result.durationMinutes());

        verifyNoInteractions(clinicClient);
    }

    @Test
    void getInternalMedicalServiceByIdNotFound() {

        when(medicalServiceRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                medicalServiceService.getInternalMedicalServiceById(1L));
    }

    // EXISTS

    @Test
    void existsByIdTrue() {

        when(medicalServiceRepository.existsById(1L))
                .thenReturn(true);

        assertTrue(medicalServiceService.existsById(1L));

        verifyNoInteractions(clinicClient);
    }

    @Test
    void existsByIdFalse() {

        when(medicalServiceRepository.existsById(999L))
                .thenReturn(false);

        assertFalse(medicalServiceService.existsById(999L));
    }

    @Test
    void existsByClinicIdTrue() {

        when(medicalServiceRepository.existsByClinicId(1L))
                .thenReturn(true);

        assertTrue(medicalServiceService.existsByClinicId(1L));

        verifyNoInteractions(clinicClient);
    }

    @Test
    void existsByClinicIdFalse() {

        when(medicalServiceRepository.existsByClinicId(999L))
                .thenReturn(false);

        assertFalse(medicalServiceService.existsByClinicId(999L));
    }

    // COUNT

    @Test
    void countByClinicIdSuccess() {

        when(medicalServiceRepository.countByClinicId(1L))
                .thenReturn(3L);

        assertEquals(3L, medicalServiceService.countByClinicId(1L));

        verifyNoInteractions(clinicClient);
    }

    @Test
    void countByClinicIdZero() {

        when(medicalServiceRepository.countByClinicId(999L))
                .thenReturn(0L);

        assertEquals(0L, medicalServiceService.countByClinicId(999L));
    }
}