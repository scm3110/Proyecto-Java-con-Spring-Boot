package com.proyecto.impresora3d.dto;

import com.proyecto.impresora3d.entity.Usuario;

public record UsuarioRespuesta(
        Long id_usuario, String nombres, String apellidos, String numero_documento,
        String correo, String telefono, String estado, Boolean cambiar_clave,
        Long id_rol, Integer id_laboratorio, String nombre_rol) {

    public static UsuarioRespuesta de(Usuario usuario) {
        return new UsuarioRespuesta(usuario.getId_usuario(), usuario.getNombres(), usuario.getApellidos(),
                usuario.getNumero_documento(), usuario.getCorreo(), usuario.getTelefono(), usuario.getEstado(),
                usuario.getCambiar_clave(), usuario.getId_rol(), usuario.getId_laboratorio(),
                usuario.getNombreRol());
    }
}
