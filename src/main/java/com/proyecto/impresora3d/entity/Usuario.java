package com.proyecto.impresora3d.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Usuario {

    private Long id_usuario;
    private String nombres;
    private String apellidos;
    private String numero_documento;
    private String correo;
    private String telefono;
    private String password_hash;
    private String estado;
    private Boolean cambiar_clave;
    private Long id_rol;
    private String nombreRol;
    private Integer id_laboratorio;

    public Usuario(Long id_usuario, String nombres, String apellidos, String numero_documento, String correo, String telefono, String password_hash, String estado, Boolean cambiar_clave, Long id_rol, Integer id_laboratorio) {
        this.id_usuario = id_usuario;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.numero_documento = numero_documento;
        this.correo = correo;
        this.telefono = telefono;
        this.password_hash = password_hash;
        this.estado = estado;
        this.cambiar_clave = cambiar_clave;
        this.id_rol = id_rol;
        this.id_laboratorio = id_laboratorio;
    }
    public Usuario() {

    }

    public Long getId_usuario() {
        return id_usuario;
    }

    public void setId_usuario(Long id_usuario) {
        this.id_usuario = id_usuario;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getNumero_documento() {
        return numero_documento;
    }

    public void setNumero_documento(String numero_documento) {
        this.numero_documento = numero_documento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @JsonIgnore
    public String getPassword_hash() {
        return password_hash;
    }

    public void setPassword_hash(String password_hash) {
        this.password_hash = password_hash;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Boolean getCambiar_clave() {
        return cambiar_clave;
    }

    public void setCambiar_clave(Boolean cambiar_clave) {
        this.cambiar_clave = cambiar_clave;
    }

    public Long getId_rol() {
        return id_rol;
    }

    public void setId_rol(Long id_rol) {
        this.id_rol = id_rol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }

    public Integer getId_laboratorio() {
        return id_laboratorio;
    }

    public void setId_laboratorio(Integer id_laboratorio) {
        this.id_laboratorio = id_laboratorio;
    }
}
