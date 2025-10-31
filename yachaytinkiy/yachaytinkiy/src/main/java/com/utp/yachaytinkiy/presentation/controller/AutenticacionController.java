package com.utp.yachaytinkiy.presentation.controller;

import com.utp.yachaytinkiy.application.service.AutenticacionService;
import com.utp.yachaytinkiy.application.dto.LoginDTO;
import com.utp.yachaytinkiy.application.dto.UsuarioAutenticadoDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AutenticacionController {

    private final AutenticacionService autenticacionService;

    public AutenticacionController(AutenticacionService autenticacionService) {
        this.autenticacionService = autenticacionService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            UsuarioAutenticadoDTO usuario = autenticacionService.login(loginDTO);
            return ResponseEntity.ok(usuario);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
