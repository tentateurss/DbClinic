package ru.tentateursss.clinicservice.controller.adminapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.clinicservice.config.ClinicSecurityConfig;
import ru.tentateursss.clinicservice.dto.ClinicDto;
import ru.tentateursss.clinicservice.dto.NewClinicDto;
import ru.tentateursss.clinicservice.service.ClinicService;
import ru.tentateursss.shared.exception.ConflictException;
import ru.tentateursss.shared.exception.NotFoundException;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = AdminClinicController.class,
        properties = {
                "spring.cloud.config.enabled=false",
                "spring.cloud.discovery.enabled=false",
                "eureka.client.enabled=false"
        }
)
@Import(ClinicSecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class AdminClinicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClinicService clinicService;

    @Autowired
    private ObjectMapper objectMapper;

    private ClinicDto clinicDto;
    private NewClinicDto newClinicDto;

    @BeforeEach
    void setUp() {
        clinicDto = new ClinicDto(
                1L,
                "TC-1",
                "Тестовая клиника",
                "ул. Ленина, 1",
                "+78008008080",
                "info@clinic.ru",
                "123456789012",
                LocalDateTime.now()
        );

        newClinicDto = new NewClinicDto(
                "Тестовая клиника",
                "ул. Ленина, 1",
                "+78008008080",
                "info@clinic.ru",
                "123456789012"
        );
    }

    @Test
    void createClinicSuccess() throws Exception {
        when(clinicService.createClinic(any(NewClinicDto.class)))
                .thenReturn(clinicDto);

        mockMvc.perform(post("/api/admin/clinics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newClinicDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Тестовая клиника")))
                .andExpect(jsonPath("$.clinicCode", is("TC-1")));

        verify(clinicService, times(1))
                .createClinic(any(NewClinicDto.class));
    }

    @Test
    void createClinicThrowsConflictWhenInnExists() throws Exception {
        when(clinicService.createClinic(any(NewClinicDto.class)))
                .thenThrow(new ConflictException(
                        "Клиника с ИНН 123456789012 уже существует"
                ));

        mockMvc.perform(post("/api/admin/clinics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newClinicDto)))
                .andExpect(status().isConflict());
    }

    @Test
    void createClinicThrowsValidationErrorWhenNameEmpty() throws Exception {
        NewClinicDto invalidDto = new NewClinicDto(
                "",
                "ул. Ленина, 1",
                "+78008008080",
                "info@clinic.ru",
                "123456789012"
        );

        mockMvc.perform(post("/api/admin/clinics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clinicService);
    }

    @Test
    void updateClinicSuccess() throws Exception {
        when(clinicService.updateClinic(eq(1L), any(NewClinicDto.class)))
                .thenReturn(clinicDto);

        mockMvc.perform(put("/api/admin/clinics/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newClinicDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Тестовая клиника")));

        verify(clinicService, times(1))
                .updateClinic(eq(1L), any(NewClinicDto.class));
    }

    @Test
    void updateClinicThrowsNotFound() throws Exception {
        when(clinicService.updateClinic(eq(999L), any(NewClinicDto.class)))
                .thenThrow(new NotFoundException(
                        "Клиника с ID 999 не найдена"
                ));

        mockMvc.perform(put("/api/admin/clinics/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newClinicDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateClinicThrowsConflictWhenInnExists() throws Exception {
        when(clinicService.updateClinic(eq(1L), any(NewClinicDto.class)))
                .thenThrow(new ConflictException(
                        "Клиника с ИНН 123456789012 уже существует"
                ));

        mockMvc.perform(put("/api/admin/clinics/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newClinicDto)))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteClinicSuccess() throws Exception {
        doNothing().when(clinicService).deleteClinic(1L);

        mockMvc.perform(delete("/api/admin/clinics/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(clinicService, times(1)).deleteClinic(1L);
    }

    @Test
    void deleteClinicThrowsNotFound() throws Exception {
        doThrow(new NotFoundException("Клиника с ID 999 не найдена"))
                .when(clinicService).deleteClinic(999L);

        mockMvc.perform(delete("/api/admin/clinics/{id}", 999L))
                .andExpect(status().isNotFound());

        verify(clinicService, times(1)).deleteClinic(999L);
    }

    @Test
    @WithAnonymousUser
    void createClinicWithoutAuthentication() throws Exception {
        mockMvc.perform(post("/api/admin/clinics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newClinicDto)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(clinicService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void createClinicWithoutAdminRole() throws Exception {
        mockMvc.perform(post("/api/admin/clinics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newClinicDto)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(clinicService);
    }
}