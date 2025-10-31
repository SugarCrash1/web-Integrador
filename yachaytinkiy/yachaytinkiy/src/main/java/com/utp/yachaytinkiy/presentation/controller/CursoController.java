package com.utp.yachaytinkiy.presentation.controller;

import com.utp.yachaytinkiy.application.service.CursoService;
import com.utp.yachaytinkiy.application.dto.CrearCursoDTO;
import com.utp.yachaytinkiy.application.dto.CursoDTO;
import com.utp.yachaytinkiy.domain.model.Curso;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
@CrossOrigin(origins = "*")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @PostMapping
    public ResponseEntity<?> crearCurso(@Valid @RequestBody CrearCursoDTO dto) {
        try {
            Curso curso = cursoService.crearCurso(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(curso);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<CursoDTO>> listarCursos() {
        List<CursoDTO> cursos = cursoService.listarCursos();
        return ResponseEntity.ok(cursos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerCurso(@PathVariable Long id) {
        try {
            CursoDTO curso = cursoService.obtenerCursoPorId(id);
            return ResponseEntity.ok(curso);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/docente/{docenteId}")
    public ResponseEntity<List<CursoDTO>> listarCursosPorDocente(
            @PathVariable Long docenteId) {
        List<CursoDTO> cursos = cursoService.listarCursosPorDocente(docenteId);
        return ResponseEntity.ok(cursos);
    }

    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<CursoDTO>> buscarPorCategoria(
            @PathVariable String categoria) {
        List<CursoDTO> cursos = cursoService.buscarCursosPorCategoria(categoria);
        return ResponseEntity.ok(cursos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCurso(
            @PathVariable Long id,
            @Valid @RequestBody CrearCursoDTO dto) {
        try {
            Curso curso = cursoService.actualizarCurso(id, dto);
            return ResponseEntity.ok(curso);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarCurso(@PathVariable Long id) {
        try {
            cursoService.eliminarCurso(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
