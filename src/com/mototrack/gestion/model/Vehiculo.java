package com.mototrack.gestion.model;

import com.mototrack.gestion.exception.DatoInvalidoException;

/**
 * Representa un activo de tipo vehículo que controla su mantenimiento mediante
 * el kilometraje actual acumulado y el intervalo de kilómetros entre servicios.
 *
 * @author Daniel Morales
 */
public class Vehiculo extends Activo {
    private double kilometrajeActual;
    private double intervaloKm;

    /**
     * Crea una instancia de {@code Vehiculo} validando su kilometraje actual y su
     * intervalo de kilómetros.
     *
     * @param id identificador único del activo
     * @param codigo código del activo (no puede ser nulo ni estar en blanco)
     * @param marca marca del vehículo
     * @param modelo modelo del vehículo
     * @param kilometrajeActual kilometraje acumulado actual (no puede ser negativo)
     * @param intervaloKm intervalo de kilómetros para el mantenimiento (debe ser mayor que cero)
     * @throws DatoInvalidoException si el código es inválido o si los valores de kilometraje o intervalo no cumplen las reglas
     */
    public Vehiculo(String id, String codigo, String marca, String modelo,
                    double kilometrajeActual, double intervaloKm) throws DatoInvalidoException {
        super(id, codigo, marca, modelo);
        validarValores(kilometrajeActual, intervaloKm);
        this.kilometrajeActual = kilometrajeActual;
        this.intervaloKm = intervaloKm;
    }

    private void validarValores(double kmActual, double intervalo) throws DatoInvalidoException {
        if (kmActual < 0) {
            throw new DatoInvalidoException("El kilometraje actual no puede ser negativo.");
        }
        if (intervalo <= 0) {
            throw new DatoInvalidoException("El intervalo de kilómetros debe ser mayor que cero.");
        }
    }

    /**
     * Calcula el kilometraje correspondiente al próximo mantenimiento sumando el
     * intervalo configurado al kilometraje actual.
     *
     * @return kilometraje estimado para el próximo mantenimiento
     */
    @Override
    public double calcularProximoMantenimiento() {
        return kilometrajeActual + intervaloKm;
    }

    /**
     * Obtiene el kilometraje actual acumulado del vehículo.
     *
     * @return kilometraje actual
     */
    public double getKilometrajeActual() {
        return kilometrajeActual;
    }

    /**
     * Actualiza el kilometraje actual verificando que no sea negativo ni menor
     * al kilometraje registrado.
     *
     * @param kilometrajeActual nuevo kilometraje acumulado
     * @throws DatoInvalidoException si {@code kilometrajeActual} es menor que cero o menor que el kilometraje actual
     */
    public void setKilometrajeActual(double kilometrajeActual) throws DatoInvalidoException {
        if (kilometrajeActual < this.kilometrajeActual) {
            throw new DatoInvalidoException("El nuevo kilometraje no puede ser menor al actual.");
        }
        if (kilometrajeActual < 0) {
            throw new DatoInvalidoException("El kilometraje no puede ser negativo.");
        }
        this.kilometrajeActual = kilometrajeActual;
    }

    /**
     * Obtiene el intervalo de kilómetros entre mantenimientos.
     *
     * @return intervalo de kilómetros
     */
    public double getIntervaloKm() {
        return intervaloKm;
    }

    /**
     * Actualiza el intervalo de kilómetros entre mantenimientos verificando
     * que sea mayor que cero.
     *
     * @param intervaloKm nuevo intervalo de kilómetros
     * @throws DatoInvalidoException si {@code intervaloKm} es menor o igual que cero
     */
    public void setIntervaloKm(double intervaloKm) throws DatoInvalidoException {
        if (intervaloKm <= 0) {
            throw new DatoInvalidoException("El intervalo de kilómetros debe ser mayor que cero.");
        }
        this.intervaloKm = intervaloKm;
    }

    /**
     * Devuelve una representación en texto del vehículo con sus datos base,
     * kilometraje actual y próximo servicio programado.
     *
     * @return cadena con la información del vehículo
     */
    @Override
    public String toString() {
        return "[Vehículo] " + super.toString() +
                " | Km actual: " + kilometrajeActual +
                " | Próx. servicio: " + calcularProximoMantenimiento() + " km";
    }
}