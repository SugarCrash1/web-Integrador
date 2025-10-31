package com.utp.yachaytinkiy.domain.validator;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
@Component
public class ValidadorPeru {

    /**
     * Valida un DNI peruano simple: sólo dígitos y longitud 8.
     * Devuelve false si el valor es null o no cumple el formato básico.
     */
    public boolean validarDNI(String dni) {
        if (dni == null) {
            return false;
        }
        String trimmed = dni.trim();
        return StringUtils.isNumeric(trimmed) && trimmed.length() == 8;
    }
}
