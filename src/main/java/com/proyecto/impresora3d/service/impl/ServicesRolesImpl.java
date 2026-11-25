package com.proyecto.impresora3d.service.impl;

import com.proyecto.impresora3d.service.ServicesRoles;
import com.proyecto.impresora3d.entity.Roles;
import com.proyecto.impresora3d.repository.RepositoryRoles;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static com.proyecto.impresora3d.service.impl.ValidacionCrud.*;

@Service
public class ServicesRolesImpl implements ServicesRoles {
    private final RepositoryRoles roles;

    public ServicesRolesImpl(RepositoryRoles roles) {
        this.roles = roles;
    }

    @Override
    public List<Roles> listar() {
        return roles.listar();
    }

    @Override
    public Roles consultar(long id) {
        validarId(id, "El ID del rol");
        return buscar(id);
    }

    @Transactional
    @Override
    public Roles crear(Roles rol) {
        validarRol(rol);
        if (rol.getEstado() == null) {
            rol.setEstado("activo");
        }
        return buscar(roles.crear(rol));
    }

    @Transactional
    @Override
    public Roles actualizar(long id, Roles rol) {
        validarId(id, "El ID del rol");
        validarRol(rol);
        roles.actualizar(id, rol);
        return buscar(id);
    }

    @Transactional
    @Override
    public Roles actualizarEstado(long id, String nuevoEstado) {
        validarId(id, "El ID del rol");
        if (nuevoEstado == null) {
            throw solicitudInvalida("El estado es obligatorio.");
        }
        roles.actualizarEstado(id, estado(nuevoEstado));
        return buscar(id);
    }

    @Transactional
    @Override
    public void desactivar(long id) {
        validarId(id, "El ID del rol");
        if (roles.desactivar(id) == 0) {
            buscar(id);
        }
    }

    private Roles buscar(long id) {
        return roles.buscar(id).orElseThrow(() -> noEncontrado("Rol"));
    }

    private void validarRol(Roles rol) {
        rol.setNombre(texto(rol.getNombre(), "El nombre del rol", 80, true));
        rol.setEstado(estado(rol.getEstado()));
        if (rol.getDescripcion() != null
                && rol.getDescripcion().getBytes(StandardCharsets.UTF_8).length > 65_535) {
            throw solicitudInvalida("La descripción no puede superar 65 535 bytes UTF-8.");
        }
    }
}
