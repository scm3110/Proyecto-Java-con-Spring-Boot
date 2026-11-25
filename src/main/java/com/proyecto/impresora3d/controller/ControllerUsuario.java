package com.proyecto.impresora3d.controller;

import com.proyecto.impresora3d.dto.DatosEstado;
import com.proyecto.impresora3d.dto.DatosUsuario;
import com.proyecto.impresora3d.dto.UsuarioRespuesta;
import jakarta.validation.Valid;
import com.proyecto.impresora3d.service.ServicesUsuario;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class ControllerUsuario {
    private final ServicesUsuario usuarios;

    public ControllerUsuario(ServicesUsuario usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public List<UsuarioRespuesta> consultarUsuarios() {
        return usuarios.listar().stream().map(UsuarioRespuesta::de).toList();
    }

    @GetMapping("/{id}")
    public UsuarioRespuesta consultarUsuarioPorId(@PathVariable long id) {
        return UsuarioRespuesta.de(usuarios.consultar(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioRespuesta> crearUsuario(@Valid @RequestBody DatosUsuario datos) {
        UsuarioRespuesta usuario = UsuarioRespuesta.de(usuarios.crear(datos.aUsuario(), datos.password()));
        return ResponseEntity.created(URI.create("/usuarios/" + usuario.id_usuario()))
                .body(usuario);
    }

    @PutMapping("/{id}")
    public UsuarioRespuesta actualizarUsuario(@PathVariable long id, @Valid @RequestBody DatosUsuario datos) {
        return UsuarioRespuesta.de(usuarios.actualizar(id, datos.aUsuario(), datos.password()));
    }

    @PatchMapping("/{id}")
    public UsuarioRespuesta actualizarEstado(@PathVariable long id, @Valid @RequestBody DatosEstado datos) {
        return UsuarioRespuesta.de(usuarios.actualizarEstado(id, datos.estado()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable long id) {
        usuarios.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
