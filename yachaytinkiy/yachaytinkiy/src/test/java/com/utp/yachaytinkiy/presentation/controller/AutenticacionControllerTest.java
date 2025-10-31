package com.utp.yachaytinkiy.presentation.controller;

import com.utp.yachaytinkiy.application.service.AutenticacionService;
import com.utp.yachaytinkiy.application.dto.LoginDTO;
import com.utp.yachaytinkiy.application.dto.UsuarioAutenticadoDTO;
import com.utp.yachaytinkiy.domain.model.RolUsuario;
import com.utp.yachaytinkiy.config.SecurityConfig; // Necesaria para el contexto de seguridad
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Importamos SecurityConfig para que las reglas de permitAll() y csrf().disable() se apliquen
@WebMvcTest(AutenticacionController.class)
@Import(SecurityConfig.class)
class AutenticacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Mockeamos el servicio de negocio, ya que el controlador no lo debe llamar realmente en un test slice
    @MockBean
    private AutenticacionService autenticacionService;

    // Datos de prueba
    private final String EMAIL_VALIDO = "test@correo.com";
    private final String PASSWORD_VALIDO = "Password123!";
    private final String ROL_ALUMNO = RolUsuario.ALUMNO.name();

    // DTO de Autenticación de éxito (lo que el servicio debería devolver)
    private UsuarioAutenticadoDTO crearUsuarioAutenticadoDTO() {
        return new UsuarioAutenticadoDTO(
                1L,
                EMAIL_VALIDO,
                "Usuario Prueba",
                RolUsuario.ALUMNO
        );
    }

    // ---------------------------------------------------------------------
    //                         TESTS DE ÉXITO (200 OK)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("POST /api/auth/login debe retornar 200 OK y el usuario si las credenciales son válidas")
    void loginValidoDebeRetornar200() throws Exception {
        // Arrange
        LoginDTO loginDTO = new LoginDTO(EMAIL_VALIDO, PASSWORD_VALIDO, ROL_ALUMNO);
        UsuarioAutenticadoDTO usuarioDTO = crearUsuarioAutenticadoDTO();

        // Simular que el servicio autentica correctamente
        when(autenticacionService.login(any(LoginDTO.class))).thenReturn(usuarioDTO);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                // Verificar que la estructura del JSON devuelto sea correcta
                .andExpect(jsonPath("$.email").value(EMAIL_VALIDO))
                .andExpect(jsonPath("$.rol").value(ROL_ALUMNO));
    }

    // ---------------------------------------------------------------------
    //                         TESTS DE FALLO (400 Bad Request por Lógica de Negocio)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("POST /api/auth/login debe retornar 400 Bad Request si el servicio lanza IllegalArgumentException")
    void loginInvalidoDebeRetornar400PorNegocio() throws Exception {
        // Arrange
        LoginDTO loginDTO = new LoginDTO("usuario@invalido.com", PASSWORD_VALIDO, ROL_ALUMNO);

        // Simular que el servicio falla por credenciales inválidas (la excepción del servicio)
        when(autenticacionService.login(any(LoginDTO.class)))
                .thenThrow(new IllegalArgumentException("Credenciales inválidas"));

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Credenciales inválidas"));
    }

    // ---------------------------------------------------------------------
    //                         TESTS DE FALLO (400 Bad Request por Validación DTO)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("POST /api/auth/login debe retornar 400 Bad Request si el email es nulo o vacío (Validación)")
    void loginInvalidoDebeRetornar400PorValidacion() throws Exception {
        // Arrange
        // Nota: Asumimos que LoginDTO tiene @NotBlank en email.
        LoginDTO loginDTO = new LoginDTO(null, PASSWORD_VALIDO, ROL_ALUMNO);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                // La validación de Spring (MethodArgumentNotValidException) devuelve 400
                .andExpect(status().isBadRequest());

        // El servicio NO debe ser llamado si la validación falla
        verify(autenticacionService, never()).login(any());
    }

    @Test
    @DisplayName("POST /api/auth/login debe retornar 400 Bad Request si el rol es nulo o vacío (Validación)")
    void loginInvalidoDebeRetornar400PorValidacionRol() throws Exception {
        // Arrange
        // Nota: Asumimos que LoginDTO tiene @NotBlank en rol.
        LoginDTO loginDTO = new LoginDTO(EMAIL_VALIDO, PASSWORD_VALIDO, null);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isBadRequest());
    }
}
