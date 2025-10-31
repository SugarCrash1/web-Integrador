package com.utp.yachaytinkiy.presentation.controller;

import com.utp.yachaytinkiy.application.service.InscripcionService;
import com.utp.yachaytinkiy.application.dto.InscripcionDTO;
import com.utp.yachaytinkiy.application.dto.ProgresoDTO;
import com.utp.yachaytinkiy.domain.model.Inscripcion;
import com.utp.yachaytinkiy.config.SecurityConfig;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InscripcionController.class)
@Import(SecurityConfig.class)
// 🛑 CORRECCIÓN CLAVE: Simula un usuario autenticado con rol ALUMNO
@WithMockUser(username = "alumnoTest", roles = {"ALUMNO"})
class InscripcionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InscripcionService inscripcionService;

    // --- Constantes de Prueba ---
    private final Long INSCRIPCION_ID = 1L;
    private final Long ALUMNO_ID = 10L;
    private final Long CURSO_ID = 20L;
    private final Long LECCION_ID = 30L;

    // --- Mocks de Datos ---
    /**
     * Crea un InscripcionDTO mock para simular la respuesta del servicio en
     * consultas.
     */
    private InscripcionDTO crearInscripcionDTO() {
        return new InscripcionDTO(
                INSCRIPCION_ID,
                ALUMNO_ID,
                "Nombre Alumno Mock",
                CURSO_ID,
                "Título Curso Mock",
                50.0f, // progreso
                LocalDateTime.now(),
                5, // leccionesCompletadas
                10, // totalLecciones
                false // completado
        );
    }

    /**
     * Crea un ProgresoDTO mock para simular la respuesta del servicio.
     */
    private ProgresoDTO crearProgresoDTO() {
        ProgresoDTO dto = new ProgresoDTO();
        dto.setInscripcionId(INSCRIPCION_ID);
        dto.setTituloCurso("Título Curso Mock");
        dto.setPorcentajeProgreso(50.0f);
        dto.setLeccionesCompletadas(5);
        dto.setTotalLecciones(10);
        dto.setCompletado(false);
        // Omitimos la lista de módulos para simplificar el test JSON
        return dto;
    }

    /**
     * Crea una Inscripcion mock.
     */
    private Inscripcion crearInscripcionEntidadMock() {
        // Mockeamos la entidad ya que es compleja de instanciar completamente en un test slice
        Inscripcion inscripcion = mock(Inscripcion.class);
        when(inscripcion.getId()).thenReturn(INSCRIPCION_ID);
        // Opcional: mockear otros getters si se necesitan en la respuesta del body, 
        // pero dado que el controlador devuelve la entidad cruda, solo probamos que el ID esté.
        return inscripcion;
    }

    // ---------------------------------------------------------------------
    //                         TESTS POST /api/inscripciones (inscribirAlumno)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("POST /api/inscripciones debe retornar 201 CREATED si la inscripción es exitosa")
    void inscribirAlumnoDebeRetornar201() throws Exception {
        // Arrange
        Inscripcion inscripcionGuardada = crearInscripcionEntidadMock();
        when(inscripcionService.inscribirAlumno(eq(ALUMNO_ID), eq(CURSO_ID)))
                .thenReturn(inscripcionGuardada);

        // Act & Assert
        mockMvc.perform(post("/api/inscripciones")
                .param("alumnoId", String.valueOf(ALUMNO_ID))
                .param("cursoId", String.valueOf(CURSO_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(INSCRIPCION_ID));

        verify(inscripcionService, times(1)).inscribirAlumno(ALUMNO_ID, CURSO_ID);
    }

    @Test
    @DisplayName("POST /api/inscripciones debe retornar 400 BAD REQUEST si hay error de negocio (ya inscrito)")
    void inscribirAlumnoDebeRetornar400PorIllegalStateException() throws Exception {
        // Arrange
        String MENSAJE_ERROR = "El alumno ya esta inscrito en este curso";
        when(inscripcionService.inscribirAlumno(any(), any()))
                .thenThrow(new IllegalStateException(MENSAJE_ERROR));

        // Act & Assert
        mockMvc.perform(post("/api/inscripciones")
                .param("alumnoId", String.valueOf(ALUMNO_ID))
                .param("cursoId", String.valueOf(CURSO_ID)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(MENSAJE_ERROR));
    }

    @Test
    @DisplayName("POST /api/inscripciones debe retornar 400 BAD REQUEST si hay error de validación (no existe curso/alumno)")
    void inscribirAlumnoDebeRetornar400PorIllegalArgumentException() throws Exception {
        // Arrange
        String MENSAJE_ERROR = "Alumno no encontrado con ID: " + ALUMNO_ID;
        when(inscripcionService.inscribirAlumno(any(), any()))
                .thenThrow(new IllegalArgumentException(MENSAJE_ERROR));

        // Act & Assert
        mockMvc.perform(post("/api/inscripciones")
                .param("alumnoId", String.valueOf(ALUMNO_ID))
                .param("cursoId", String.valueOf(CURSO_ID)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(MENSAJE_ERROR));
    }

    // ---------------------------------------------------------------------
    //                         TESTS POST /lecciones/completar (marcarLeccionCompletada)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("POST /.../completar debe retornar 200 OK si la lección se marca con éxito")
    void marcarLeccionCompletadaDebeRetornar200() throws Exception {
        // Arrange
        Inscripcion inscripcionActualizada = crearInscripcionEntidadMock();
        when(inscripcionService.marcarLeccionCompletada(eq(INSCRIPCION_ID), eq(LECCION_ID)))
                .thenReturn(inscripcionActualizada);

        // Act & Assert
        mockMvc.perform(post("/api/inscripciones/{inscripcionId}/lecciones/{leccionId}/completar", INSCRIPCION_ID, LECCION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(INSCRIPCION_ID));

        verify(inscripcionService, times(1)).marcarLeccionCompletada(INSCRIPCION_ID, LECCION_ID);
    }

    @Test
    @DisplayName("POST /.../completar debe retornar 400 BAD REQUEST si la lección no pertenece al curso")
    void marcarLeccionCompletadaDebeRetornar400PorNegocio() throws Exception {
        // Arrange
        String MENSAJE_ERROR = "La leccion no pertenece a este curso";
        when(inscripcionService.marcarLeccionCompletada(any(), any()))
                .thenThrow(new IllegalArgumentException(MENSAJE_ERROR));

        // Act & Assert
        mockMvc.perform(post("/api/inscripciones/{inscripcionId}/lecciones/{leccionId}/completar", INSCRIPCION_ID, LECCION_ID))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(MENSAJE_ERROR));
    }

    // ---------------------------------------------------------------------
    //                         TESTS GET /progreso (obtenerProgreso)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /.../progreso debe retornar 200 OK con el ProgresoDTO")
    void obtenerProgresoDebeRetornar200() throws Exception {
        // Arrange
        ProgresoDTO progresoDTO = crearProgresoDTO();
        when(inscripcionService.obtenerProgreso(eq(INSCRIPCION_ID))).thenReturn(progresoDTO);

        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/{inscripcionId}/progreso", INSCRIPCION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inscripcionId").value(INSCRIPCION_ID))
                .andExpect(jsonPath("$.porcentajeProgreso").value(50.0f));

        verify(inscripcionService, times(1)).obtenerProgreso(INSCRIPCION_ID);
    }

    @Test
    @DisplayName("GET /.../progreso debe retornar 404 NOT FOUND si la inscripción no existe")
    void obtenerProgresoDebeRetornar404() throws Exception {
        // Arrange
        when(inscripcionService.obtenerProgreso(any()))
                .thenThrow(new IllegalArgumentException("Inscripcion no encontrada"));

        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/{inscripcionId}/progreso", 99L))
                .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------------
    //                         TESTS GET /alumno/{alumnoId} (listarInscripcionesPorAlumno)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /alumno/{alumnoId} debe retornar 200 OK con lista de InscripcionDTO")
    void listarInscripcionesPorAlumnoDebeRetornar200() throws Exception {
        // Arrange
        List<InscripcionDTO> listaDTO = Arrays.asList(
                crearInscripcionDTO(),
                crearInscripcionDTO()
        );
        when(inscripcionService.listarInscripcionesPorAlumno(eq(ALUMNO_ID))).thenReturn(listaDTO);

        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/alumno/{alumnoId}", ALUMNO_ID))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2));

        verify(inscripcionService, times(1)).listarInscripcionesPorAlumno(ALUMNO_ID);
    }

    // ---------------------------------------------------------------------
    //                         TESTS GET /curso/{cursoId} (listarInscripcionesPorCurso)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /curso/{cursoId} debe retornar 200 OK con lista de InscripcionDTO")
    void listarInscripcionesPorCursoDebeRetornar200() throws Exception {
        // Arrange
        List<InscripcionDTO> listaDTO = Arrays.asList(crearInscripcionDTO());
        when(inscripcionService.listarInscripcionesPorCurso(eq(CURSO_ID))).thenReturn(listaDTO);

        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/curso/{cursoId}", CURSO_ID))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1));

        verify(inscripcionService, times(1)).listarInscripcionesPorCurso(CURSO_ID);
    }

    // ---------------------------------------------------------------------
    //                         TESTS GET /alumno/{alumnoId}/curso/{cursoId} (obtenerInscripcion)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /alumno/{alumnoId}/curso/{cursoId} debe retornar 200 OK con el InscripcionDTO")
    void obtenerInscripcionDebeRetornar200() throws Exception {
        // Arrange
        InscripcionDTO inscripcionDTO = crearInscripcionDTO();
        when(inscripcionService.obtenerInscripcion(eq(ALUMNO_ID), eq(CURSO_ID)))
                .thenReturn(inscripcionDTO);

        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/alumno/{alumnoId}/curso/{cursoId}", ALUMNO_ID, CURSO_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(INSCRIPCION_ID))
                .andExpect(jsonPath("$.alumnoId").value(ALUMNO_ID));

        verify(inscripcionService, times(1)).obtenerInscripcion(ALUMNO_ID, CURSO_ID);
    }

    @Test
    @DisplayName("GET /alumno/{alumnoId}/curso/{cursoId} debe retornar 404 NOT FOUND si la inscripción no existe")
    void obtenerInscripcionDebeRetornar404() throws Exception {
        // Arrange
        when(inscripcionService.obtenerInscripcion(any(), any()))
                .thenThrow(new IllegalArgumentException("No se encontro inscripcion"));

        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/alumno/{alumnoId}/curso/{cursoId}", ALUMNO_ID, 99L))
                .andExpect(status().isNotFound());
    }
}
