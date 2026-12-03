package com.mototrack.gestion.model;

import com.mototrack.gestion.exception.DatoInvalidoException;

/**
 * Representa un activo de tipo maquinaria pesada o industrial que controla su
 * mantenimiento mediante horas de operación acumuladas e intervalo de horas.
 *
 * @author Daniel Morales
 */
public class Maquinaria extends Activo {
    private double horasOperacion;
    private double intervaloHoras;

    /**
     * Crea una instancia de {@code Maquinaria} validando sus horas de operación
     * e intervalo de mantenimiento.
     *
     * @param id identificador único del activo
     * @param codigo código del activo (no puede ser nulo ni estar en blanco)
     * @param marca marca de la maquinaria
     * @param modelo modelo de la maquinaria
     * @param horasOperacion horas de operación acumuladas (no pueden ser negativas)
     * @param intervaloHoras intervalo de horas entre mantenimientos (debe ser mayor que cero)
     * @throws DatoInvalidoException si el código es inválido o si los valores de horas o intervalo no cumplen las reglas
     */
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

    /**
     * Calcula las horas acumuladas correspondientes al próximo mantenimiento
     * sumando el intervalo configurado a las horas actuales de operación.
     *
     * @return total de horas para el próximo mantenimiento
     */
    @Override
    public double calcularProximoMantenimiento() {
        return horasOperacion + intervaloHoras;
    }

    /**
     * Obtiene las horas de operación acumuladas de la maquinaria.
     *
     * @return horas de operación actuales
     */
    public double getHorasOperacion() {
        return horasOperacion;
    }

    /**
     * Actualiza las horas de operación verificando que no sean negativas ni
     * menores al registro actual.
     *
     * @param horasOperacion nuevas horas de operación acumuladas
     * @throws DatoInvalidoException si {@code horasOperacion} es menor que cero o menor que las horas actuales
     */
    public void setHorasOperacion(double horasOperacion) throws DatoInvalidoException {
        if (horasOperacion < this.horasOperacion) {
            throw new DatoInvalidoException("Las nuevas horas no pueden ser menores a las actuales.");
        }
        if (horasOperacion < 0) {
            throw new DatoInvalidoException("Las horas de operación no pueden ser negativas.");
        }
        this.horasOperacion = horasOperacion;
    }

    /**
     * Obtiene el intervalo de horas entre mantenimientos.
     *
     * @return intervalo de horas
     */
    public double getIntervaloHoras() {
        return intervaloHoras;
    }

    /**
     * Actualiza el intervalo de horas entre mantenimientos verificando que sea
     * mayor que cero.
     *
     * @param intervaloHoras nuevo intervalo de horas
     * @throws DatoInvalidoException si {@code intervaloHoras} es menor o igual que cero
     */
    public void setIntervaloHoras(double intervaloHoras) throws DatoInvalidoException {
        if (intervaloHoras <= 0) {
            throw new DatoInvalidoException("El intervalo de horas debe ser mayor que cero.");
        }
        this.intervaloHoras = intervaloHoras;
    }

    /**
     * Devuelve una representación en texto de la maquinaria con sus datos base,
     * horas actuales y próximo servicio programado.
     *
     * @return cadena con la información de la maquinaria
     */
    @Override
    public String toString() {
        return "[Maquinaria] " + super.toString() +
                " | Horas actuales: " + horasOperacion +
                " | Próx. servicio: " + calcularProximoMantenimiento() + " h";
    }
}