package com.mototrack.gestion.exception;

/**
 * Excepción lanzada cuando no se encuentra un activo solicitado en el sistema
 * de gestión.
 *
 * @author Daniel Morales
 */
public class ActivoNoEncontradoException extends Exception {

    /**
     * Crea una nueva excepción con el mensaje descriptivo indicado.
     *
     * @param mensaje detalle indicando que el activo no fue encontrado
     */
    public ActivoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}