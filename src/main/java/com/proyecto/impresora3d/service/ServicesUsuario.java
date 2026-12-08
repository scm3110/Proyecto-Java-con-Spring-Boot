package com.proyecto.impresora3d.service;

import com.proyecto.impresora3d.entity.Usuario;

import java.util.List;

public interface ServicesUsuario {
    List<Usuario> listar();

    Usuario consultar(long id);

    Usuario crear(Usuario datos, String password);

    Usuario actualizar(long id, Usuario datos, String password);

    Usuario actualizarEstado(long id, String estado);

    void desactivar(long id);
}
