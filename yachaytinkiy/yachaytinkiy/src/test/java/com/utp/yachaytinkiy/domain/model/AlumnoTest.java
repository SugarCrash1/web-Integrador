package com.utp.yachaytinkiy.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class AlumnoTest {

    @Test
    @DisplayName("Debe crear un alumno con datos válidos")
    void debeCrearAlumnoValido() {
        // Arrange & Act
        Alumno alumno = new Alumno(
                "maria@correo.com",
                "Password123!",
                "Maria Rodriguez"
        );

        // Assert
        assertNotNull(alumno);
        assertEquals("maria@correo.com", alumno.getEmail());
        assertEquals(RolUsuario.ALUMNO, alumno.getRol());
        assertNotNull(alumno.getCursosInscritos());
        assertTrue(alumno.getCursosInscritos().isEmpty());
    }
    
    @Test
    @DisplayName("Debe lanzar excepción con email inválido")
    void debeLanzarExcepcionConEmailInvalido() {
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            new Alumno("email-invalido", "Password123!", "Maria");
        });
        assertEquals("Email inválido: email-invalido", thrown.getMessage());
    }

    @Test
    @DisplayName("Debe lanzar excepción con password débil")
    void debeLanzarExcepcionConPasswordDebil() {
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            new Alumno("maria@correo.com", "123", "Maria");
        });
        // Verifica que el mensaje de error sea el correcto
        assertEquals("Password debe tener mínimo 8 caracteres, incluir mayúsculas, minúsculas y números", thrown.getMessage());
    }

    @Test
    @DisplayName("Debe poder inscribirse a un curso")
    void debePoderInscribirseACurso() {
        // Arrange
        Alumno alumno = new Alumno("maria@correo.com", "Password123!", "Maria");
        Curso curso = crearCursoMock();

        // Act
        alumno.inscribirseACurso(curso);

        // Assert
        assertEquals(1, alumno.getCursosInscritos().size());
    }

    @Test
    @DisplayName("No debe permitir inscripción duplicada")
    void noDebePermitirInscripcionDuplicada() {
        // Arrange
        Alumno alumno = new Alumno("maria@correo.com", "Password123!", "Maria");
        Curso curso = crearCursoMock();
        alumno.inscribirseACurso(curso);

        // Act & Assert(Se asigna la excepción lanzada a una variable)
        IllegalStateException thrown =assertThrows(IllegalStateException.class, () -> {
            alumno.inscribirseACurso(curso);
        });
        // Verifica que el mensaje de error sea el correcto
        assertEquals("Ya estas inscrito en este curso", thrown.getMessage());
    }

    private Curso crearCursoMock() {
        Docente docente = new Docente(
                "docente@mail.com",
                "Docente123!",
                "Andrea Lopez",
                "Programación",
                "Licenciado",
                "Bio"
        );
        return new Curso(
                "Curso Test", 
                "Descripción", 
                "Tecnología", 
                NivelCurso.PRINCIPIANTE, 
                docente 
        );
    }
}
