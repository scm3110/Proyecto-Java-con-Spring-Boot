package com.proyecto.impresora3d.dto;

import jakarta.validation.constraints.NotBlank;

public record DatosEstado(@NotBlank String estado) {
}
