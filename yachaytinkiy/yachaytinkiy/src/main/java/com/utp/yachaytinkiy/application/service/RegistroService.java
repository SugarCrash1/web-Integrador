package com.utp.yachaytinkiy.application.service;

import com.utp.yachaytinkiy.domain.model.Alumno;
import com.utp.yachaytinkiy.domain.model.Docente;
import com.utp.yachaytinkiy.domain.repository.AlumnoRepository;
import com.utp.yachaytinkiy.domain.repository.DocenteRepository;
import com.utp.yachaytinkiy.application.dto.RegistroAlumnoDTO;
import com.utp.yachaytinkiy.application.dto.RegistroDocenteDTO;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {

    private final AlumnoRepository alumnoRepository;
    private final DocenteRepository docenteRepository;

    public RegistroService(AlumnoRepository alumnoRepository,
            DocenteRepository docenteRepository) {
        this.alumnoRepository = alumnoRepository;
        this.docenteRepository = docenteRepository;
    }

    @Transactional
    public Alumno registrarAlumno(RegistroAlumnoDTO dto) {
        // Validar que el email no exista
        if (alumnoRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario con el email: " + dto.getEmail()
            );
        }

        // Crear y guardar el alumno
        Alumno alumno = new Alumno(
                dto.getEmail(),
                dto.getPassword(),
                dto.getNombreCompleto()
        );

        return alumnoRepository.save(alumno);
    }

    @Transactional
    public Docente registrarDocente(RegistroDocenteDTO dto) {
        // Validar que el email no exista
        if (docenteRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario con el email: " + dto.getEmail()
            );
        }

        // Crear y guardar el docente
        Docente docente = new Docente(
                dto.getEmail(),
                dto.getPassword(),
                dto.getNombreCompleto(),
                dto.getEspecialidad(),
                dto.getGradoAcademico(),
                dto.getBiografia()
        );

        return docenteRepository.save(docente);
    }
}
