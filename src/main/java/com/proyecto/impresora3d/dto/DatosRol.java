package com.proyecto.impresora3d.dto;

import com.proyecto.impresora3d.entity.Roles;
import jakarta.validation.constraints.NotBlank;

public record DatosRol(@NotBlank String nombre, String descripcion, String estado) {
    public Roles aRol() {
        return new Roles(null, nombre, descripcion, estado);
    }
}
