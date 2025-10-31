package com.utp.yachaytinkiy.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class InscripcionTest {

    @Test
    @DisplayName("Debe crear una inscripción con datos válidos")
    void debeCrearInscripcionConDatosValidos() {
        // Arrange
        Alumno alumno = crearAlumnoMock();
        Curso curso = crearCursoMock();

        // Act
        Inscripcion inscripcion = new Inscripcion(alumno, curso);

        // Assert
        assertNotNull(inscripcion);
        assertEquals(alumno, inscripcion.getAlumno());
        assertEquals(curso, inscripcion.getCurso());
        assertEquals(0.0f, inscripcion.getProgreso());
        assertNotNull(inscripcion.getFechaInscripcion());
        assertTrue(inscripcion.getLeccionesCompletadas().isEmpty());
    }

    @Test
    @DisplayName("Debe marcar lección como completada")
    void debeMarcarLeccionComoCompletada() {
        // Arrange
        Alumno alumno = crearAlumnoMock();
        Curso curso = crearCursoMock();
        Modulo modulo = curso.agregarModulo("Módulo 1", 1);
        Leccion leccion = modulo.agregarLeccion("Lección 1", TipoContenido.VIDEO, 1);

        Inscripcion inscripcion = new Inscripcion(alumno, curso);

        // Act
        inscripcion.marcarLeccionCompletada(leccion);

        // Assert
        assertEquals(1, inscripcion.getLeccionesCompletadas().size());
        assertTrue(inscripcion.esLeccionCompletada(leccion));
    }

    @Test
    @DisplayName("No debe permitir marcar la misma lección dos veces")
    void noDebePermitirMarcarMismaLeccionDosVeces() {
        // Arrange
        Alumno alumno = crearAlumnoMock();
        Curso curso = crearCursoMock();
        Modulo modulo = curso.agregarModulo("Módulo 1", 1);
        Leccion leccion = modulo.agregarLeccion("Lección 1", TipoContenido.VIDEO, 1);

        Inscripcion inscripcion = new Inscripcion(alumno, curso);
        inscripcion.marcarLeccionCompletada(leccion);

        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            inscripcion.marcarLeccionCompletada(leccion);
        });
        assertEquals("La lección ya está marcada como completada", thrown.getMessage());
    }

    @Test
    @DisplayName("Debe calcular progreso correctamente")
    void debeCalcularProgresoCorrectamente() {
        // Arrange
        Alumno alumno = crearAlumnoMock();
        Curso curso = crearCursoMock();
        Modulo modulo = curso.agregarModulo("Módulo 1", 1);
        Leccion leccion1 = modulo.agregarLeccion("Lección 1", TipoContenido.VIDEO, 1);
        Leccion leccion2 = modulo.agregarLeccion("Lección 2", TipoContenido.VIDEO, 2);
        Leccion leccion3 = modulo.agregarLeccion("Lección 3", TipoContenido.VIDEO, 3);

        Inscripcion inscripcion = new Inscripcion(alumno, curso);

        // Act
        inscripcion.marcarLeccionCompletada(leccion1);
        inscripcion.actualizarProgreso();

        // Assert
        assertEquals(33.33f, inscripcion.getProgreso(), 0.1f);

        // Completar otra lección
        inscripcion.marcarLeccionCompletada(leccion2);
        inscripcion.actualizarProgreso();
        assertEquals(66.67f, inscripcion.getProgreso(), 0.1f);
    }

    @Test
    @DisplayName("Debe estar completo cuando todas las lecciones están completadas")
    void debeEstarCompletoConTodasLeccionesCompletadas() {
        // Arrange
        Alumno alumno = crearAlumnoMock();
        Curso curso = crearCursoMock();
        Modulo modulo = curso.agregarModulo("Módulo 1", 1);
        Leccion leccion1 = modulo.agregarLeccion("Lección 1", TipoContenido.VIDEO, 1);
        Leccion leccion2 = modulo.agregarLeccion("Lección 2", TipoContenido.VIDEO, 2);

        Inscripcion inscripcion = new Inscripcion(alumno, curso);

        // Act
        inscripcion.marcarLeccionCompletada(leccion1);
        inscripcion.marcarLeccionCompletada(leccion2);
        inscripcion.actualizarProgreso();

        // Assert
        assertTrue(inscripcion.estaCompleto());
        assertEquals(100.0f, inscripcion.getProgreso());
    }

    @Test
    @DisplayName("Debe lanzar excepción si se marca lección de otro curso")
    void debeLanzarExcepcionSiLeccionDeOtroCurso() {
        // Arrange
        Alumno alumno = crearAlumnoMock();
        Curso curso1 = crearCursoMock();
        Curso curso2 = crearCursoMock();

        Modulo modulo = curso2.agregarModulo("Módulo 1", 1);
        Leccion leccion = modulo.agregarLeccion("Lección 1", TipoContenido.VIDEO, 1);

        Inscripcion inscripcion = new Inscripcion(alumno, curso1);

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            inscripcion.marcarLeccionCompletada(leccion);
        });
        assertEquals("La lección no pertenece a este curso", thrown.getMessage());
    }

    // Métodos auxiliares
    private Alumno crearAlumnoMock() {
        return new Alumno(
                "maria@correo.com",
                "Password123!",
                "Maria Rodriguez"
        );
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
}
