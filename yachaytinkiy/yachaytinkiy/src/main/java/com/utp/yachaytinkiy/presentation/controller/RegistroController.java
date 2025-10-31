package com.utp.yachaytinkiy.presentation.controller;

import com.utp.yachaytinkiy.application.service.RegistroService;
import com.utp.yachaytinkiy.application.dto.RegistroAlumnoDTO;
import com.utp.yachaytinkiy.application.dto.RegistroDocenteDTO;
import com.utp.yachaytinkiy.domain.model.Alumno;
import com.utp.yachaytinkiy.domain.model.Docente;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registro")
@CrossOrigin(origins = "*") // Para desarrollo
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @PostMapping("/alumno")
    public ResponseEntity<?> registrarAlumno(@Valid @RequestBody RegistroAlumnoDTO dto) {
        try {
            Alumno alumno = registroService.registrarAlumno(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(alumno);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/docente")
    public ResponseEntity<?> registrarDocente(@Valid @RequestBody RegistroDocenteDTO dto) {
        try {
            Docente docente = registroService.registrarDocente(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(docente);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
