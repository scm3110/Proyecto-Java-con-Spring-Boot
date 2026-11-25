package com.proyecto.impresora3d.service.impl;

import com.proyecto.impresora3d.exception.ExcepcionCrud;

import java.util.Locale;

final class ValidacionCrud {
    private ValidacionCrud() {
    }

    static void validarId(Long id, String campo) {
        if (id == null || id < 1 || id > 4_294_967_295L) {
            throw solicitudInvalida(campo + " debe ser un identificador válido.");
        }
    }

    static String texto(String valor, String campo, int maximo, boolean obligatorio) {
        String limpio = valor == null ? null : valor.strip();
        if (limpio == null || limpio.isEmpty()) {
            if (obligatorio) {
                throw solicitudInvalida(campo + " es obligatorio.");
            }
            return null;
        }
        if (limpio.codePointCount(0, limpio.length()) > maximo) {
            throw solicitudInvalida(campo + " no puede superar " + maximo + " caracteres.");
        }
        return limpio;
    }

    static String estado(String estado) {
        if (estado == null) {
            return null;
        }
        String normalizado = estado.strip().toLowerCase(Locale.ROOT);
        if (!normalizado.equals("activo") && !normalizado.equals("inactivo")) {
            throw solicitudInvalida("El estado debe ser activo o inactivo.");
        }
        return normalizado;
    }

    static ExcepcionCrud solicitudInvalida(String mensaje) {
        return new ExcepcionCrud(ExcepcionCrud.Tipo.DATOS_INVALIDOS, mensaje);
    }

    static ExcepcionCrud noEncontrado(String recurso) {
        return new ExcepcionCrud(ExcepcionCrud.Tipo.RECURSO_NO_ENCONTRADO, recurso + " no encontrado.");
    }
}
