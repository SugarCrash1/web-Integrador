package com.utp.yachaytinkiy.application.service;

import com.utp.yachaytinkiy.application.dto.CrearCursoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ValidadorPeruService {
    public void validarCursoInformalidad(CrearCursoDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("DTO requerido");
        }

        // El DTO en este proyecto usa 'titulo' en lugar de 'nombre'
        if (dto.getTitulo() == null || dto.getTitulo().isBlank()) {
            throw new IllegalArgumentException("Nombre del curso requerido");
        }

        if (dto.getNivel() == null || dto.getNivel().isBlank()) {
            throw new IllegalArgumentException("Nivel del curso requerido");
        }

        if (dto.getCategoria() == null || dto.getCategoria().isBlank()) {
            throw new IllegalArgumentException("Categoría del curso requerida");
        }

        // Validaciones adicionales orientadas a informalidad (opcional)
        // Ej: duración razonable
        if (dto.getDuracion() != null) {
            int dur = dto.getDuracion();
            if (dur < 1 || dur > 200) {
                throw new IllegalArgumentException("Duración del curso fuera de rango (1-200 horas)");
            }
        }

        // Precio puede ser null (gratuito) o >= 0
        if (dto.getPrecio() != null && dto.getPrecio().signum() < 0) {
            throw new IllegalArgumentException("Precio no puede ser negativo");
        }

        log.debug("Validación de curso para informalidad exitosa: titulo='{}', nivel='{}', categoria='{}'",
                dto.getTitulo(), dto.getNivel(), dto.getCategoria());
    }
}
