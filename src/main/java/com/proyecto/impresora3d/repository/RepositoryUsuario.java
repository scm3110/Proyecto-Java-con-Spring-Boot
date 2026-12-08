package com.proyecto.impresora3d.repository;

import com.proyecto.impresora3d.entity.Usuario;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class RepositoryUsuario {
    private static final String SELECT = """
            SELECT u.id_usuario, u.nombres, u.apellidos, u.numero_documento, u.correo, u.telefono,
                   u.estado, u.cambiar_clave, u.id_rol, u.id_laboratorio, r.nombre_rol
            FROM usuarios u
            LEFT JOIN roles r ON r.id_rol = u.id_rol
            """;

    private static final RowMapper<Usuario> MAPEAR = (rs, fila) -> {
        Usuario usuario = new Usuario(
                rs.getLong("id_usuario"), rs.getString("nombres"), rs.getString("apellidos"),
                rs.getString("numero_documento"), rs.getString("correo"), rs.getString("telefono"),
                null, rs.getString("estado"), rs.getObject("cambiar_clave", Boolean.class),
                rs.getLong("id_rol"), rs.getInt("id_laboratorio"));
        usuario.setNombreRol(rs.getString("nombre_rol"));
        return usuario;
    };

    private final NamedParameterJdbcTemplate jdbc;

    public RepositoryUsuario(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Usuario> listar() {
        return jdbc.query(SELECT + " ORDER BY u.id_usuario", MAPEAR);
    }

    public Optional<Usuario> buscar(long id) {
        return jdbc.query(SELECT + " WHERE u.id_usuario = :id", Map.of("id", id), MAPEAR)
                .stream().findFirst();
    }

    public long crear(Usuario usuario) {
        var clave = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO usuarios (nombres, apellidos, numero_documento, correo, telefono,
                    password_hash, estado, cambiar_clave, id_rol, id_laboratorio)
                VALUES (:nombres, :apellidos, :documento, :correo, :telefono,
                    :hash, :estado, :cambiarClave, :rol, :laboratorio)
                """, parametros(usuario), clave, new String[]{"id_usuario"});
        return clave.getKey().longValue();
    }

    public void actualizar(long id, Usuario usuario) {
        jdbc.update("""
                UPDATE usuarios SET nombres = :nombres, apellidos = :apellidos,
                    numero_documento = :documento, correo = :correo, telefono = :telefono,
                    password_hash = COALESCE(:hash, password_hash),
                    estado = COALESCE(:estado, estado),
                    cambiar_clave = COALESCE(:cambiarClave, cambiar_clave),
                    id_rol = :rol, id_laboratorio = :laboratorio
                WHERE id_usuario = :id
                """, parametros(usuario).addValue("id", id));
    }

    public int desactivar(long id) {
        return actualizarEstado(id, "inactivo");
    }

    public int actualizarEstado(long id, String estado) {
        return jdbc.update("UPDATE usuarios SET estado = :estado WHERE id_usuario = :id",
                Map.of("id", id, "estado", estado));
    }

    private MapSqlParameterSource parametros(Usuario usuario) {
        return new MapSqlParameterSource()
                .addValue("nombres", usuario.getNombres())
                .addValue("apellidos", usuario.getApellidos())
                .addValue("documento", usuario.getNumero_documento())
                .addValue("correo", usuario.getCorreo())
                .addValue("telefono", usuario.getTelefono(), Types.VARCHAR)
                .addValue("hash", usuario.getPassword_hash(), Types.VARCHAR)
                .addValue("estado", usuario.getEstado(), Types.VARCHAR)
                .addValue("cambiarClave", usuario.getCambiar_clave(), Types.BOOLEAN)
                .addValue("rol", usuario.getId_rol())
                .addValue("laboratorio", usuario.getId_laboratorio());
    }
}
