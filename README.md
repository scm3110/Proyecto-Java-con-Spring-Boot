# Impresora 3D

API de práctica para gestionar usuarios y roles. Usa Java 21, Spring Boot, Maven y MySQL con JDBC.

## Preparar MySQL

En una instancia MySQL 8 de desarrollo, abre y ejecuta [el SQL del CRUD](sql/impresion3d-crud.sql) en MySQL Workbench. El script crea `impresion3d_db` y las tablas necesarias si no existen. Sus definiciones se basan en el esquema formativo. El SQL formativo completo tiene una incompatibilidad en la clave foránea de `costeos.id_trabajo`; el script de este proyecto permite preparar el CRUD de forma independiente.

Comprueba que haya al menos un registro en `laboratorio` antes de crear usuarios. Si la tabla está vacía, agrega un laboratorio de práctica:

```sql
INSERT INTO impresion3d_db.laboratorio (nombre, pais, ciudad, moneda)
VALUES ('Laboratorio de práctica', 'Colombia', 'Bogotá', 'COP');
SELECT LAST_INSERT_ID() AS id_laboratorio;
```

## Ejecutar desde PowerShell

Desde la raíz del proyecto, configura la conexión con un usuario MySQL que tenga permisos `SELECT`, `INSERT` y `UPDATE` sobre `usuarios` y `roles`. Establece la contraseña solo en la sesión actual.

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/impresion3d_db'
$env:DB_USER = 'usuario_local'
$env:DB_PASSWORD = Read-Host 'Contraseña MySQL' -MaskInput
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`. Está orientada a un entorno local de práctica y carece de autenticación. Para compilar y ejecutar las pruebas web, usa `.\mvnw.cmd clean verify`. Las pruebas web aíslan la base de datos.

Abre `http://localhost:8080/` para gestionar usuarios y roles desde la interfaz web. Crea primero un rol y usa el ID de un laboratorio existente al registrar usuarios.

## Usar el CRUD

Ambos recursos usan `GET` y `POST` en la colección y `GET`, `PUT` y `DELETE` en la ruta con ID.

| Recurso | Colección | Ejemplo de cuerpo para crear |
| --- | --- | --- |
| Roles | `/roles` | `{"nombre":"Operador","descripcion":"Opera equipos"}` |
| Usuarios | `/usuarios` | `{"nombres":"Ana","apellidos":"Pérez","numero_documento":"123","correo":"ana@sena.edu.co","password":"clave-local-123","id_rol":1,"id_laboratorio":1}` |

Al crear un usuario, usa los IDs reales del rol y laboratorio. El servidor guarda la contraseña con BCrypt y excluye la contraseña y su hash del JSON de respuesta. En `PUT`, envía los campos obligatorios y omite `password` para conservar la contraseña actual. Si omites `estado` o `cambiar_clave`, conservan su valor.

`DELETE` realiza una baja lógica. Los recursos inactivos siguen disponibles por `GET`.

`PATCH /usuarios/{id}` y `PATCH /roles/{id}` actualizan solo el estado. Envía `{"estado":"activo"}` para reactivar o `{"estado":"inactivo"}` para desactivar. La respuesta `200 OK` contiene el registro actualizado.

Las respuestas de usuario incluyen `nombre_rol` junto a `id_rol`. El nombre se obtiene del rol asignado, incluso cuando ese rol está inactivo.

## Probar en Postman

Importa [la colección de Postman](postman/Impresora3D.postman_collection.json). Ajusta `baseUrl` y `idLaboratorio` en las variables de la colección si tu API o laboratorio usan valores distintos.

Ejecuta la colección en orden con **Run collection**. Las solicitudes de creación generan datos de prueba y guardan sus IDs. La colección comprueba la baja lógica, la reactivación mediante `PATCH` y el nombre del rol en la respuesta del usuario. Al final vuelve a dar de baja los registros de prueba.
