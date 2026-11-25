package com.proyecto.impresora3d.services;

import com.proyecto.impresora3d.entity.Usuario;
import com.proyecto.impresora3d.repository.RepositoryUsuario;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

import static com.proyecto.impresora3d.services.ValidacionCrud.*;

@Service
public class ServicesUsuario {
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");
    private final BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();
    private final RepositoryUsuario usuarios;

    public ServicesUsuario(RepositoryUsuario usuarios) {
        this.usuarios = usuarios;
    }

    public List<Usuario> listar() {
        return usuarios.listar();
    }

    public Usuario consultar(long id) {
        validarId(id, "El ID del usuario");
        return buscar(id);
    }

    @Transactional
    public Usuario crear(Usuario usuario, String password) {
        validarUsuario(usuario);
        usuario.setPassword_hash(codificar(password));
        if (usuario.getEstado() == null) {
            usuario.setEstado("activo");
        }
        if (usuario.getCambiar_clave() == null) {
            usuario.setCambiar_clave(true);
        }
        return buscar(usuarios.crear(usuario));
    }

    @Transactional
    public Usuario actualizar(long id, Usuario usuario, String password) {
        validarId(id, "El ID del usuario");
        validarUsuario(usuario);
        usuario.setPassword_hash(password == null ? null : codificar(password));
        usuarios.actualizar(id, usuario);
        return buscar(id);
    }

    @Transactional
    public void desactivar(long id) {
        validarId(id, "El ID del usuario");
        if (usuarios.desactivar(id) == 0) {
            buscar(id);
        }
    }

    private Usuario buscar(long id) {
        return usuarios.buscar(id).orElseThrow(() -> noEncontrado("Usuario"));
    }

    private void validarUsuario(Usuario usuario) {
        usuario.setNombres(texto(usuario.getNombres(), "El nombre", 100, true));
        usuario.setApellidos(texto(usuario.getApellidos(), "El apellido", 100, true));
        usuario.setNumero_documento(texto(usuario.getNumero_documento(), "El documento", 20, true));
        usuario.setCorreo(texto(usuario.getCorreo(), "El correo", 120, true));
        if (!CORREO.matcher(usuario.getCorreo()).matches()) {
            throw solicitudInvalida("El correo no tiene un formato válido.");
        }
        usuario.setTelefono(texto(usuario.getTelefono(), "El teléfono", 20, false));
        usuario.setEstado(estado(usuario.getEstado()));
        validarId(usuario.getId_rol(), "El ID del rol");
        if (usuario.getId_laboratorio() == null || usuario.getId_laboratorio() <= 0) {
            throw solicitudInvalida("El ID del laboratorio debe ser un identificador válido.");
        }
    }

    private String codificar(String password) {
        if (password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw solicitudInvalida("La contraseña debe contener entre 1 y 72 bytes UTF-8.");
        }
        return codificador.encode(password);
    }
}
