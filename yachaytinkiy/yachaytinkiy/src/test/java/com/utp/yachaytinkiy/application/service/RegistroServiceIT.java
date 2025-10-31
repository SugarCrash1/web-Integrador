package com.utp.yachaytinkiy.application.service;

import com.utp.yachaytinkiy.application.dto.RegistroAlumnoDTO;
import com.utp.yachaytinkiy.application.dto.RegistroDocenteDTO;
import com.utp.yachaytinkiy.domain.model.Alumno;
import com.utp.yachaytinkiy.domain.model.Docente;
import com.utp.yachaytinkiy.domain.model.RolUsuario;
import com.utp.yachaytinkiy.domain.repository.AlumnoRepository;
import com.utp.yachaytinkiy.domain.repository.DocenteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class RegistroServiceIT {

    @Autowired
    private RegistroService registroService;

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    // Contraseñas válidas para la validación del modelo Usuario
    private static final String PASS_VALID = "Password123!";

    // Nota: Se asume que RegistroAlumnoDTO y RegistroDocenteDTO tienen constructores públicos
    // que coinciden con los parámetros utilizados en el RegistroService.
    @BeforeEach
    public void setUp() {
        // Limpiar para asegurar un estado de prueba limpio
        alumnoRepository.deleteAll();
        docenteRepository.deleteAll();
    }

    // ---------------------------------------------------------------------
    //                         TESTS DE ÉXITO
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe registrar y guardar un nuevo Alumno correctamente")
    void debeRegistrarAlumnoCorrectamente() {
        // Arrange
        RegistroAlumnoDTO dto = new RegistroAlumnoDTO(
                "nuevo.alumno@test.com",
                PASS_VALID,
                "Nuevo Alumno Test"
        );

        // Act
        Alumno alumnoGuardado = registroService.registrarAlumno(dto);

        // Assert
        assertNotNull(alumnoGuardado.getId(), "El ID no debe ser nulo (guardado en DB)");
        assertEquals("nuevo.alumno@test.com", alumnoGuardado.getEmail());
        assertEquals(RolUsuario.ALUMNO, alumnoGuardado.getRol(), "El rol debe ser ALUMNO");

        // Verificación de persistencia: Se verifica que el alumno exista en el repositorio
        assertTrue(alumnoRepository.findByEmail("nuevo.alumno@test.com").isPresent());
    }

    @Test
    @DisplayName("Debe registrar y guardar un nuevo Docente correctamente")
    void debeRegistrarDocenteCorrectamente() {
        // Arrange
        RegistroDocenteDTO dto = new RegistroDocenteDTO(
                "nuevo.docente@test.com",
                PASS_VALID,
                "Nuevo Docente Test",
                "Matemáticas", // Especialidad
                "Ph.D.", // Grado Académico
                "Biografía de prueba para el test" // Biografía
        );

        // Act
        Docente docenteGuardado = registroService.registrarDocente(dto);

        // Assert
        assertNotNull(docenteGuardado.getId(), "El ID no debe ser nulo (guardado en DB)");
        assertEquals("nuevo.docente@test.com", docenteGuardado.getEmail());
        assertEquals(RolUsuario.DOCENTE, docenteGuardado.getRol(), "El rol debe ser DOCENTE");
        assertEquals("Matemáticas", docenteGuardado.getEspecialidad());

        // Verificación de persistencia
        assertTrue(docenteRepository.findByEmail("nuevo.docente@test.com").isPresent());
    }

    // ---------------------------------------------------------------------
    //                         TESTS DE FALLO (Lógica de Negocio)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe fallar (IllegalArgumentException) al intentar registrar un Alumno con email existente")
    void debeFallarAlRegistrarAlumnoExistente() {
        // Arrange: Pre-registrar un alumno (el constructor encripta el password)
        Alumno alumnoExistente = new Alumno("existente.alumno@test.com", PASS_VALID, "Test Duplicado");
        alumnoRepository.save(alumnoExistente);

        RegistroAlumnoDTO dtoDuplicado = new RegistroAlumnoDTO(
                "existente.alumno@test.com", PASS_VALID, "Alumno Duplicado"
        );

        // Act & Assert
        Exception excepcion = assertThrows(IllegalArgumentException.class, () -> {
            registroService.registrarAlumno(dtoDuplicado);
        });

        // Verificamos que se lance la excepción de negocio esperada
        assertTrue(excepcion.getMessage().contains("Ya existe un usuario con el email:"),
                "Debe lanzar la excepción de email duplicado del servicio.");
    }

    @Test
    @DisplayName("Debe fallar (IllegalArgumentException) al intentar registrar un Docente con email existente")
    void debeFallarAlRegistrarDocenteExistente() {
        // Arrange: Pre-registrar un docente
        Docente docenteExistente = new Docente(
                "existente.docente@test.com", PASS_VALID, "Test Duplicado", "Historia", "Bachiller", "Bio"
        );
        docenteRepository.save(docenteExistente);

        RegistroDocenteDTO dtoDuplicado = new RegistroDocenteDTO(
                "existente.docente@test.com", PASS_VALID, "Docente Duplicado", "Música", "Técnico", "Bio Duplicada"
        );

        // Act & Assert
        Exception excepcion = assertThrows(IllegalArgumentException.class, () -> {
            registroService.registrarDocente(dtoDuplicado);
        });

        // Verificamos que se lance la excepción de negocio esperada
        assertTrue(excepcion.getMessage().contains("Ya existe un usuario con el email:"),
                "Debe lanzar la excepción de email duplicado del servicio.");
    }

    // ---------------------------------------------------------------------
    //             TESTS DE INTEGRACIÓN (Restricción de Base de Datos)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe fallar (DB Constraint) al registrar un Docente si el email ya pertenece a un Alumno")
    void debeFallarSiEmailYaPerteneceAAlumno() {
        // Arrange: Pre-registrar un Alumno
        String emailUsado = "cruce.email@test.com";
        Alumno alumnoExistente = new Alumno(emailUsado, PASS_VALID, "Alumno Existente");
        alumnoRepository.save(alumnoExistente);

        RegistroDocenteDTO dtoDuplicado = new RegistroDocenteDTO(
                emailUsado, PASS_VALID, "Docente Duplicado", "Filosofía", "Master", "Bio"
        );

        // Act & Assert
        // El servicio intenta guardar sin validar, la base de datos lo bloquea.
        // DataIntegrityViolationException es la excepción correcta de Spring Data JPA/Hibernate.
        assertThrows(DataIntegrityViolationException.class, () -> {
            registroService.registrarDocente(dtoDuplicado);
        }, "Debe fallar debido a la restricción UNIQUE de la base de datos en la tabla 'usuarios'.");
    }
}
