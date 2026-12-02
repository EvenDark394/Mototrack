package com.mototrack.gestion.model;

import com.mototrack.gestion.exception.DatoInvalidoException;

public abstract class Activo {
    private String id;
    private String codigo;
    private String marca;
    private String modelo;
    private boolean enOperacion;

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

    public abstract double calcularProximoMantenimiento();

    public String getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public boolean isEnOperacion() { return enOperacion; }
    public void setEnOperacion(boolean enOperacion) { this.enOperacion = enOperacion; }
    @Override
    public String toString() {
        String estado = enOperacion ? "Operativo" : "Fuera de servicio";
        return "ID: " + id +
                " | Código: " + codigo +
                " | Marca/Modelo: " + marca + " " + modelo +
                " | Estado: " + estado;
    }
}
