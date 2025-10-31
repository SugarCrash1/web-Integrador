package com.utp.yachaytinkiy.presentation.controller;

import com.utp.yachaytinkiy.application.service.InscripcionService;
import com.utp.yachaytinkiy.application.dto.InscripcionDTO;
import com.utp.yachaytinkiy.application.dto.ProgresoDTO;
import com.utp.yachaytinkiy.domain.model.Inscripcion;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inscripciones")
@CrossOrigin(origins = "*")
public class InscripcionController {

    private final InscripcionService inscripcionService;

    public InscripcionController(InscripcionService inscripcionService) {
        this.inscripcionService = inscripcionService;
    }

    @PostMapping
    public ResponseEntity<?> inscribirAlumno(
            @RequestParam Long alumnoId,
            @RequestParam Long cursoId) {
        try {
            Inscripcion inscripcion = inscripcionService.inscribirAlumno(alumnoId, cursoId);
            return ResponseEntity.status(HttpStatus.CREATED).body(inscripcion);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{inscripcionId}/lecciones/{leccionId}/completar")
    public ResponseEntity<?> marcarLeccionCompletada(
            @PathVariable Long inscripcionId,
            @PathVariable Long leccionId) {
        try {
            Inscripcion inscripcion = inscripcionService.marcarLeccionCompletada(
                    inscripcionId, leccionId
            );
            return ResponseEntity.ok(inscripcion);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{inscripcionId}/progreso")
    public ResponseEntity<?> obtenerProgreso(@PathVariable Long inscripcionId) {
        try {
            ProgresoDTO progreso = inscripcionService.obtenerProgreso(inscripcionId);
            return ResponseEntity.ok(progreso);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/alumno/{alumnoId}")
    public ResponseEntity<List<InscripcionDTO>> listarInscripcionesPorAlumno(
            @PathVariable Long alumnoId) {
        List<InscripcionDTO> inscripciones
                = inscripcionService.listarInscripcionesPorAlumno(alumnoId);
        return ResponseEntity.ok(inscripciones);
    }

    @GetMapping("/curso/{cursoId}")
    public ResponseEntity<List<InscripcionDTO>> listarInscripcionesPorCurso(
            @PathVariable Long cursoId) {
        List<InscripcionDTO> inscripciones
                = inscripcionService.listarInscripcionesPorCurso(cursoId);
        return ResponseEntity.ok(inscripciones);
    }

    @GetMapping("/alumno/{alumnoId}/curso/{cursoId}")
    public ResponseEntity<?> obtenerInscripcion(
            @PathVariable Long alumnoId,
            @PathVariable Long cursoId) {
        try {
            InscripcionDTO inscripcion
                    = inscripcionService.obtenerInscripcion(alumnoId, cursoId);
            return ResponseEntity.ok(inscripcion);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
