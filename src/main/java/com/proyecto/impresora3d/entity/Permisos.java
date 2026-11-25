package com.proyecto.impresora3d.entity;
public class Permisos {
    private int  Id_permiso ;
    private String modulo ;
    private String accion ;
    private String descripcion ;

    public Permisos(int id_permiso, String modulo, String accion, String descripcion) {
        Id_permiso = id_permiso;
        this.modulo = modulo;
        this.accion = accion;
        this.descripcion = descripcion;
    }

    public Permisos() {
    }

    public int getId_permiso() {
        return Id_permiso;
    }

    public void setId_permiso(int id_permiso) {
        Id_permiso = id_permiso;
    }

    public String getModulo() {
        return modulo;
    }

    public void setModulo(String modulo) {
        this.modulo = modulo;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
