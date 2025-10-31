package com.utp.yachaytinkiy.application.service;

import com.utp.yachaytinkiy.domain.model.Alumno;
import com.utp.yachaytinkiy.domain.model.Curso;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@Slf4j
public class CertificadoService {
    public void generarCertificadoInformalidad(Alumno alumno, Curso curso) {
        if (alumno == null) {
            throw new IllegalArgumentException("Alumno no puede ser null");
        }
        if (curso == null) {
            throw new IllegalArgumentException("Curso no puede ser null");
        }

        String nombreAlumno = alumno.getNombreCompleto();
        if (nombreAlumno == null || nombreAlumno.isBlank()) {
            nombreAlumno = "--";
        }

        String tituloCurso = curso.getTitulo() != null ? curso.getTitulo() : "--";
        String nombreDocente = (curso.getDocente() != null && curso.getDocente().getNombreCompleto() != null)
                ? curso.getDocente().getNombreCompleto()
                : "--";

        log.info("Generando certificado para: {} (curso: {})", nombreAlumno, tituloCurso);

        Path outDir = Paths.get("certificates");
        try {
            Files.createDirectories(outDir);
        } catch (IOException e) {
            log.error("No se pudo crear el directorio de certificados: {}", e.getMessage(), e);
            return;
        }

        String fileBaseName = String.format("certificado_informalidad_%s_%s",
                alumno.getId() != null ? alumno.getId().toString() : "anon",
                curso.getId() != null ? curso.getId().toString() : "anon");

        Path docxPath = outDir.resolve(fileBaseName + ".docx");

        try (XWPFDocument doc = new XWPFDocument()) {
            // Título principal
            XWPFParagraph title = doc.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(22);
            titleRun.setText("CERTIFICADO DE PARTICIPACIÓN");

            // Espacio
            XWPFParagraph gap = doc.createParagraph();
            gap.createRun().addBreak();

            // Texto cuerpo
            XWPFParagraph body = doc.createParagraph();
            body.setAlignment(ParagraphAlignment.BOTH);
            XWPFRun bodyRun = body.createRun();
            bodyRun.setFontSize(12);
            bodyRun.setText(String.format("Por la presente se certifica que %s ha participado en el curso titulado '%s' impartido por %s.",
                    nombreAlumno, tituloCurso, nombreDocente));
            bodyRun.addBreak();
            bodyRun.addBreak();

            // Texto con contexto peruano y datos del curso (puedes ajustar el texto)
            LocalDate hoy = LocalDate.now();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "PE"));
            XWPFParagraph info = doc.createParagraph();
            info.setAlignment(ParagraphAlignment.LEFT);
            XWPFRun infoRun = info.createRun();
            infoRun.setFontSize(11);
            infoRun.setText("Lugar: Perú");
            infoRun.addBreak();
            infoRun.setText("Fecha: " + hoy.format(fmt));
            infoRun.addBreak();
            infoRun.setText("Contexto: Certificado expedido a efectos de acreditación de participación en actividades de formación no formal (informalidad). El presente documento no constituye título profesional.");

            // Espacio antes de firmas
            XWPFParagraph gap2 = doc.createParagraph();
            gap2.createRun().addBreak();
            gap2.createRun().addBreak();

            // Firma / Responsable
            XWPFParagraph firma = doc.createParagraph();
            firma.setAlignment(ParagraphAlignment.LEFT);
            XWPFRun firmaRun = firma.createRun();
            firmaRun.setFontSize(12);
            firmaRun.setText("Atentamente,");
            firmaRun.addBreak();
            firmaRun.addBreak();
            firmaRun.setText(nombreDocente);
            firmaRun.addBreak();
            firmaRun.setText("Docente responsable");

            // Guardar DOCX
            try (OutputStream out = new FileOutputStream(docxPath.toFile())) {
                doc.write(out);
            }

            log.info("Certificado DOCX generado: {}", docxPath.toAbsolutePath());

        } catch (IOException e) {
            log.error("Error generando certificado DOCX: {}", e.getMessage(), e);
        }
    }
}
