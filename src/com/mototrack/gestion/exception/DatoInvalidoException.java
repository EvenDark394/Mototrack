package com.mototrack.gestion.exception;

/**
 * Excepción lanzada cuando se recibe un dato con formato, valor o regla inválida
 * dentro del sistema de gestión.
 *
 * @author Daniel Morales
 */
public class DatoInvalidoException extends Exception {

    /**
     * Crea una nueva excepción con el mensaje descriptivo indicado.
     *
     * @param mensaje detalle del error por dato inválido
     */
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}