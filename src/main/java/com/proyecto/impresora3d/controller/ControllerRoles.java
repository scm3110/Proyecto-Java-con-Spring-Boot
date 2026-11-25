package com.proyecto.impresora3d.controller;

import com.proyecto.impresora3d.entity.Roles;
import com.proyecto.impresora3d.services.ServicesRoles;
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
    public ResponseEntity<Roles> crearRol(@RequestBody Roles datos) {
        Roles rol = roles.crear(datos);
        return ResponseEntity.created(URI.create("/roles/" + rol.getId_rol())).body(rol);
    }

    @PutMapping("/{id}")
    public Roles actualizarRol(@PathVariable long id, @RequestBody Roles datos) {
        return roles.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRol(@PathVariable long id) {
        roles.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
