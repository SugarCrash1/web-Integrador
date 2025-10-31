package com.utp.yachaytinkiy.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class DocenteTest {

    @Test
    @DisplayName("Debe crear un docente con datos válidos")
    void debeCrearDocenteValido() {
        // Arrange & Act
        Docente docente = new Docente(
                "andrea@correo.com",
                "Password123!",
                "Andrea Lopez",
                "Programación",
                "Licenciado",
                "Profesora con 5 años de experiencia"
        );

        // Assert
        assertNotNull(docente);
        assertEquals("andrea@correo.com", docente.getEmail());
        assertEquals(RolUsuario.DOCENTE, docente.getRol());
        assertEquals("Programación", docente.getEspecialidad());
        assertNotNull(docente.getCursosCreados());
    }

    @Test
    @DisplayName("Debe poder crear un curso")
    void debePoderCrearCurso() {
        // Arrange
        Docente docente = crearDocenteMock();

        // Act
        Curso curso = docente.crearCurso(
                "Curso de Python",
                "Descripción del curso",
                "Programación",
                NivelCurso.PRINCIPIANTE
        );

        // Assert
        assertNotNull(curso);
        assertEquals(1, docente.getCursosCreados().size());
        assertEquals(docente, curso.getDocente());
    }

    @Test
    @DisplayName("Especialidad no debe estar vacía")
    void especialidadNoDebeEstarVacia() {
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            new Docente(
                    "andrea@correo.com",
                    "Password123!",
                    "Andrea Lopez",
                    "", // Especialidad vacía
                    "Licenciado",
                    "Bio"
            );
        });
        assertEquals("Especialidad no puede estar vacia", thrown.getMessage());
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
