package com.utp.yachaytinkiy.presentation.controller;

import com.utp.yachaytinkiy.application.service.CursoService;
import com.utp.yachaytinkiy.application.dto.CrearCursoDTO;
import com.utp.yachaytinkiy.application.dto.CursoDTO;
import com.utp.yachaytinkiy.domain.model.Curso;
import com.utp.yachaytinkiy.domain.model.NivelCurso;
import com.utp.yachaytinkiy.config.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser; // 👈 NECESARIA
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CursoController.class)
@Import(SecurityConfig.class)
// 🛑 CORRECCIÓN CLAVE: Simula un usuario autenticado con rol DOCENTE para evitar el 403
@WithMockUser(username = "docenteTest", roles = {"DOCENTE"})
class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CursoService cursoService;

    // --- Datos de Prueba Reutilizables ---
    private final Long CURSO_ID = 1L;
    private final Long DOCENTE_ID = 5L;
    private final String TITULO_BASE = "Título de Curso Test";
    private final String DESCRIPCION_BASE = "Descripción completa del curso";

    /**
     * Crea un CrearCursoDTO válido para peticiones POST y PUT. (Objeto de
     * ENTRADA)
     */
    private CrearCursoDTO crearCrearCursoDTOValido() {
        return new CrearCursoDTO(
                TITULO_BASE,
                DESCRIPCION_BASE,
                "Tecnología",
                NivelCurso.PRINCIPIANTE.name(),
                50,
                new BigDecimal("49.99"),
                DOCENTE_ID
        );
    }

    /**
     * Crea una Entidad Curso mock para simular la respuesta del servicio en la
     * creación.
     */
    private Curso crearCursoEntidadMock() {
        Curso curso = new Curso(
                TITULO_BASE, DESCRIPCION_BASE, "Tecnología", NivelCurso.PRINCIPIANTE, null
        );
        return curso;
    }

    /**
     * Crea un CursoDTO base para simular la respuesta del servicio en las
     * consultas (GET). Usa el constructor COMPLETO de 12 argumentos. (Objeto de
     * SALIDA)
     */
    private CursoDTO crearCursoDTO(Long id, String titulo) {
        return new CursoDTO(
                id, // 1. id
                titulo, // 2. titulo
                DESCRIPCION_BASE, // 3. descripcion
                "Tecnología", // 4. categoria
                NivelCurso.INTERMEDIO.name(), // 5. nivel (como String)
                20, // 6. duracion
                new BigDecimal("50.00"), // 7. precio
                "Docente Mock", // 8. nombreDocente
                DOCENTE_ID, // 9. docenteId
                5, // 10. cantidadModulos
                15, // 11. cantidadLecciones
                LocalDateTime.now() // 12. fechaCreacion
        );
    }

    private CursoDTO crearCursoDTO() {
        return crearCursoDTO(CURSO_ID, TITULO_BASE);
    }

    // ---------------------------------------------------------------------
    //                         TESTS POST /api/cursos (crearCurso)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("POST /api/cursos debe retornar 201 CREATED si la creación es exitosa")
    void crearCursoDebeRetornar201() throws Exception {
        // Arrange
        CrearCursoDTO dto = crearCrearCursoDTOValido();
        Curso cursoGuardado = crearCursoEntidadMock();

        when(cursoService.crearCurso(any(CrearCursoDTO.class))).thenReturn(cursoGuardado);

        // Act & Assert
        mockMvc.perform(post("/api/cursos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value(TITULO_BASE));

        verify(cursoService, times(1)).crearCurso(any(CrearCursoDTO.class));
    }

    @Test
    @DisplayName("POST /api/cursos debe retornar 400 BAD REQUEST si el servicio lanza IllegalArgumentException")
    void crearCursoDebeRetornar400PorNegocio() throws Exception {
        // Arrange
        CrearCursoDTO dto = crearCrearCursoDTOValido();

        when(cursoService.crearCurso(any(CrearCursoDTO.class)))
                .thenThrow(new IllegalArgumentException("Docente no encontrado con ID: " + DOCENTE_ID));

        // Act & Assert
        mockMvc.perform(post("/api/cursos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Docente no encontrado con ID: " + DOCENTE_ID));
    }

    // ---------------------------------------------------------------------
    //                         TESTS GET /api/cursos (listarCursos)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /api/cursos debe retornar 200 OK con una lista de CursoDTO")
    void listarCursosDebeRetornarLista() throws Exception {
        // Arrange
        List<CursoDTO> listaDTO = Arrays.asList(
                crearCursoDTO(),
                crearCursoDTO(2L, "Otro Curso")
        );

        when(cursoService.listarCursos()).thenReturn(listaDTO);

        // Act & Assert
        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(CURSO_ID))
                .andExpect(jsonPath("$[1].titulo").value("Otro Curso"));
    }

    // ---------------------------------------------------------------------
    //                         TESTS GET /api/cursos/{id} (obtenerCurso)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /api/cursos/{id} debe retornar 200 OK con el CursoDTO")
    void obtenerCursoDebeRetornar200() throws Exception {
        // Arrange
        CursoDTO cursoDTO = crearCursoDTO();
        when(cursoService.obtenerCursoPorId(eq(CURSO_ID))).thenReturn(cursoDTO);

        // Act & Assert
        mockMvc.perform(get("/api/cursos/{id}", CURSO_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(CURSO_ID))
                .andExpect(jsonPath("$.titulo").value(TITULO_BASE));
    }

    @Test
    @DisplayName("GET /api/cursos/{id} debe retornar 404 NOT FOUND si el curso no existe")
    void obtenerCursoDebeRetornar404() throws Exception {
        // Arrange
        Long ID_INEXISTENTE = 99L;
        when(cursoService.obtenerCursoPorId(eq(ID_INEXISTENTE)))
                .thenThrow(new IllegalArgumentException("Curso no encontrado con ID: " + ID_INEXISTENTE));

        // Act & Assert
        mockMvc.perform(get("/api/cursos/{id}", ID_INEXISTENTE))
                .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------------
    //                         TESTS PUT /api/cursos/{id} (actualizarCurso)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("PUT /api/cursos/{id} debe retornar 200 OK si la actualización es exitosa")
    void actualizarCursoDebeRetornar200() throws Exception {
        // Arrange
        CrearCursoDTO dto = crearCrearCursoDTOValido();
        Curso cursoActualizado = crearCursoEntidadMock();

        when(cursoService.actualizarCurso(eq(CURSO_ID), any(CrearCursoDTO.class)))
                .thenReturn(cursoActualizado);

        // Act & Assert
        mockMvc.perform(put("/api/cursos/{id}", CURSO_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value(TITULO_BASE));

        verify(cursoService, times(1)).actualizarCurso(eq(CURSO_ID), any(CrearCursoDTO.class));
    }

    // ---------------------------------------------------------------------
    //                         TESTS DELETE /api/cursos/{id} (eliminarCurso)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("DELETE /api/cursos/{id} debe retornar 204 NO CONTENT si la eliminación es exitosa")
    void eliminarCursoDebeRetornar204() throws Exception {
        // Arrange
        doNothing().when(cursoService).eliminarCurso(eq(CURSO_ID));

        // Act & Assert
        mockMvc.perform(delete("/api/cursos/{id}", CURSO_ID))
                .andExpect(status().isNoContent());

        verify(cursoService, times(1)).eliminarCurso(eq(CURSO_ID));
    }

    @Test
    @DisplayName("DELETE /api/cursos/{id} debe retornar 404 NOT FOUND si el curso no existe")
    void eliminarCursoDebeRetornar404() throws Exception {
        // Arrange
        Long ID_INEXISTENTE = 99L;
        doThrow(new IllegalArgumentException("Curso no encontrado"))
                .when(cursoService).eliminarCurso(eq(ID_INEXISTENTE));

        // Act & Assert
        mockMvc.perform(delete("/api/cursos/{id}", ID_INEXISTENTE))
                .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------------
    //                         TESTS DE CONSULTA
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /api/cursos/docente/{docenteId} debe retornar 200 OK y la lista filtrada")
    void listarCursosPorDocenteDebeRetornar200() throws Exception {
        // Arrange
        List<CursoDTO> lista = Arrays.asList(crearCursoDTO());
        when(cursoService.listarCursosPorDocente(eq(DOCENTE_ID))).thenReturn(lista);

        // Act & Assert
        mockMvc.perform(get("/api/cursos/docente/{docenteId}", DOCENTE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(CURSO_ID));
    }

    @Test
    @DisplayName("GET /api/cursos/categoria/{categoria} debe retornar 200 OK y la lista filtrada")
    void buscarPorCategoriaDebeRetornar200() throws Exception {
        // Arrange
        String CATEGORIA = "Desarrollo Web";
        List<CursoDTO> lista = Arrays.asList(crearCursoDTO());
        when(cursoService.buscarCursosPorCategoria(eq(CATEGORIA))).thenReturn(lista);

        // Act & Assert
        mockMvc.perform(get("/api/cursos/categoria/{categoria}", CATEGORIA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].categoria").value("Tecnología"));
    }
}
