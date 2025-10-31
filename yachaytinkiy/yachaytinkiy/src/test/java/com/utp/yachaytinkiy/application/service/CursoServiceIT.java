package com.utp.yachaytinkiy.application.service;

import com.utp.yachaytinkiy.application.dto.CrearCursoDTO;
import com.utp.yachaytinkiy.application.dto.CursoDTO;
import com.utp.yachaytinkiy.domain.model.Curso;
import com.utp.yachaytinkiy.domain.model.Docente;
import com.utp.yachaytinkiy.domain.model.NivelCurso;
import com.utp.yachaytinkiy.domain.repository.CursoRepository;
import com.utp.yachaytinkiy.domain.repository.DocenteRepository;
import com.utp.yachaytinkiy.application.mapper.CursoMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class CursoServiceIT {

    @Autowired
    private CursoService cursoService;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private CursoRepository cursoRepository;

    // Usamos @MockBean para aislar la lógica de mapeo y enfocarnos en el servicio/persistencia
    @MockBean
    private CursoMapper cursoMapper;

    private Long docenteId;
    private Docente docenteBase;
    private static final String PASS_VALID = "DocentePass123!";

    @BeforeEach
    public void setUp() {
        // Limpiar y crear un docente real en la base de datos H2
        docenteRepository.deleteAll();

        // 1. Crear y guardar un Docente (necesario para la FK del Curso)
        Docente docente = new Docente(
                "docente.curso@test.com",
                PASS_VALID,
                "Docente Test Cursos",
                "Programación",
                "Master",
                "Bio de prueba"
        );
        docenteBase = docenteRepository.save(docente);
        docenteId = docenteBase.getId();
    }

    // --- UTILITY METHODS ---
    private CrearCursoDTO crearDtoValido() {
        // Usamos el constructor completo del CrearCursoDTO 
        return new CrearCursoDTO(
                "Título del Nuevo Curso",
                "Descripción del curso de prueba",
                "Tecnología",
                NivelCurso.PRINCIPIANTE.name(),
                10,
                new BigDecimal("99.99"),
                docenteId
        );
    }

    private Curso crearCursoEntidadBase() {
        // Usamos la entidad para crear un curso de forma directa, sin pasar por el servicio
        return new Curso(
                "Curso Existente",
                "Desc",
                "Arte",
                NivelCurso.INTERMEDIO,
                docenteBase
        );
    }

    // ---------------------------------------------------------------------
    //                         TESTS crearCurso
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe crear y guardar un Curso correctamente en la base de datos")
    void debeCrearCursoCorrectamente() {
        // Arrange
        CrearCursoDTO dto = crearDtoValido();

        // Act
        Curso cursoGuardado = cursoService.crearCurso(dto);

        // Assert
        assertNotNull(cursoGuardado.getId(), "El ID no debe ser nulo (guardado en DB)");
        assertEquals("Título del Nuevo Curso", cursoGuardado.getTitulo());
        assertEquals(NivelCurso.PRINCIPIANTE, cursoGuardado.getNivel());
        assertEquals(docenteId, cursoGuardado.getDocente().getId(), "Debe tener la FK correcta");

        // Verificación de persistencia: se recupera de la DB
        Optional<Curso> cursoRecuperado = cursoRepository.findById(cursoGuardado.getId());
        assertTrue(cursoRecuperado.isPresent());
        assertEquals(docenteId, cursoRecuperado.get().getDocente().getId());
    }

    @Test
    @DisplayName("Debe fallar (IllegalArgumentException) si el Docente ID no existe")
    void debeFallarSiDocenteNoExiste() {
        // Arrange
        CrearCursoDTO dtoInvalido = crearDtoValido();
        dtoInvalido.setDocenteId(999L); // ID que no existe

        // Act & Assert
        Exception excepcion = assertThrows(IllegalArgumentException.class, () -> {
            cursoService.crearCurso(dtoInvalido);
        });

        assertTrue(excepcion.getMessage().contains("Docente no encontrado con ID: 999"));
    }

    @Test
    @DisplayName("Debe fallar (IllegalArgumentException) si el NivelCurso es inválido")
    void debeFallarSiNivelInvalido() {
        // Arrange
        CrearCursoDTO dtoInvalido = crearDtoValido();
        dtoInvalido.setNivel("MEGA_AVANZADO"); // Nivel inválido

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            cursoService.crearCurso(dtoInvalido);
        });
    }

    // ---------------------------------------------------------------------
    //                         TESTS obtenerCursoPorId
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe obtener un Curso por ID y usar el Mapper")
    void debeObtenerCursoPorId() {
        // Arrange
        Curso curso = cursoRepository.save(crearCursoEntidadBase());
        Long cursoId = curso.getId();

        // Simular lo que el Mapper debería devolver
        CursoDTO cursoDTOEsperado = new CursoDTO();
        cursoDTOEsperado.setId(cursoId);
        cursoDTOEsperado.setTitulo("Curso Existente");

        // Mockear la respuesta del mapper
        when(cursoMapper.toDTO(any(Curso.class))).thenReturn(cursoDTOEsperado);

        // Act
        CursoDTO resultado = cursoService.obtenerCursoPorId(cursoId);

        // Assert
        assertNotNull(resultado);
        assertEquals(cursoId, resultado.getId());
        assertEquals("Curso Existente", resultado.getTitulo());

        // Verificar que el mapper fue llamado exactamente una vez
        verify(cursoMapper, times(1)).toDTO(any(Curso.class));
    }

    @Test
    @DisplayName("Debe fallar al obtener Curso si el ID no existe")
    void debeFallarAlObtenerCursoInexistente() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            cursoService.obtenerCursoPorId(999L);
        }, "Debe lanzar excepción si el curso no se encuentra.");
    }

    // ---------------------------------------------------------------------
    //                         TESTS actualizarCurso
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe actualizar el título y nivel de un curso existente")
    void debeActualizarCurso() {
        // Arrange: 1. Crear curso inicial
        Curso cursoInicial = cursoRepository.save(crearCursoEntidadBase());
        Long cursoId = cursoInicial.getId();

        // Arrange: 2. Crear DTO de actualización
        CrearCursoDTO dtoActualizado = new CrearCursoDTO(
                "Título ACTUALIZADO",
                "Desc ACTUALIZADA",
                "Ciencia", // Nueva Categoría
                NivelCurso.AVANZADO.name(), // Nuevo Nivel
                50,
                new BigDecimal("150.00"),
                docenteId
        );

        // Act
        Curso cursoActualizado = cursoService.actualizarCurso(cursoId, dtoActualizado);

        // Assert
        assertEquals(cursoId, cursoActualizado.getId());
        assertEquals("Título ACTUALIZADO", cursoActualizado.getTitulo());
        assertEquals(NivelCurso.AVANZADO, cursoActualizado.getNivel());

        // Verificación de persistencia
        Curso cursoRecuperado = cursoRepository.findById(cursoId).get();
        assertEquals("Título ACTUALIZADO", cursoRecuperado.getTitulo());
    }

    // ---------------------------------------------------------------------
    //                         TESTS eliminarCurso
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("Debe eliminar un curso existente correctamente")
    void debeEliminarCursoCorrectamente() {
        // Arrange
        Curso curso = cursoRepository.save(crearCursoEntidadBase());
        Long cursoId = curso.getId();

        // Act
        cursoService.eliminarCurso(cursoId);

        // Assert
        Optional<Curso> cursoRecuperado = cursoRepository.findById(cursoId);
        assertFalse(cursoRecuperado.isPresent(), "El curso debe haber sido eliminado");
    }

    @Test
    @DisplayName("Debe fallar al intentar eliminar un curso con ID inexistente")
    void debeFallarAlEliminarCursoInexistente() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            cursoService.eliminarCurso(999L);
        });
    }
}
