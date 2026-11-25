package com.proyecto.impresora3d.controller;

import com.proyecto.impresora3d.entity.Usuario;
import com.proyecto.impresora3d.services.ServicesUsuario;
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
    public List<Usuario> consultarUsuarios() {
        return usuarios.listar();
    }

    @GetMapping("/{id}")
    public Usuario consultarUsuarioPorId(@PathVariable long id) {
        return usuarios.consultar(id);
    }

    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(@RequestBody DatosUsuario datos) {
        Usuario usuario = usuarios.crear(datos.aUsuario(), datos.password());
        return ResponseEntity.created(URI.create("/usuarios/" + usuario.getId_usuario()))
                .body(usuario);
    }

    @PutMapping("/{id}")
    public Usuario actualizarUsuario(@PathVariable long id, @RequestBody DatosUsuario datos) {
        return usuarios.actualizar(id, datos.aUsuario(), datos.password());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable long id) {
        usuarios.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    record DatosUsuario(String nombres, String apellidos, String numero_documento, String correo,
                        String telefono, String password, String estado, Boolean cambiar_clave,
                        Long id_rol, Integer id_laboratorio) {
        Usuario aUsuario() {
            return new Usuario(null, nombres, apellidos, numero_documento, correo, telefono, null,
                    estado, cambiar_clave, id_rol, id_laboratorio);
        }

        @Override
        public String toString() {
            return "DatosUsuario";
        }
    }
}
