package com.mototrack.gestion.model;

import com.mototrack.gestion.exception.DatoInvalidoException;

public class Vehiculo extends Activo {
    private double kilometrajeActual;
    private double intervaloKm;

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

    @Override
    public double calcularProximoMantenimiento() {
        return kilometrajeActual + intervaloKm;
    }

    public double getKilometrajeActual() {
        return kilometrajeActual;
    }

    public void setKilometrajeActual(double kilometrajeActual) throws DatoInvalidoException {
        if (kilometrajeActual < this.kilometrajeActual) {
            throw new DatoInvalidoException("El nuevo kilometraje no puede ser menor al actual.");
        }
        if (kilometrajeActual < 0) {
            throw new DatoInvalidoException("El kilometraje no puede ser negativo.");
        }
        this.kilometrajeActual = kilometrajeActual;
    }

    public double getIntervaloKm() {
        return intervaloKm;
    }

    public void setIntervaloKm(double intervaloKm) throws DatoInvalidoException {
        if (intervaloKm <= 0) {
            throw new DatoInvalidoException("El intervalo de kilómetros debe ser mayor que cero.");
        }
        this.intervaloKm = intervaloKm;
    }
    @Override
    public String toString() {
        return "[Vehículo] " + super.toString() +
                " | Km actual: " + kilometrajeActual +
                " | Próx. servicio: " + calcularProximoMantenimiento() + " km";
    }
}