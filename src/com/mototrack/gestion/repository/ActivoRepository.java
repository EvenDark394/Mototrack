package com.mototrack.gestion.repository;

import com.mototrack.gestion.model.Activo;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para los activos del sistema (vehículos y maquinaria).
 *
 * <p>Las demás capas solo trabajan con esta interfaz, sin saber si los datos se
 * guardan en memoria o en un archivo. Gracias a eso se puede cambiar la forma de
 * almacenamiento sin modificar los servicios.</p>
 *
 * @author Leyka Arenas
 * @version 1.0
 * @see MemoriaActivoRepository
 * @see ArchivoActivoRepository
 */
public interface ActivoRepository {
    /**
     * Guarda un activo nuevo o actualiza uno existente.
     *
     * <p>El activo debe traer su id. Si ya existe un activo con ese id,
     * se reemplaza (así se actualizan, por ejemplo, los kilómetros).
     * Para obtener un id nuevo se puede usar {@link #generarId()}.</p>
     *
     * @param activo activo que se desea guardar; no puede ser {@code null} ni tener id vacío
     * @return el mismo activo que se guardó
     * @throws IllegalArgumentException si {@code activo} es {@code null} o su id está vacío
     * @throws PersistenciaException si ocurre un error al guardar en el medio de almacenamiento
     */
    Activo guardar(Activo activo);
    /**
     * Busca un activo por su identificador interno.
     *
     * @param id identificador del activo
     * @return un {@code Optional} con el activo, o vacío si no existe
     */
    Optional<Activo> buscarPorId(String id);
    /**
     * Busca un activo por su código (por ejemplo, {@code "MOT-001"}).
     * La búsqueda no distingue entre mayúsculas y minúsculas.
     *
     * @param codigo código del activo
     * @return un {@code Optional} con el activo, o vacío si no existe o si el código es {@code null}
     */
    Optional<Activo> buscarPorCodigo(String codigo);
    /**
     * Devuelve todos los activos registrados, en el orden en que se guardaron.
     *
     * @return lista nueva con los activos; vacía si no hay ninguno
     */
    List<Activo> listarTodos();
    /**
     * Genera un id que todavía no está en uso.
     * Los ids son números consecutivos guardados como texto ({@code "1"}, {@code "2"}, ...).
     *
     * @return id disponible para un activo nuevo
     */
    String generarId();
}