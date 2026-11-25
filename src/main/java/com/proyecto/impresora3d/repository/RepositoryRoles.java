package com.proyecto.impresora3d.repository;

import com.proyecto.impresora3d.entity.Roles;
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
public class RepositoryRoles {
    private static final String SELECT = "SELECT id_rol, nombre_rol, descripcion, estado FROM roles";
    private static final RowMapper<Roles> MAPEAR = (rs, fila) -> new Roles(
            rs.getLong("id_rol"), rs.getString("nombre_rol"),
            rs.getString("descripcion"), rs.getString("estado"));

    private final NamedParameterJdbcTemplate jdbc;

    public RepositoryRoles(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Roles> listar() {
        return jdbc.query(SELECT + " ORDER BY id_rol", MAPEAR);
    }

    public Optional<Roles> buscar(long id) {
        return jdbc.query(SELECT + " WHERE id_rol = :id", Map.of("id", id), MAPEAR)
                .stream().findFirst();
    }

    public long crear(Roles rol) {
        var clave = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO roles (nombre_rol, descripcion, estado)
                VALUES (:nombre, :descripcion, :estado)
                """, parametros(rol), clave, new String[]{"id_rol"});
        return clave.getKey().longValue();
    }

    public void actualizar(long id, Roles rol) {
        jdbc.update("""
                UPDATE roles SET nombre_rol = :nombre, descripcion = :descripcion,
                    estado = COALESCE(:estado, estado)
                WHERE id_rol = :id
                """, parametros(rol).addValue("id", id));
    }

    public int desactivar(long id) {
        return actualizarEstado(id, "inactivo");
    }

    public int actualizarEstado(long id, String estado) {
        return jdbc.update("UPDATE roles SET estado = :estado WHERE id_rol = :id",
                Map.of("id", id, "estado", estado));
    }

    private MapSqlParameterSource parametros(Roles rol) {
        return new MapSqlParameterSource()
                .addValue("nombre", rol.getNombre())
                .addValue("descripcion", rol.getDescripcion(), Types.VARCHAR)
                .addValue("estado", rol.getEstado(), Types.VARCHAR);
    }
}
