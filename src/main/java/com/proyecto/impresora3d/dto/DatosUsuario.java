package com.proyecto.impresora3d.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.proyecto.impresora3d.entity.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DatosUsuario(
        @NotBlank String nombres,
        @NotBlank String apellidos,
        @NotBlank String numero_documento,
        @NotBlank @Email(regexp = "^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$") String correo,
        String telefono,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password,
        String estado,
        Boolean cambiar_clave,
        @NotNull @Positive @Max(4_294_967_295L) Long id_rol,
        @NotNull @Positive Integer id_laboratorio) {

    public DatosUsuario {
        if (correo != null) {
            correo = correo.strip();
        }
    }

    public Usuario aUsuario() {
        return new Usuario(null, nombres, apellidos, numero_documento, correo, telefono, null,
                estado, cambiar_clave, id_rol, id_laboratorio);
    }

    @Override
    public String toString() {
        return "DatosUsuario";
    }
}
