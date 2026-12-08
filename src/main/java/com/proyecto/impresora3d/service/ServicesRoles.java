package com.proyecto.impresora3d.service;

import com.proyecto.impresora3d.entity.Roles;

import java.util.List;

public interface ServicesRoles {
    List<Roles> listar();

    Roles consultar(long id);

    Roles crear(Roles datos);

    Roles actualizar(long id, Roles datos);

    Roles actualizarEstado(long id, String estado);

    void desactivar(long id);
}
