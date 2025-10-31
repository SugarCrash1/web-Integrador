package com.utp.yachaytinkiy.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ProgresoLeccionTest {

    @Test
    @DisplayName("Debe crear progreso de lección correctamente")
    void debeCrearProgresoLeccionCorrectamente() {
        // Arrange
        Inscripcion inscripcion = crearInscripcionMock();
        Leccion leccion = crearLeccionMock();

        // Act
        ProgresoLeccion progreso = new ProgresoLeccion(inscripcion, leccion);

        // Assert
        assertNotNull(progreso);
        assertTrue(progreso.isCompletada());
        assertNotNull(progreso.getFechaCompletado());
        assertEquals(inscripcion, progreso.getInscripcion());
        assertEquals(leccion, progreso.getLeccion());
    }

    @Test
    @DisplayName("Fecha de completado debe ser reciente")
    void fechaCompletadoDebeSerReciente() {
        // Arrange
        Inscripcion inscripcion = crearInscripcionMock();
        Leccion leccion = crearLeccionMock();
        LocalDateTime antes = LocalDateTime.now();

        // Act
        ProgresoLeccion progreso = new ProgresoLeccion(inscripcion, leccion);
        LocalDateTime despues = LocalDateTime.now();

        // Assert
        assertTrue(progreso.getFechaCompletado().isAfter(antes)
                || progreso.getFechaCompletado().isEqual(antes));
        assertTrue(progreso.getFechaCompletado().isBefore(despues)
                || progreso.getFechaCompletado().isEqual(despues));
    }

    // Métodos auxiliares
    private Inscripcion crearInscripcionMock() {
        Alumno alumno = new Alumno(
                "maria@correo.com",
                "Password123!",
                "Maria Rodriguez"
        );

        Curso curso = crearCursoMock();
        return new Inscripcion(alumno, curso);
    }

    private Curso crearCursoMock() {
        Docente docente = new Docente(
                "andrea@correo.com",
                "Password123!",
                "Andrea Lopez",
                "Programación",
                "Licenciado",
                "Bio"
        );

        return new Curso(
                "Curso de Python",
                "Descripción",
                "Programación",
                NivelCurso.PRINCIPIANTE,
                docente
        );
    }

    private Leccion crearLeccionMock() {
        Curso curso = crearCursoMock();
        Modulo modulo = curso.agregarModulo("Módulo 1", 1);
        return modulo.agregarLeccion("Lección 1", TipoContenido.VIDEO, 1);
    }
}
