package com.utp.yachaytinkiy.application.service;

import com.utp.yachaytinkiy.application.dto.ProgresoDTO;
import com.utp.yachaytinkiy.domain.model.*;
import com.utp.yachaytinkiy.domain.repository.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

// 1. Levanta el contexto completo de Spring Boot
@SpringBootTest
// 2. Usa la configuración de la base de datos H2
@ActiveProfiles("test")
// 3. Cada test se ejecuta en una transacción que se revierte al final
@Transactional
class InscripcionServiceIT {

    // 4. Inyecta los componentes REALES, no mocks
    @Autowired
    private InscripcionService inscripcionService;

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private LeccionRepository leccionRepository; // Necesario para obtener la lección

    @Test
    @DisplayName("INTEGRATION: Debe marcar lección como completada y calcular progreso")
    void debeMarcarLeccionComoCompletada() {
        // --- Arrange: Crear y guardar entidades REALES en la BD H2 ---

        // 1. Crear y guardar un Docente
        Docente docente = new Docente("docente@mail.com", "Password123!", "Docente Prueba", "Area", "Titulo", "Bio");
        docente = docenteRepository.save(docente);

        // 2. Crear un Curso con estructura real
        Curso curso = new Curso("Curso de Java", "Desc", "Prog", NivelCurso.PRINCIPIANTE, docente);
        Modulo modulo = curso.agregarModulo("Modulo 1", 1);
        modulo.agregarLeccion("Leccion 1", TipoContenido.VIDEO, 1);
        modulo.agregarLeccion("Leccion 2", TipoContenido.VIDEO, 2);
        curso = cursoRepository.save(curso); // Al guardar el curso, se guardan módulos y lecciones en cascada

        // 3. Crear y guardar un Alumno
        Alumno alumno = new Alumno("alumno@mail.com", "Password123!", "Alumno Prueba");
        alumno = alumnoRepository.save(alumno);

        // 4. Inscribir al alumno (esto crea la inscripción)
        Inscripcion inscripcion = inscripcionService.inscribirAlumno(alumno.getId(), curso.getId());

        // Obtenemos la lección que vamos a completar. Ya tiene un ID real asignado por la BD.
        Leccion leccionACompletar = leccionRepository.findAll().get(0);

        // --- Act ---
        inscripcionService.marcarLeccionCompletada(inscripcion.getId(), leccionACompletar.getId());

        // --- Assert ---
        // Buscamos la inscripción actualizada desde la base de datos para verificar su estado
        Inscripcion inscripcionActualizada = inscripcionRepository.findById(inscripcion.getId()).orElseThrow();

        // Verificamos que el progreso es 50% (1 de 2 lecciones completadas)
        assertEquals(50.0f, inscripcionActualizada.getProgreso(), 0.01f);
        assertTrue(inscripcionActualizada.esLeccionCompletada(leccionACompletar));
        assertEquals(1, inscripcionActualizada.getCantidadLeccionesCompletadas());
    }

    @Test
    @DisplayName("INTEGRATION: Debe obtener progreso del alumno correctamente")
    void debeObtenerProgresoDelAlumno() {
        // --- Arrange ---
        Docente docente = docenteRepository.save(new Docente("docente@mail.com", "Password123!", "Docente Prueba", "Area", "Titulo", "Bio"));
        Curso curso = new Curso("Curso de Java", "Desc", "Prog", NivelCurso.PRINCIPIANTE, docente);
        Modulo modulo = curso.agregarModulo("Modulo 1", 1);
        modulo.agregarLeccion("Leccion 1", TipoContenido.VIDEO, 1);
        modulo.agregarLeccion("Leccion 2", TipoContenido.VIDEO, 2);
        modulo.agregarLeccion("Leccion 3", TipoContenido.VIDEO, 3);
        modulo.agregarLeccion("Leccion 4", TipoContenido.VIDEO, 4);
        curso = cursoRepository.save(curso);

        Alumno alumno = alumnoRepository.save(new Alumno("alumno@mail.com", "Password123!", "Alumno Prueba"));
        Inscripcion inscripcion = inscripcionService.inscribirAlumno(alumno.getId(), curso.getId());

        // Marcamos 3 de 4 lecciones como completadas
        List<Leccion> lecciones = leccionRepository.findAll();
        inscripcionService.marcarLeccionCompletada(inscripcion.getId(), lecciones.get(0).getId());
        inscripcionService.marcarLeccionCompletada(inscripcion.getId(), lecciones.get(1).getId());
        inscripcionService.marcarLeccionCompletada(inscripcion.getId(), lecciones.get(2).getId());

        // --- Act ---
        ProgresoDTO progresoDTO = inscripcionService.obtenerProgreso(inscripcion.getId());

        // --- Assert ---
        assertNotNull(progresoDTO);
        assertEquals(75.0f, progresoDTO.getPorcentajeProgreso(), 0.01f);
        assertEquals(3, progresoDTO.getLeccionesCompletadas());
        assertEquals(4, progresoDTO.getTotalLecciones());
    }
}
