package ru.tentateursss.clinicservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ru.tentateursss.clinicservice.dto.ClinicDto;
import ru.tentateursss.clinicservice.dto.NewClinicDto;
import ru.tentateursss.clinicservice.entity.Clinic;
import ru.tentateursss.clinicservice.repository.ClinicRepository;
import ru.tentateursss.shared.exception.ConflictException;
import ru.tentateursss.shared.exception.NotFoundException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClinicServiceImplTest {

    @Mock
    private ClinicRepository clinicRepository;

    @InjectMocks
    private ClinicServiceImpl clinicService;

    private Clinic clinic;
    private NewClinicDto newClinicDto;

    @BeforeEach
    void setUp() {
        clinic = Clinic.builder()
                .id(1L)
                .clinicCode("TC-1")
                .name("Test Clinic")
                .address("Test Street 1")
                .phone("+78008008080")
                .email("info@clinic.ru")
                .inn("123456789012")
                .build();
        newClinicDto = new NewClinicDto("Test Clinic", "Test Street 1",
                "+78008008080", "info@clinic.ru", "123456789012");
    }

    @Test
    void createClinicSuccess() {
        when(clinicRepository.existsByInn(newClinicDto.inn())).thenReturn(false);
        when(clinicRepository.save(any(Clinic.class))).thenAnswer(invocation -> {
            Clinic entity = invocation.getArgument(0);
            if (entity.getId() == null) {
                entity.setId(1L);
            }
            return entity;
        });

        ClinicDto result = clinicService.createClinic(newClinicDto);

        assertEquals(1L, result.id());
        assertEquals("Test Clinic", result.name());
        assertEquals("123456789012", result.inn());
        assertEquals("TC-1", result.clinicCode());
        verify(clinicRepository).existsByInn(newClinicDto.inn());
        verify(clinicRepository, times(2)).save(any(Clinic.class));
    }

    @Test
    void createClinicThrowsConflictExceptionWhenInnExists() {
        when(clinicRepository.existsByInn(newClinicDto.inn())).thenReturn(true);

        assertThrows(ConflictException.class, () -> clinicService.createClinic(newClinicDto));

        verify(clinicRepository, never()).save(any(Clinic.class));
    }

    @Test
    void getClinicSuccess() {
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));

        ClinicDto result = clinicService.getClinic(1L);

        assertEquals(1L, result.id());
        assertEquals("Test Clinic", result.name());
        verify(clinicRepository).findById(1L);
    }

    @Test
    void getClinicThrowsNotFoundExceptionWhenNotExists() {
        when(clinicRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clinicService.getClinic(999L));
        verify(clinicRepository).findById(999L);
    }

    @Test
    void updateClinicSuccess() {
        NewClinicDto updateDto = new NewClinicDto("Updated Clinic", "New Street 10",
                "+78008008081", "new@clinic.ru", "123456789012");
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));
        when(clinicRepository.save(any(Clinic.class))).thenAnswer(i -> i.getArgument(0));

        ClinicDto result = clinicService.updateClinic(1L, updateDto);

        assertEquals("Updated Clinic", result.name());
        assertEquals("New Street 10", result.address());
        assertEquals("+78008008081", result.phone());
        assertEquals("new@clinic.ru", result.email());
        assertEquals("TC-1", result.clinicCode());
        verify(clinicRepository, never()).existsByInn(anyString());
        verify(clinicRepository).save(clinic);
    }

    @Test
    void updateClinicWithFreeInn() {
        NewClinicDto updateDto = new NewClinicDto("Updated Clinic", "New Street 10",
                "+78008008081", "new@clinic.ru", "333333333333");
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));
        when(clinicRepository.existsByInn(updateDto.inn())).thenReturn(false);
        when(clinicRepository.save(any(Clinic.class))).thenAnswer(i -> i.getArgument(0));

        ClinicDto result = clinicService.updateClinic(1L, updateDto);

        assertEquals("333333333333", result.inn());
        verify(clinicRepository).existsByInn(updateDto.inn());
        verify(clinicRepository).save(clinic);
    }

    @Test
    void updateClinicWithOccupiedInnThrowsConflict() {
        NewClinicDto updateDto = new NewClinicDto("Updated Clinic", "New Street 10",
                "+78008008081", "new@clinic.ru", "222222222222");
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));
        when(clinicRepository.existsByInn(updateDto.inn())).thenReturn(true);

        assertThrows(ConflictException.class, () -> clinicService.updateClinic(1L, updateDto));

        assertEquals("123456789012", clinic.getInn());
        verify(clinicRepository, never()).save(any(Clinic.class));
    }

    @Test
    void deleteClinicSuccess() {
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));

        clinicService.deleteClinic(1L);

        verify(clinicRepository).delete(clinic);
    }

    @Test
    void deleteClinicThrowsNotFoundExceptionWhenNotExists() {
        when(clinicRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clinicService.deleteClinic(999L));
        verify(clinicRepository, never()).delete(any(Clinic.class));
    }

    @Test
    void getAllClinicsSuccess() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(clinicRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(clinic)));

        Page<ClinicDto> result = clinicService.getAllClinics(pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Test Clinic", result.getContent().get(0).name());
        verify(clinicRepository).findAll(pageable);
    }

    @Test
    void getAllClinicsEmptyList() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(clinicRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        Page<ClinicDto> result = clinicService.getAllClinics(pageable);

        assertTrue(result.isEmpty());
        verify(clinicRepository).findAll(pageable);
    }

    @Test
    void existsByIdReturnsTrue() {
        when(clinicRepository.existsById(1L)).thenReturn(true);

        assertTrue(clinicService.existsById(1L));
        verify(clinicRepository).existsById(1L);
    }

    @Test
    void existsByIdReturnsFalse() {
        when(clinicRepository.existsById(999L)).thenReturn(false);

        assertFalse(clinicService.existsById(999L));
        verify(clinicRepository).existsById(999L);
    }
}
