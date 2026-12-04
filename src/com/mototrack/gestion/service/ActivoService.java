package com.mototrack.gestion.service;

import com.mototrack.gestion.exception.ActivoNoEncontradoException;
import com.mototrack.gestion.exception.DatoInvalidoException;
import com.mototrack.gestion.model.Activo;
import com.mototrack.gestion.model.Maquinaria;
import com.mototrack.gestion.model.Vehiculo;
import com.mototrack.gestion.repository.ActivoRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de lógica de negocio para gestionar activos (vehículos y maquinaria)
 * dentro del sistema MotoTrack.
 *
 * @author Derek Rodriguez
 */
public class ActivoService {

    private final ActivoRepository activoRepository;

    /**
     * Crea una instancia de {@code ActivoService} con su repositorio de activos.
     *
     * @param activoRepository repositorio para persistir y consultar activos
     * @throws DatoInvalidoException si el repositorio es nulo
     */
    public ActivoService(ActivoRepository activoRepository) throws DatoInvalidoException {
        if (activoRepository == null) {
            throw new DatoInvalidoException("El repositorio de activos no puede ser nulo.");
        }
        this.activoRepository = activoRepository;
    }

    /**
     * Registra un nuevo vehículo verificando que su código no esté duplicado.
     *
     * @param codigo código único del vehículo
     * @param marca marca del vehículo
     * @param modelo modelo del vehículo
     * @param kilometrajeActual kilometraje acumulado actual
     * @param intervaloKm intervalo de kilómetros entre mantenimientos
     * @return el vehículo registrado
     * @throws DatoInvalidoException si el código ya existe o algún dato es inválido
     */
    public Vehiculo registrarVehiculo(String codigo, String marca, String modelo,
                                      double kilometrajeActual, double intervaloKm)
            throws DatoInvalidoException {
        validarCodigoUnico(codigo);
        String nuevoId = activoRepository.generarId();
        Vehiculo vehiculo = new Vehiculo(nuevoId, codigo, marca, modelo, kilometrajeActual, intervaloKm);
        return (Vehiculo) activoRepository.guardar(vehiculo);
    }

    /**
     * Registra una nueva maquinaria verificando que su código no esté duplicado.
     *
     * @param codigo código único de la maquinaria
     * @param marca marca de la maquinaria
     * @param modelo modelo de la maquinaria
     * @param horasOperacion horas de operación acumuladas
     * @param intervaloHoras intervalo de horas entre mantenimientos
     * @return la maquinaria registrada
     * @throws DatoInvalidoException si el código ya existe o algún dato es inválido
     */
    public Maquinaria registrarMaquinaria(String codigo, String marca, String modelo,
                                          double horasOperacion, double intervaloHoras)
            throws DatoInvalidoException {
        validarCodigoUnico(codigo);
        String nuevoId = activoRepository.generarId();
        Maquinaria maquinaria = new Maquinaria(nuevoId, codigo, marca, modelo, horasOperacion, intervaloHoras);
        return (Maquinaria) activoRepository.guardar(maquinaria);
    }

    /**
     * Busca un activo por su código único.
     *
     * @param codigo código del activo a consultar
     * @return el activo encontrado
     * @throws DatoInvalidoException si el código es nulo o está vacío
     * @throws ActivoNoEncontradoException si no existe un activo con ese código
     */
    public Activo buscarPorCodigo(String codigo)
            throws DatoInvalidoException, ActivoNoEncontradoException {
        if (codigo == null || codigo.isBlank()) {
            throw new DatoInvalidoException("El código del activo no puede estar vacío.");
        }
        return activoRepository.buscarPorCodigo(codigo.trim())
                .orElseThrow(() -> new ActivoNoEncontradoException(
                        "No se encontró un activo con el código: " + codigo.trim()));
    }

    /**
     * Devuelve la lista completa de activos registrados.
     *
     * @return lista de activos
     */
    public List<Activo> listarActivos() {
        return activoRepository.listarTodos();
    }

    /**
     * Obtiene los activos que requieren atención o alerta (por ejemplo, fuera de servicio).
     *
     * @return lista de activos en alerta
     */
    public List<Activo> consultarAlertas() {
        List<Activo> alertas = new ArrayList<>();
        for (Activo activo : activoRepository.listarTodos()) {
            if (!activo.isEnOperacion()) {
                alertas.add(activo);
            }
        }
        return alertas;
    }

    private void validarCodigoUnico(String codigo) throws DatoInvalidoException {
        if (codigo == null || codigo.isBlank()) {
            throw new DatoInvalidoException("El código del activo no puede estar vacío.");
        }
        if (activoRepository.buscarPorCodigo(codigo.trim()).isPresent()) {
            throw new DatoInvalidoException("Ya existe un activo registrado con el código: " + codigo.trim());
        }
    }
}