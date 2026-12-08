"use strict";

const porId = id => document.getElementById(id);
const secciones = {
  usuarios: {
    singular: "usuario", plural: "usuarios", id: "id_usuario",
    descripcion: "Administra las cuentas del laboratorio y sus roles.",
    columnas: ["Nombre y correo", "Documento", "Rol", "Estado", "Acciones"],
    buscar: "Nombre, documento o correo"
  },
  roles: {
    singular: "rol", plural: "roles", id: "id_rol",
    descripcion: "Gestiona los roles disponibles para las cuentas del laboratorio.",
    columnas: ["Nombre", "Descripción", "Estado", "Acciones"],
    buscar: "Nombre o descripción"
  }
};

const editor = porId("editor");
const formulario = porId("formulario");
let seccion = "usuarios";
let registros = [];
let roles = [];
let carga = 0;
let edicion;

async function api(ruta, metodo = "GET", datos) {
  const opciones = { method: metodo };
  if (datos !== undefined) {
    opciones.headers = { "Content-Type": "application/json" };
    opciones.body = JSON.stringify(datos);
  }
  const respuesta = await fetch(ruta, opciones);
  if (!respuesta.ok) {
    const error = await respuesta.json().catch(() => ({}));
    throw new Error(error.mensaje || "La solicitud falló (HTTP " + respuesta.status + ").");
  }
  return respuesta.status === 204 ? null : respuesta.json();
}

function aviso(elemento, texto, error = false) {
  elemento.textContent = texto;
  elemento.hidden = !texto;
  elemento.classList.toggle("error", error);
}

function nodo(tipo, texto, clase) {
  const elemento = document.createElement(tipo);
  if (texto !== undefined) elemento.textContent = texto;
  if (clase) elemento.className = clase;
  return elemento;
}

function boton(texto, accion) {
  const elemento = nodo("button", texto);
  elemento.type = "button";
  elemento.addEventListener("click", accion);
  return elemento;
}

function dibujar() {
  const consulta = porId("buscar").value.trim().toLocaleLowerCase("es");
  const estado = porId("filtro").value;
  const esUsuario = seccion === "usuarios";
  const visibles = registros.filter(registro => {
    const texto = esUsuario
      ? [registro.nombres, registro.apellidos, registro.numero_documento, registro.correo].join(" ")
      : [registro.nombre, registro.descripcion].join(" ");
    return (!estado || estado === registro.estado) && texto.toLocaleLowerCase("es").includes(consulta);
  });
  const nombresRoles = new Map(roles.map(rol => [rol.id_rol, rol.nombre]));

  porId("filas").replaceChildren(...visibles.map(registro => {
    const fila = nodo("tr");
    if (esUsuario) {
      const nombre = nodo("td");
      nombre.append(nodo("strong", registro.nombres + " " + registro.apellidos),
        nodo("p", registro.correo, "muted"));
      fila.append(nombre, nodo("td", registro.numero_documento),
        nodo("td", registro.nombre_rol || nombresRoles.get(registro.id_rol) || String(registro.id_rol)));
    } else {
      fila.append(nodo("td", registro.nombre), nodo("td", registro.descripcion || "—"));
    }
    const estadoCelda = nodo("td");
    estadoCelda.append(nodo("span", registro.estado === "activo" ? "Activo" : "Inactivo",
      registro.estado === "activo" ? "badge activo" : "badge"));
    const acciones = nodo("div", undefined, "actions");
    acciones.append(boton("Editar", () => abrirEditor(registro)));
    if (registro.estado === "activo") {
      const baja = boton("Dar de baja", () => cambiarEstado(registro, baja, false));
      acciones.append(baja);
    } else {
      const alta = boton("Reactivar", () => cambiarEstado(registro, alta, true));
      acciones.append(alta);
    }
    const accionesCelda = nodo("td");
    accionesCelda.append(acciones);
    fila.append(estadoCelda, accionesCelda);
    return fila;
  }));
  porId("conteo").textContent = visibles.length + " de " + registros.length + " registros";
  porId("vacio").hidden = visibles.length > 0;
  porId("vacio").textContent = registros.length ? "Ningún registro coincide con los filtros." : "Todavía no hay registros.";
}

async function recargar() {
  const solicitud = ++carga;
  const actual = seccion;
  porId("actualizar").disabled = true;
  porId("nuevo").disabled = true;
  try {
    const [datos, datosRoles] = await Promise.all([
      api("/" + actual), actual === "usuarios" ? api("/roles") : Promise.resolve([])
    ]);
    if (solicitud !== carga) return;
    registros = datos;
    roles = datosRoles;
    porId("sin-roles").hidden = actual !== "usuarios" || roles.length > 0;
    dibujar();
  } catch (error) {
    if (solicitud === carga) {
      porId("vacio").textContent = "No se pudo cargar el listado.";
      aviso(porId("mensaje"), error.message, true);
    }
  } finally {
    if (solicitud === carga) {
      porId("actualizar").disabled = false;
      porId("nuevo").disabled = actual === "usuarios" && !roles.length;
    }
  }
}

function cambiarSeccion(nombre) {
  seccion = nombre;
  const datos = secciones[nombre];
  registros = [];
  roles = [];
  for (const enlace of document.querySelectorAll("[data-section]")) {
    if (enlace.dataset.section === nombre) enlace.setAttribute("aria-current", "page");
    else enlace.removeAttribute("aria-current");
  }
  porId("titulo").textContent = "Gestión de " + datos.plural;
  porId("descripcion").textContent = datos.descripcion;
  porId("listado").textContent = nombre === "usuarios" ? "Usuarios registrados" : "Roles registrados";
  porId("nuevo").textContent = nombre === "usuarios" ? "Registrar usuario" : "Crear rol";
  porId("buscar").placeholder = datos.buscar;
  porId("buscar").value = "";
  porId("filtro").value = "";
  porId("conteo").textContent = "";
  aviso(porId("mensaje"), "");
  porId("sin-roles").hidden = true;
  porId("filas").replaceChildren();
  const encabezados = nodo("tr");
  encabezados.append(...datos.columnas.map(texto => {
    const encabezado = nodo("th", texto);
    encabezado.scope = "col";
    return encabezado;
  }));
  porId("columnas").replaceChildren(encabezados);
  porId("vacio").hidden = false;
  porId("vacio").textContent = "Cargando registros…";
  recargar();
}

function campo(nombre, texto, valor, opciones = {}) {
  const etiqueta = nodo("label", texto, opciones.ancho ? "wide" : "");
  const control = nodo(opciones.lista ? "select" : opciones.multilinea ? "textarea" : "input");
  control.name = nombre;
  control.required = Boolean(opciones.requerido);
  if (opciones.lista) {
    control.append(...opciones.lista.map(([id, nombreOpcion]) => {
      const opcion = nodo("option", nombreOpcion);
      opcion.value = id;
      return opcion;
    }));
  } else if (!opciones.multilinea) {
    control.type = opciones.tipo || "text";
    if (opciones.maximo) control.maxLength = opciones.maximo;
    if (opciones.tipo === "number") {
      control.min = 1;
      control.max = 2147483647;
    }
    if (opciones.tipo === "password") control.autocomplete = "new-password";
  }
  control.value = valor ?? "";
  etiqueta.append(control);
  return etiqueta;
}

function abrirEditor(registro = null) {
  edicion = { seccion, registro };
  const actual = registro || {};
  const usuario = seccion === "usuarios";
  const campos = usuario ? [
    campo("nombres", "Nombres", actual.nombres, { requerido: true, maximo: 100 }),
    campo("apellidos", "Apellidos", actual.apellidos, { requerido: true, maximo: 100 }),
    campo("numero_documento", "Número de documento", actual.numero_documento, { requerido: true, maximo: 20 }),
    campo("correo", "Correo", actual.correo, { tipo: "email", requerido: true, maximo: 120 }),
    campo("telefono", "Teléfono", actual.telefono, { tipo: "tel", maximo: 20 }),
    campo("rol", "Rol", actual.id_rol, { requerido: true,
      lista: [["", "Selecciona un rol"], ...roles.map(rol => [rol.id_rol, rol.nombre + (rol.estado === "inactivo" ? " (inactivo)" : "")])] }),
    campo("id_laboratorio", "ID del laboratorio", actual.id_laboratorio, { tipo: "number", requerido: true }),
    campo("cambiar_clave", "Solicitar cambio de contraseña", actual.cambiar_clave ?? (registro ? "" : true),
      { lista: [["", "Conservar valor"], ["true", "Sí"], ["false", "No"]] }),
    campo("password", registro ? "Nueva contraseña (opcional)" : "Contraseña", "", { tipo: "password", requerido: !registro })
  ] : [
    campo("nombre", "Nombre del rol", actual.nombre, { requerido: true, maximo: 80, ancho: true }),
    campo("descripcion", "Descripción", actual.descripcion, { multilinea: true, ancho: true })
  ];
  campos.push(campo("estado", "Estado", actual.estado || "activo", { lista: [["activo", "Activo"], ["inactivo", "Inactivo"]] }));
  porId("campos").replaceChildren(...campos);
  porId("titulo-editor").textContent = (registro ? "Editar " : "Crear ") + secciones[seccion].singular;
  porId("ayuda-editor").textContent = usuario
    ? "Usa el ID de un laboratorio existente." : "";
  aviso(porId("error-editor"), "");
  editor.showModal();
}

function datosFormulario(nombre) {
  const datos = Object.fromEntries(new FormData(formulario));
  if (nombre === "roles") return datos;
  datos.id_rol = Number(datos.rol);
  datos.id_laboratorio = Number(datos.id_laboratorio);
  delete datos.rol;
  if (datos.cambiar_clave) datos.cambiar_clave = datos.cambiar_clave === "true";
  else delete datos.cambiar_clave;
  if (!datos.password) delete datos.password;
  return datos;
}

formulario.addEventListener("submit", async evento => {
  evento.preventDefault();
  const { seccion: nombre, registro } = edicion;
  const ruta = "/" + nombre + (registro ? "/" + registro[secciones[nombre].id] : "");
  const guardar = formulario.querySelector('[type="submit"]');
  guardar.disabled = true;
  porId("cancelar").disabled = true;
  aviso(porId("error-editor"), "");
  try {
    await api(ruta, registro ? "PUT" : "POST", datosFormulario(nombre));
    editor.close();
    aviso(porId("mensaje"), registro ? "Cambios guardados." : "Registro creado.");
    await recargar();
  } catch (error) {
    aviso(porId("error-editor"), error.message, true);
  } finally {
    guardar.disabled = false;
    porId("cancelar").disabled = false;
  }
});

async function cambiarEstado(registro, control, reactivar) {
  const nombre = seccion;
  const datos = secciones[nombre];
  if (!reactivar && !window.confirm("¿Dar de baja este " + datos.singular + "? Podrás reactivarlo desde la lista.")) return;
  control.disabled = true;
  try {
    const ruta = "/" + nombre + "/" + registro[datos.id];
    if (reactivar) {
      await api(ruta, "PATCH", { estado: "activo" });
    } else {
      await api(ruta, "DELETE");
    }
    if (seccion === nombre) {
      aviso(porId("mensaje"), reactivar ? "Registro reactivado." : "Registro dado de baja.");
      await recargar();
    }
  } catch (error) {
    if (seccion === nombre) aviso(porId("mensaje"), error.message, true);
  } finally {
    control.disabled = false;
  }
}

editor.addEventListener("cancel", evento => {
  if (porId("cancelar").disabled) evento.preventDefault();
});
editor.addEventListener("close", () => porId("campos").replaceChildren());
porId("cancelar").addEventListener("click", () => editor.close());
porId("nuevo").addEventListener("click", () => abrirEditor());
porId("actualizar").addEventListener("click", () => {
  aviso(porId("mensaje"), "");
  recargar();
});
porId("buscar").addEventListener("input", dibujar);
porId("filtro").addEventListener("change", dibujar);
for (const enlace of document.querySelectorAll("[data-section]")) {
  enlace.addEventListener("click", () => cambiarSeccion(enlace.dataset.section));
}
cambiarSeccion(seccion);
