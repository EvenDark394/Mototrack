package com.mototrack.gestion.repository;

import com.mototrack.gestion.model.Activo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria de {@link ActivoRepository} (Fase 1).
 *
 * <p>Guarda los activos en un mapa donde la llave es el id. Se usa
 * {@code LinkedHashMap} (un tipo de {@code HashMap}) para conservar el orden
 * en que se registraron. Sirve para pruebas rápidas; los datos se pierden
 * al cerrar el programa.</p>
 *
 * @author Leyka Arenas
 * @version 1.0
 */
public class MemoriaActivoRepository implements ActivoRepository {

    /** Activos registrados, indexados por su id. */
    private final Map<String, Activo> activos = new LinkedHashMap<>();

    /**
     * Crea un repositorio vacío.
     */
    public MemoriaActivoRepository() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Activo guardar(Activo activo) {
        if (activo == null) {
            throw new IllegalArgumentException("El activo no puede ser null");
        }
        if (activo.getId() == null || activo.getId().isBlank()) {
            throw new IllegalArgumentException("El activo debe tener un id");
        }
        activos.put(activo.getId(), activo);
        return activo;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Activo> buscarPorId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(activos.get(id.trim()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Activo> buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return Optional.empty();
        }
        for (Activo activo : activos.values()) {
            if (activo.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return Optional.of(activo);
            }
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Activo> listarTodos() {
        return new ArrayList<>(activos.values());
    }

    /**
     * {@inheritDoc}
     *
     * <p>Busca el id numérico más alto que exista y devuelve el siguiente.
     * Los ids que no son números se ignoran.</p>
     */
    @Override
    public String generarId() {
        int mayor = 0;
        for (String id : activos.keySet()) {
            try {
                mayor = Math.max(mayor, Integer.parseInt(id));
            } catch (NumberFormatException e) {
                // id que no es número: no cuenta para el consecutivo
            }
        }
        return String.valueOf(mayor + 1);
    }
}