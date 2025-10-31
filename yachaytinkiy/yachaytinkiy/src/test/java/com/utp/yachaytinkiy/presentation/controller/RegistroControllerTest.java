package com.utp.yachaytinkiy.presentation.controller;

import com.utp.yachaytinkiy.application.service.RegistroService;
import com.utp.yachaytinkiy.application.dto.RegistroAlumnoDTO;
import com.utp.yachaytinkiy.domain.model.Alumno;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.utp.yachaytinkiy.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RegistroController.class)
@Import(SecurityConfig.class) // Le dice al test que cargue nuestra configuración de seguridad
class RegistroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RegistroService registroService;

    @Test
    @DisplayName("POST /api/registro/alumno debe retornar 201 Created")
    void registroAlumnoDebeRetornar201() throws Exception {
        // Arrange
        RegistroAlumnoDTO dto = new RegistroAlumnoDTO(
                "maria@correo.com",
                "Password123!",
                "Maria Rodriguez"
        );

        Alumno alumnoMock = new Alumno(
                dto.getEmail(),
                dto.getPassword(),
                dto.getNombreCompleto()
        );

        when(registroService.registrarAlumno(any(RegistroAlumnoDTO.class)))
                .thenReturn(alumnoMock);

        // Act & Assert        
        mockMvc.perform(post("/api/registro/alumno")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(dto.getEmail()));
    }

    @Test
    @DisplayName("POST /api/registro/alumno con email inválido debe retornar 400")
    void registroAlumnoConEmailInvalidoDebeRetornar400() throws Exception {
        // Arrange
        RegistroAlumnoDTO dto = new RegistroAlumnoDTO(
                "email-invalido",
                "Password123!",
                "Maria Rodriguez"
        );

        // Act & Assert
        mockMvc.perform(post("/api/registro/alumno")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }
}
