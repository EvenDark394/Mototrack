package com.mototrack.gestion.repository;
/**
 * Excepción que indica un error al leer o escribir los archivos de datos.
 *
 * <p>Es una excepción no verificada ({@code RuntimeException}) para que las
 * capas de servicio e interfaz no tengan que declarar {@code IOException}
 * en cada metodo. La interfaz de usuario puede capturarla y mostrar un mensaje al usuario.</p>
 *
 * @author Leyka Arenas
 * @version 1.0
 */
public class PersistenciaException extends RuntimeException {
    /**
     * Crea la excepción con un mensaje y la causa original del error.
     *
     * @param mensaje descripción del problema
     * @param causa excepción original que provocó el error
     */
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}