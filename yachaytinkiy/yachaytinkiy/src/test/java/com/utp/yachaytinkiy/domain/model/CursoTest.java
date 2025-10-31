package com.utp.yachaytinkiy.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class CursoTest {

    @Test
    @DisplayName("Debe crear un curso con datos válidos")
    void debeCrearCursoConDatosValidos() {
        // Arrange
        Docente docente = crearDocenteMock();

        // Act
        Curso curso = new Curso(
                "Introducción a Python",
                "Aprende Python desde cero",
                "Programación",
                NivelCurso.PRINCIPIANTE,
                docente
        );

        // Assert
        assertNotNull(curso);
        assertEquals("Introducción a Python", curso.getTitulo());
        assertEquals(docente, curso.getDocente());
        assertNotNull(curso.getModulos());
        assertTrue(curso.getModulos().isEmpty());
    }

    @Test
    @DisplayName("Título no debe exceder 80 caracteres")
    void tituloNoDebeExceder80Caracteres() {
        // Arrange
        String tituloLargo = "A".repeat(81);
        Docente docente = crearDocenteMock();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            new Curso(tituloLargo, "Descripción", "Categoría",
                    NivelCurso.PRINCIPIANTE, docente);
        });
    }

    @Test
    @DisplayName("Debe agregar módulo correctamente")
    void debeAgregarModuloCorrectamente() {
        // Arrange
        Docente docente = crearDocenteMock();
        Curso curso = new Curso("Python", "Descripción", "Programación",
                NivelCurso.PRINCIPIANTE, docente);

        // Act
        Modulo modulo = curso.agregarModulo("Fundamentos", 1);

        // Assert
        assertNotNull(modulo);
        assertEquals(1, curso.getModulos().size());
        assertEquals("Fundamentos", modulo.getNombre());
        assertEquals(curso, modulo.getCurso());
    }

    @Test
    @DisplayName("No debe permitir módulos con orden duplicado")
    void noDebePermitirModulosConOrdenDuplicado() {
        // Arrange
        Docente docente = crearDocenteMock();
        Curso curso = new Curso("Python", "Desc", "Prog",
                NivelCurso.PRINCIPIANTE, docente);
        curso.agregarModulo("Módulo 1", 1);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            curso.agregarModulo("Módulo 2", 1); // Mismo orden
        });
    }

    @Test
    @DisplayName("Debe calcular duración total del curso")
    void debeCalcularDuracionTotalDelCurso() {
        // Arrange
        Docente docente = crearDocenteMock();
        Curso curso = new Curso("Python", "Desc", "Prog",
                NivelCurso.PRINCIPIANTE, docente);
        curso.setDuracion(10);

        // Act
        int duracion = curso.getDuracion();

        // Assert
        assertEquals(10, duracion);
    }

    private Docente crearDocenteMock() {
        return new Docente(
                "andrea@correo.com",
                "Password123!",
                "Andrea Lopez",
                "Programación",
                "Licenciado",
                "Bio"
        );
    }
}
