package com.mototrack.gestion.repository;

import com.mototrack.gestion.model.Mantenimiento;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para el historial de mantenimientos.
 *
 * <p>Cada mantenimiento está asociado a un activo mediante el id del activo
 * ({@code activoId}), por lo que esta interfaz permite consultar el historial
 * completo de un vehículo o máquina.</p>
 *
 * @author Leyka Arenas
 * @version 1.0
 * @see MemoriaMantenimientoRepository
 * @see ArchivoMantenimientoRepository
 */
public interface MantenimientoRepository {
    /**
     * Guarda un mantenimiento nuevo o actualiza uno existente.
     *
     * <p>El mantenimiento debe traer su id. Si ya existe uno con ese id,
     * se reemplaza. Para obtener un id nuevo se puede usar {@link #generarId()}.</p>
     *
     * @param mantenimiento mantenimiento que se desea guardar; no puede ser {@code null} ni tener id vacío
     * @return el mismo mantenimiento que se guardó
     * @throws IllegalArgumentException si {@code mantenimiento} es {@code null} o su id está vacío
     * @throws PersistenciaException si ocurre un error al guardar en el medio de almacenamiento
     */
    Mantenimiento guardar(Mantenimiento mantenimiento);

    /**
     * Busca un mantenimiento por su identificador.
     *
     * @param id identificador del mantenimiento
     * @return un {@code Optional} con el mantenimiento, o vacío si no existe
     */
    Optional<Mantenimiento> buscarPorId(String id);

    /**
     * Devuelve el historial de mantenimientos de un activo.
     *
     * @param activoId id del activo
     * @return lista con los mantenimientos del activo; vacía si no tiene ninguno
     *         o si el id es {@code null}
     */
    List<Mantenimiento> buscarPorActivo(String activoId);

    /**
     * Devuelve todos los mantenimientos registrados, en el orden en que se guardaron.
     *
     * @return lista nueva con los mantenimientos; vacía si no hay ninguno
     */
    List<Mantenimiento> listarTodos();

    /**
     * Genera un id que todavía no está en uso.
     * Los ids son números consecutivos guardados como texto ({@code "1"}, {@code "2"}, ...).
     *
     * @return id disponible para un mantenimiento nuevo
     */
    String generarId();
}