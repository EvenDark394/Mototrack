package com.mototrack.gestion.model;

import com.mototrack.gestion.exception.DatoInvalidoException;

public class Mantenimiento {
    private String id;
    private String activoId;
    private String fecha;
    private TipoMantenimiento tipo;
    private String descripcion;
    private double costo;

    public Mantenimiento(String id, String activoId, String fecha,
                         TipoMantenimiento tipo, String descripcion, double costo)
            throws DatoInvalidoException {
        if (activoId == null || activoId.isBlank()) {
            throw new DatoInvalidoException("El ID del activo es obligatorio.");
        }
        if (tipo == null) {
            throw new DatoInvalidoException("El tipo de mantenimiento es obligatorio.");
        }
        if (costo < 0) {
            throw new DatoInvalidoException("El costo no puede ser negativo.");
        }
        this.id = id;
        this.activoId = activoId;
        this.fecha = fecha;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.costo = costo;
    }

    public String getId() {
        return id;
    }

    public String getActivoId() {
        return activoId;
    }

    public String getFecha() {
        return fecha;
    }

    public TipoMantenimiento getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getCosto() {
        return costo;
    }
    @Override
    public String toString() {
        return "[Mantenimiento #" + id + "]" +
                " Activo ID: " + activoId +
                " | Fecha: " + fecha +
                " | Tipo: " + tipo +
                " | Costo: $" + costo +
                " | Desc: " + descripcion;
    }
}
