package com.mototrack.gestion.model;

import com.mototrack.gestion.exception.DatoInvalidoException;

public class Maquinaria extends Activo {
    private double horasOperacion;
    private double intervaloHoras;

    public Maquinaria(String id, String codigo, String marca, String modelo,
                      double horasOperacion, double intervaloHoras) throws DatoInvalidoException {
        super(id, codigo, marca, modelo);
        validarValores(horasOperacion, intervaloHoras);
        this.horasOperacion = horasOperacion;
        this.intervaloHoras = intervaloHoras;
    }

    private void validarValores(double horas, double intervalo) throws DatoInvalidoException {
        if (horas < 0) {
            throw new DatoInvalidoException("Las horas de operación no pueden ser negativas.");
        }
        if (intervalo <= 0) {
            throw new DatoInvalidoException("El intervalo de horas debe ser mayor que cero.");
        }
    }

    @Override
    public double calcularProximoMantenimiento() {
        return horasOperacion + intervaloHoras;
    }

    public double getHorasOperacion() {
        return horasOperacion;
    }

    public void setHorasOperacion(double horasOperacion) throws DatoInvalidoException {
        if (horasOperacion < this.horasOperacion) {
            throw new DatoInvalidoException("Las nuevas horas no pueden ser menores a las actuales.");
        }
        if (horasOperacion < 0) {
            throw new DatoInvalidoException("Las horas de operación no pueden ser negativas.");
        }
        this.horasOperacion = horasOperacion;
    }

    public double getIntervaloHoras() {
        return intervaloHoras;
    }

    public void setIntervaloHoras(double intervaloHoras) throws DatoInvalidoException {
        if (intervaloHoras <= 0) {
            throw new DatoInvalidoException("El intervalo de horas debe ser mayor que cero.");
        }
        this.intervaloHoras = intervaloHoras;
    }
    @Override
    public String toString() {
        return "[Maquinaria] " + super.toString() +
                " | Horas actuales: " + horasOperacion +
                " | Próx. servicio: " + calcularProximoMantenimiento() + " h";
    }
}
