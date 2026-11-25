package com.proyecto.impresora3d.services;

import com.proyecto.impresora3d.entity.Permisos;

public class ServicesPermisos {
    public String validarPermiso(Permisos p) {

        String mensaje = "";

        if (p.getId_permiso() < 0) {
            mensaje += "El ID del permiso no puede ser negativo. ";
        }

        if (p.getModulo() == null || p.getModulo().trim().isEmpty()) {
            mensaje += "El módulo no puede estar vacío. ";
        } else if (p.getModulo().trim().length() > 50) {
            mensaje += "El módulo no puede superar 50 caracteres. ";
        }

        if (p.getAccion() == null || p.getAccion().trim().isEmpty()) {
            mensaje += "La acción no puede estar vacía. ";
        } else if (p.getAccion().trim().length() > 30) {
            mensaje += "La acción no puede superar 30 caracteres. ";
        }

        if (p.getDescripcion() == null ||
                p.getDescripcion().trim().isEmpty()) {
            mensaje += "La descripción no puede estar vacía. ";
        } else if (p.getDescripcion().trim().length() > 255) {
            mensaje += "La descripción no puede superar 255 caracteres. ";
        }

        return mensaje;
    }
}
