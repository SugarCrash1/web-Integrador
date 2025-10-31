package com.utp.yachaytinkiy.application.service;

import com.utp.yachaytinkiy.application.dto.LoginDTO;
import com.utp.yachaytinkiy.application.dto.UsuarioAutenticadoDTO;
import com.utp.yachaytinkiy.domain.model.Alumno;
import com.utp.yachaytinkiy.domain.model.Docente;
import com.utp.yachaytinkiy.domain.model.RolUsuario;
import com.utp.yachaytinkiy.domain.model.Usuario;
import com.utp.yachaytinkiy.domain.repository.AlumnoRepository;
import com.utp.yachaytinkiy.domain.repository.DocenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AutenticacionServiceIT {

    @Autowired
    private AutenticacionService autenticacionService;

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    // --- Constantes para la creación de datos de prueba ---
    private static final String ALUMNO_EMAIL = "alumno@test.com";
    private static final String ALUMNO_PASS_PLANO = "Pass1234!"; // Debe ser fuerte por la validación

    private static final String DOCENTE_EMAIL = "docente@test.com";
    private static final String DOCENTE_PASS_PLANO = "Docente567!"; // Debe ser fuerte por la validación

    // El hash no es necesario para el setup, se genera automáticamente. 
    // Lo mantenemos en mente para verificar el servicio si fuera necesario.
    @BeforeEach
    public void setUp() {
        // Limpiar la base de datos de H2
        alumnoRepository.deleteAll();
        docenteRepository.deleteAll();

        // 1. Crear y guardar un Alumno
        // 🛑 Corregido: Usamos la contraseña PLANA. El constructor de Usuario la encripta.
        // 🛑 Corregido: Solo requiere 3 parámetros. El Rol y la Fecha se asignan internamente.
        Alumno alumno = new Alumno(ALUMNO_EMAIL, ALUMNO_PASS_PLANO, "Alumno Test");
        alumnoRepository.save(alumno);

        // 2. Crear y guardar un Docente
        // 🛑 Corregido: Ahora requiere los 6 parámetros.
        // 🛑 Corregido: Usamos la contraseña PLANA.
        Docente docente = new Docente(
                DOCENTE_EMAIL,
                DOCENTE_PASS_PLANO,
                "Docente Test",
                "Ingeniería de Sistemas", // Especialidad
                "Master", // Grado Académico
                "Biografía de prueba" // Biografía
        );
        docenteRepository.save(docente);
    }

    // ---------------------------------------------------------------------
    //                         TESTS DE ÉXITO
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe autenticar correctamente a un Alumno")
    void debeAutenticarAlumnoCorrectamente() {
        // Arrange
        LoginDTO loginDTO = new LoginDTO(ALUMNO_EMAIL, ALUMNO_PASS_PLANO, RolUsuario.ALUMNO.name());

        // Act
        UsuarioAutenticadoDTO resultado = autenticacionService.login(loginDTO);

        // Assert
        assertNotNull(resultado, "El resultado no debe ser nulo");
        assertEquals(ALUMNO_EMAIL, resultado.getEmail());
        // 🛑 Corregido: El DTO ahora devuelve RolUsuario.ALUMNO, no Usuario.Rol.ALUMNO
        assertEquals(RolUsuario.ALUMNO, resultado.getRol());
    }

    @Test
    @DisplayName("Debe autenticar correctamente a un Docente")
    void debeAutenticarDocenteCorrectamente() {
        // Arrange
        LoginDTO loginDTO = new LoginDTO(DOCENTE_EMAIL, DOCENTE_PASS_PLANO, RolUsuario.DOCENTE.name());

        // Act
        UsuarioAutenticadoDTO resultado = autenticacionService.login(loginDTO);

        // Assert
        assertNotNull(resultado, "El resultado no debe ser nulo");
        assertEquals(DOCENTE_EMAIL, resultado.getEmail());
        // 🛑 Corregido: El DTO ahora devuelve RolUsuario.DOCENTE
        assertEquals(RolUsuario.DOCENTE, resultado.getRol());
    }

    // ---------------------------------------------------------------------
    //                         TESTS DE FALLO
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe fallar al iniciar sesión con contraseña incorrecta")
    void debeFallarPorPasswordIncorrecta() {
        // Arrange
        // La contraseña es incorrecta para el método verificarPassword
        LoginDTO loginDTO = new LoginDTO(ALUMNO_EMAIL, "pass-erroneo", RolUsuario.ALUMNO.name());

        // Act & Assert
        Exception excepcion = assertThrows(IllegalArgumentException.class, () -> {
            autenticacionService.login(loginDTO);
        });

        assertEquals("Credenciales inválidas", excepcion.getMessage());
    }

    @Test
    @DisplayName("Debe fallar al iniciar sesión con email inexistente")
    void debeFallarPorUsuarioNoEncontrado() {
        // Arrange
        LoginDTO loginDTO = new LoginDTO("no-existe@test.com", ALUMNO_PASS_PLANO, RolUsuario.ALUMNO.name());

        // Act & Assert
        Exception excepcion = assertThrows(IllegalArgumentException.class, () -> {
            autenticacionService.login(loginDTO);
        });

        assertEquals("Credenciales inválidas", excepcion.getMessage());
    }

    @Test
    @DisplayName("Debe fallar al iniciar sesión con un Rol desconocido")
    void debeFallarPorRolDesconocido() {
        // Arrange
        LoginDTO loginDTO = new LoginDTO(ALUMNO_EMAIL, ALUMNO_PASS_PLANO, "ADMIN"); // Rol que no manejas

        // Act & Assert
        Exception excepcion = assertThrows(IllegalArgumentException.class, () -> {
            autenticacionService.login(loginDTO);
        });

        // Nota: El servicio devolverá null en buscarUsuarioPorRol, lo que lleva a la excepción
        assertEquals("Credenciales inválidas", excepcion.getMessage());
    }
}
