package com.mototrack.gestion.model;

import com.mototrack.gestion.exception.DatoInvalidoException;

/**
 * Representa un activo base gestionado por el sistema (por ejemplo, un vehículo
 * o maquinaria) con su identificación, datos generales y estado operativo.
 *
 * @author Daniel Morales
 */
public abstract class Activo {
    private String id;
    private String codigo;
    private String marca;
    private String modelo;
    private boolean enOperacion;

    /**
     * Crea una instancia de {@code Activo} validando que el código no esté vacío
     * e inicializando el activo como operativo.
     *
     * @param id identificador único del activo
     * @param codigo código del activo (no puede ser nulo ni estar en blanco)
     * @param marca marca del activo
     * @param modelo modelo del activo
     * @throws DatoInvalidoException si {@code codigo} es nulo o está en blanco
     */
    public Activo(String id, String codigo, String marca, String modelo) throws DatoInvalidoException {
        if (codigo == null || codigo.isBlank()) {
            throw new DatoInvalidoException("El código del activo no puede estar vacío.");
        }
        this.id = id;
        this.codigo = codigo;
        this.marca = marca;
        this.modelo = modelo;
        this.enOperacion = true;
    }

    /**
     * Calcula el criterio o intervalo del próximo mantenimiento según el tipo
     * concreto de activo.
     *
     * @return valor calculado para el próximo mantenimiento
     */
    public abstract double calcularProximoMantenimiento();

    /**
     * Obtiene el identificador del activo.
     *
     * @return identificador del activo
     */
    public String getId() { return id; }

    /**
     * Obtiene el código del activo.
     *
     * @return código del activo
     */
    public String getCodigo() { return codigo; }

    /**
     * Obtiene la marca del activo.
     *
     * @return marca del activo
     */
    public String getMarca() { return marca; }

    /**
     * Obtiene el modelo del activo.
     *
     * @return modelo del activo
     */
    public String getModelo() { return modelo; }

    /**
     * Indica si el activo se encuentra actualmente en operación.
     *
     * @return {@code true} si está operativo; {@code false} si está fuera de servicio
     */
    public boolean isEnOperacion() { return enOperacion; }

    /**
     * Actualiza el estado operativo del activo.
     *
     * @param enOperacion {@code true} para marcarlo operativo, {@code false} para fuera de servicio
     */
    public void setEnOperacion(boolean enOperacion) { this.enOperacion = enOperacion; }

    /**
     * Devuelve una representación en texto con los datos principales y el estado
     * del activo.
     *
     * @return cadena con ID, código, marca/modelo y estado del activo
     */
    @Override
    public String toString() {
        String estado = enOperacion ? "Operativo" : "Fuera de servicio";
        return "ID: " + id +
                " | Código: " + codigo +
                " | Marca/Modelo: " + marca + " " + modelo +
                " | Estado: " + estado;
    }
}