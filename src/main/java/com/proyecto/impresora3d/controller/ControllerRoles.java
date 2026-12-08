package com.proyecto.impresora3d.controller;

import com.proyecto.impresora3d.dto.DatosEstado;
import com.proyecto.impresora3d.dto.DatosRol;
import com.proyecto.impresora3d.entity.Roles;
import jakarta.validation.Valid;
import com.proyecto.impresora3d.service.ServicesRoles;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/roles")
public class ControllerRoles {
    private final ServicesRoles roles;

    public ControllerRoles(ServicesRoles roles) {
        this.roles = roles;
    }

    @GetMapping
    public List<Roles> consultarRoles() {
        return roles.listar();
    }

    @GetMapping("/{id}")
    public Roles consultarRolPorId(@PathVariable long id) {
        return roles.consultar(id);
    }

    @PostMapping
    public ResponseEntity<Roles> crearRol(@Valid @RequestBody DatosRol datos) {
        Roles rol = roles.crear(datos.aRol());
        return ResponseEntity.created(URI.create("/roles/" + rol.getId_rol())).body(rol);
    }

    @PutMapping("/{id}")
    public Roles actualizarRol(@PathVariable long id, @Valid @RequestBody DatosRol datos) {
        return roles.actualizar(id, datos.aRol());
    }

    @PatchMapping("/{id}")
    public Roles actualizarEstado(@PathVariable long id, @Valid @RequestBody DatosEstado datos) {
        return roles.actualizarEstado(id, datos.estado());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRol(@PathVariable long id) {
        roles.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
