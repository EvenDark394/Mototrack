package com.mototrack.gestion.model;

import com.mototrack.gestion.exception.DatoInvalidoException;

/**
 * Representa un registro de mantenimiento realizado o programado sobre un
 * activo, incluyendo su identificación, fecha, tipo, descripción y costo.
 *
 * @author Daniel Morales
 */
public class Mantenimiento {
    private String id;
    private String activoId;
    private String fecha;
    private TipoMantenimiento tipo;
    private String descripcion;
    private double costo;

    /**
     * Crea una instancia de {@code Mantenimiento} validando que el ID del activo
     * y el tipo sean obligatorios y que el costo no sea negativo.
     *
     * @param id identificador del mantenimiento
     * @param activoId identificador del activo asociado (no puede ser nulo ni estar en blanco)
     * @param fecha fecha del mantenimiento
     * @param tipo tipo de mantenimiento realizado (no puede ser nulo)
     * @param descripcion descripción detallada del trabajo o servicio
     * @param costo costo del mantenimiento (no puede ser negativo)
     * @throws DatoInvalidoException si {@code activoId} es nulo o está en blanco,
     * {@code tipo} es nulo o {@code costo} es menor que cero
     */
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

    /**
     * Obtiene el identificador del mantenimiento.
     *
     * @return identificador del mantenimiento
     */
    public String getId() {
        return id;
    }

    /**
     * Obtiene el identificador del activo asociado al mantenimiento.
     *
     * @return ID del activo
     */
    public String getActivoId() {
        return activoId;
    }

    /**
     * Obtiene la fecha del mantenimiento.
     *
     * @return fecha del mantenimiento
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * Obtiene el tipo de mantenimiento.
     *
     * @return tipo de mantenimiento
     */
    public TipoMantenimiento getTipo() {
        return tipo;
    }

    /**
     * Obtiene la descripción del mantenimiento.
     *
     * @return descripción del mantenimiento
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Obtiene el costo del mantenimiento.
     *
     * @return costo del mantenimiento
     */
    public double getCosto() {
        return costo;
    }

    /**
     * Devuelve una representación en texto con los datos principales del
     * mantenimiento.
     *
     * @return cadena con ID, activo, fecha, tipo, costo y descripción
     */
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