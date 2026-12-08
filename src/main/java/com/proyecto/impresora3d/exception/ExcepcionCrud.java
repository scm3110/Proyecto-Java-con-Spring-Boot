package com.proyecto.impresora3d.exception;

public class ExcepcionCrud extends RuntimeException {
    public enum Tipo {
        DATOS_INVALIDOS,
        RECURSO_NO_ENCONTRADO
    }

    private final Tipo tipo;

    public ExcepcionCrud(Tipo tipo, String mensaje) {
        super(mensaje);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }
}
