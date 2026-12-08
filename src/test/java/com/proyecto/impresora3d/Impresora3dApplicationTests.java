package com.proyecto.impresora3d;

import com.proyecto.impresora3d.entity.Roles;
import com.proyecto.impresora3d.entity.Usuario;
import com.proyecto.impresora3d.repository.RepositoryRoles;
import com.proyecto.impresora3d.repository.RepositoryUsuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class Impresora3dApplicationTests {
    private static final String USUARIO = """
            {"nombres":"Ana","apellidos":"Pérez","numero_documento":"123",
             "correo":"ana@sena.edu.co","id_rol":1,"id_laboratorio":1}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private DataSource dataSource;

    @MockitoBean
    private PlatformTransactionManager transactionManager;

    @MockitoBean
    private RepositoryUsuario usuarios;

    @MockitoBean
    private RepositoryRoles roles;

    @Test
    void creaUsuarioConHashYOmiteLaContrasenaEnJson() throws Exception {
        when(usuarios.crear(any())).thenAnswer(llamada -> {
            Usuario usuario = llamada.getArgument(0);
            assertTrue(new BCryptPasswordEncoder().matches("clave-local-123", usuario.getPassword_hash()));
            assertEquals("activo", usuario.getEstado());
            assertTrue(usuario.getCambiar_clave());
            usuario.setId_usuario(42L);
            when(usuarios.buscar(42L)).thenReturn(Optional.of(usuario));
            return 42L;
        });

        mvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(USUARIO.replaceFirst("\\{", "{\"password\":\"clave-local-123\",")
                                .replace("ana@sena.edu.co", "  ana@sena.edu.co  ")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/usuarios/42"))
                .andExpect(jsonPath("$.id_usuario").value(42))
                .andExpect(jsonPath("$.correo").value("ana@sena.edu.co"))
                .andExpect(jsonPath("$.id_rol").value(1))
                .andExpect(jsonPath("$.password_hash").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());
    }

    @Test
    void validaLaContrasenaObligatoriaYElLimiteEnBytes() throws Exception {
        mvc.perform(post("/usuarios").contentType(APPLICATION_JSON).content(USUARIO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());

        mvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(USUARIO.replaceFirst("\\{", "{\"password\":\"" + "á".repeat(37) + "\",")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(usuarios);
    }

    @Test
    void rechazaDatosInvalidosAntesDeAccederARepositorios() throws Exception {
        mvc.perform(put("/usuarios/42").contentType(APPLICATION_JSON)
                        .content(USUARIO.replace("ana@sena.edu.co", "correo-invalido")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("correo")));
        mvc.perform(put("/usuarios/42").contentType(APPLICATION_JSON)
                        .content(USUARIO.replace("\"id_rol\":1", "\"id_rol\":4294967296")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("id_rol")));
        mvc.perform(post("/roles").contentType(APPLICATION_JSON).content("{\"nombre\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("nombre")));
        verifyNoInteractions(usuarios, roles);
    }

    @Test
    void actualizaUsuarioSinReemplazarCamposOmitidos() throws Exception {
        var resultado = new Usuario(42L, "Ana", "Pérez", "123", "ana@sena.edu.co",
                null, null, "inactivo", false, 1L, 1);
        when(usuarios.buscar(42L)).thenReturn(Optional.of(resultado));

        mvc.perform(put("/usuarios/42").contentType(APPLICATION_JSON).content(USUARIO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("inactivo"))
                .andExpect(jsonPath("$.cambiar_clave").value(false));

        verify(usuarios).actualizar(eq(42L), argThat(usuario -> usuario.getPassword_hash() == null
                && usuario.getEstado() == null && usuario.getCambiar_clave() == null));
    }

    @Test
    void devuelveErroresJsonParaIdsInvalidosYRegistrosAusentes() throws Exception {
        mvc.perform(get("/usuarios/abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
        mvc.perform(get("/roles/0")).andExpect(status().isBadRequest());
        mvc.perform(get("/usuarios/42")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").exists());
        mvc.perform(delete("/roles/42")).andExpect(status().isNotFound());
    }

    @Test
    void traduceConflictosDeUnicidad() throws Exception {
        when(roles.crear(any())).thenThrow(new DuplicateKeyException("SQL"));
        mvc.perform(post("/roles").contentType(APPLICATION_JSON).content("""
                {"nombre":"Operador"}
                """)).andExpect(status().isConflict()).andExpect(jsonPath("$.mensaje").exists());
    }

    @ParameterizedTest
    @ValueSource(ints = {1216, 1452})
    void traduceReferenciasInexistentes(int codigo) throws Exception {
        doThrow(new DataIntegrityViolationException("SQL", new SQLException("FK", "23000", codigo)))
                .when(usuarios).actualizar(eq(42L), any());
        mvc.perform(put("/usuarios/42").contentType(APPLICATION_JSON).content(USUARIO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El rol o laboratorio no existe."));
    }

    @Test
    void actualizaSoloElEstadoDeUsuariosYRoles() throws Exception {
        var usuario = new Usuario(42L, "Ana", "Pérez", "123", "ana@sena.edu.co",
                null, null, "activo", false, 1L, 1);
        usuario.setNombreRol("Operador");
        when(usuarios.buscar(42L)).thenReturn(Optional.of(usuario));
        when(usuarios.listar()).thenReturn(List.of(usuario));
        when(roles.buscar(1L)).thenReturn(Optional.of(new Roles(1L, "Operador", "Descripción", "activo")));

        mvc.perform(patch("/usuarios/42").contentType(APPLICATION_JSON).content("{\"estado\":\" ACTIVO \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("activo"))
                .andExpect(jsonPath("$.correo").value("ana@sena.edu.co"))
                .andExpect(jsonPath("$.nombre_rol").value("Operador"))
                .andExpect(jsonPath("$.password_hash").doesNotHaveJsonPath());
        mvc.perform(patch("/roles/1").contentType(APPLICATION_JSON).content("{\"estado\":\"activo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Descripción"));
        mvc.perform(get("/usuarios"))
                .andExpect(jsonPath("$[0].id_rol").value(1))
                .andExpect(jsonPath("$[0].nombre_rol").value("Operador"));

        verify(usuarios).actualizarEstado(42L, "activo");
        verify(roles).actualizarEstado(1L, "activo");
        verify(usuarios, never()).actualizar(anyLong(), any());
        verify(roles, never()).actualizar(anyLong(), any());
    }

    @Test
    void validaElEstadoParcialYDevuelve404ParaUnIdAusente() throws Exception {
        mvc.perform(patch("/roles/1").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
        mvc.perform(patch("/usuarios/42").contentType(APPLICATION_JSON).content("{\"estado\":\"pendiente\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(usuarios, roles);

        mvc.perform(patch("/usuarios/42").contentType(APPLICATION_JSON).content("{\"estado\":\"activo\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void bajaLogicaEsIdempotente() throws Exception {
        when(roles.desactivar(7L)).thenReturn(1, 0);
        when(roles.buscar(7L)).thenReturn(Optional.of(new Roles(7L, "Operador", null, "inactivo")));

        mvc.perform(delete("/roles/7")).andExpect(status().isNoContent());
        mvc.perform(delete("/roles/7")).andExpect(status().isNoContent());
        mvc.perform(get("/roles/7")).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("inactivo"));
    }
}
