package com.utp.yachaytinkiy.application.mapper;

import com.utp.yachaytinkiy.domain.model.Curso;
import com.utp.yachaytinkiy.application.dto.CursoDTO;

import org.springframework.stereotype.Component;

@Component
public class CursoMapper {

    public CursoDTO toDTO(Curso curso) {
        if (curso == null) {
            return null;
        }

        return new CursoDTO(
                curso.getId(),
                curso.getTitulo(),
                curso.getDescripcion(),
                curso.getCategoria(),
                curso.getNivel().name(),
                curso.getDuracion(),
                curso.getPrecio(),
                curso.getDocente().getNombreCompleto(),
                curso.getDocente().getId(),
                curso.getModulos().size(),
                curso.getCantidadLecciones(),
                curso.getFechaCreacion()
        );
    }
}
