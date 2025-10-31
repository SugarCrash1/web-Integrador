package com.utp.yachaytinkiy.application.service;

import com.utp.yachaytinkiy.domain.model.*;
import com.utp.yachaytinkiy.domain.repository.CursoRepository;
import com.utp.yachaytinkiy.domain.repository.DocenteRepository;
import com.utp.yachaytinkiy.application.dto.CrearCursoDTO;
import com.utp.yachaytinkiy.application.dto.CursoDTO;
import com.utp.yachaytinkiy.application.mapper.CursoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import java.util.stream.Collectors;

@Service
@Slf4j
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DocenteRepository docenteRepository;
    private final CursoMapper cursoMapper;
    private final ValidadorPeruService validadorPeruService;

    public CursoService(CursoRepository cursoRepository,
            DocenteRepository docenteRepository,
            CursoMapper cursoMapper,
            ValidadorPeruService validadorPeruService) {
        this.cursoRepository = cursoRepository;
        this.docenteRepository = docenteRepository;
        this.cursoMapper = cursoMapper;
        this.validadorPeruService = validadorPeruService;
    }

    @Transactional
    public Curso crearCurso(CrearCursoDTO dto) {
        // Validar que el docente exista
        Docente docente = docenteRepository.findById(dto.getDocenteId())
                .orElseThrow(() -> new IllegalArgumentException(
                "Docente no encontrado con ID: " + dto.getDocenteId()
        ));

        // Convertir String a Enum
        NivelCurso nivel = NivelCurso.valueOf(dto.getNivel().toUpperCase());

        // Crear el curso
        Curso curso = new Curso(
                dto.getTitulo(),
                dto.getDescripcion(),
                dto.getCategoria(),
                nivel,
                docente
        );

        curso.setDuracion(dto.getDuracion());

        if (dto.getPrecio() != null) {
            curso.setPrecio(dto.getPrecio());
        }

        return cursoRepository.save(curso);
    }

    @Transactional
    public Curso crearCursoInformalidad(CrearCursoDTO cursoDTO) {
        // Usar los nombres reales del DTO: 'titulo' en lugar de 'nombre'
        log.info("Creando nuevo curso de informalidad: {}", cursoDTO.getTitulo());

        try {
            // Validar curso específico para contexto peruano
            validadorPeruService.validarCursoInformalidad(cursoDTO);

            // Validar que el docente exista
            Docente docente = docenteRepository.findById(cursoDTO.getDocenteId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Docente no encontrado con ID: " + cursoDTO.getDocenteId()
                    ));

            NivelCurso nivel = NivelCurso.valueOf(cursoDTO.getNivel().toUpperCase());

            Curso curso = new Curso(
                    cursoDTO.getTitulo(),
                    cursoDTO.getDescripcion(),
                    cursoDTO.getCategoria(),
                    nivel,
                    docente
            );

            curso.setDuracion(cursoDTO.getDuracion());
            if (cursoDTO.getPrecio() != null) {
                curso.setPrecio(cursoDTO.getPrecio());
            }

            Curso cursoGuardado = cursoRepository.save(curso);

            log.debug("Curso creado exitosamente - ID: {}, Título: {}",
                    cursoGuardado.getId(), cursoGuardado.getTitulo());

            return cursoGuardado;

        } catch (Exception e) {
            log.error("Error creando curso de informalidad: {}", cursoDTO.getTitulo(), e);
            throw new RuntimeException("No se pudo crear el curso para el contexto peruano", e);
        }
    }

    private void validarCursoPeruano(CrearCursoDTO cursoDTO) {
        log.debug("Validando curso para contexto peruano: {}", cursoDTO.getTitulo());
        // Lógica de validación específica para Perú si se requiere adicionalmente
        // Actualmente delegamos a ValidadorPeruService desde crearCursoInformalidad
    }

    @Transactional(readOnly = true)
    public CursoDTO obtenerCursoPorId(Long id) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                "Curso no encontrado con ID: " + id
        ));

        return cursoMapper.toDTO(curso);
    }

    @Transactional(readOnly = true)
    public List<CursoDTO> listarCursos() {
        return cursoRepository.findAll().stream()
                .map(cursoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CursoDTO> listarCursosPorDocente(Long docenteId) {
        return cursoRepository.findByDocenteId(docenteId).stream()
                .map(cursoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CursoDTO> buscarCursosPorCategoria(String categoria) {
        return cursoRepository.findByCategoria(categoria).stream()
                .map(cursoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public Curso actualizarCurso(Long id, CrearCursoDTO dto) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                "Curso no encontrado con ID: " + id
        ));

        // Actualizar campos
        curso.setTitulo(dto.getTitulo());
        curso.setDescripcion(dto.getDescripcion());
        curso.setCategoria(dto.getCategoria());
        curso.setNivel(NivelCurso.valueOf(dto.getNivel().toUpperCase()));
        curso.setDuracion(dto.getDuracion());

        if (dto.getPrecio() != null) {
            curso.setPrecio(dto.getPrecio());
        }

        return cursoRepository.save(curso);
    }

    @Transactional
    public void eliminarCurso(Long id) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                "Curso no encontrado con ID: " + id
        ));

        cursoRepository.delete(curso);
    }
}
