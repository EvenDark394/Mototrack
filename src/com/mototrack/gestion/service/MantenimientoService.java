package com.mototrack.gestion.service;

import com.mototrack.gestion.exception.ActivoNoEncontradoException;
import com.mototrack.gestion.exception.DatoInvalidoException;
import com.mototrack.gestion.model.Activo;
import com.mototrack.gestion.model.Mantenimiento;
import com.mototrack.gestion.model.TipoMantenimiento;
import com.mototrack.gestion.repository.ActivoRepository;
import com.mototrack.gestion.repository.MantenimientoRepository;

import java.util.List;

/**
 * Servicio de lógica de negocio para gestionar los mantenimientos asociados
 * a los activos del sistema MotoTrack.
 *
 * @author Derek Rodriguez
 */
public class MantenimientoService {

    private final MantenimientoRepository mantenimientoRepository;
    private final ActivoRepository activoRepository;

    /**
     * Crea una instancia de {@code MantenimientoService} con sus repositorios de
     * mantenimientos y activos.
     *
     * @param mantenimientoRepository repositorio para persistir y consultar mantenimientos
     * @param activoRepository repositorio para validar la existencia de activos
     * @throws DatoInvalidoException si alguno de los repositorios es nulo
     */
    public MantenimientoService(MantenimientoRepository mantenimientoRepository,
                                ActivoRepository activoRepository) throws DatoInvalidoException {
        if (mantenimientoRepository == null) {
            throw new DatoInvalidoException("El repositorio de mantenimientos no puede ser nulo.");
        }
        if (activoRepository == null) {
            throw new DatoInvalidoException("El repositorio de activos no puede ser nulo.");
        }
        this.mantenimientoRepository = mantenimientoRepository;
        this.activoRepository = activoRepository;
    }

    /**
     * Registra un mantenimiento para un activo identificado por su código.
     *
     * @param codigoActivo código único del activo al que se asocia el mantenimiento
     * @param fecha fecha en que se realiza el mantenimiento
     * @param tipo tipo de mantenimiento ({@code PREVENTIVO} o {@code CORRECTIVO})
     * @param descripcion descripción detallada del trabajo realizado
     * @param costo costo del mantenimiento
     * @return el mantenimiento registrado
     * @throws DatoInvalidoException si el código está vacío o algún dato del mantenimiento no es válido
     * @throws ActivoNoEncontradoException si no existe un activo con el código indicado
     */
    public Mantenimiento registrarMantenimiento(String codigoActivo, String fecha,
                                                TipoMantenimiento tipo, String descripcion,
                                                double costo)
            throws DatoInvalidoException, ActivoNoEncontradoException {
        if (codigoActivo == null || codigoActivo.isBlank()) {
            throw new DatoInvalidoException("El código del activo no puede estar vacío.");
        }

        Activo activo = activoRepository.buscarPorCodigo(codigoActivo.trim())
                .orElseThrow(() -> new ActivoNoEncontradoException(
                        "No se encontró un activo con el código: " + codigoActivo.trim()));

        String nuevoId = mantenimientoRepository.generarId();
        Mantenimiento mantenimiento = new Mantenimiento(
                nuevoId, activo.getId(), fecha, tipo, descripcion, costo);

        return mantenimientoRepository.guardar(mantenimiento);
    }

    /**
     * Consulta el historial de mantenimientos de un activo a partir de su código.
     *
     * @param codigoActivo código único del activo
     * @return lista de mantenimientos registrados para el activo
     * @throws DatoInvalidoException si el código del activo está vacío
     * @throws ActivoNoEncontradoException si no existe un activo con el código indicado
     */
    public List<Mantenimiento> listarPorCodigoActivo(String codigoActivo)
            throws DatoInvalidoException, ActivoNoEncontradoException {
        if (codigoActivo == null || codigoActivo.isBlank()) {
            throw new DatoInvalidoException("El código del activo no puede estar vacío.");
        }

        Activo activo = activoRepository.buscarPorCodigo(codigoActivo.trim())
                .orElseThrow(() -> new ActivoNoEncontradoException(
                        "No se encontró un activo con el código: " + codigoActivo.trim()));

        return mantenimientoRepository.buscarPorActivo(activo.getId());
    }

    /**
     * Devuelve todos los mantenimientos registrados en el sistema.
     *
     * @return lista completa de mantenimientos
     */
    public List<Mantenimiento> listarTodos() {
        return mantenimientoRepository.listarTodos();
    }
}