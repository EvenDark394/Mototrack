package com.mototrack.gestion.repository;

import com.mototrack.gestion.model.Mantenimiento;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación en memoria de {@link MantenimientoRepository} (Fase 1).
 *
 * <p>Guarda los mantenimientos en un {@code ArrayList}. Sirve para pruebas
 * rápidas; los datos se pierden al cerrar el programa.</p>
 *
 * @author Leyka Arenas
 * @version 1.0
 */
public class MemoriaMantenimientoRepository implements MantenimientoRepository {

    /** Mantenimientos registrados, en el orden en que se guardaron. */
    private final List<Mantenimiento> mantenimientos = new ArrayList<>();

    /**
     * Crea un repositorio vacío.
     */
    public MemoriaMantenimientoRepository() {
    }

    /**
     * {@inheritDoc}
     *
     * <p>Si ya existía un mantenimiento con el mismo id, se reemplaza en la
     * misma posición para que no quede duplicado.</p>
     */
    @Override
    public Mantenimiento guardar(Mantenimiento mantenimiento) {
        if (mantenimiento == null) {
            throw new IllegalArgumentException("El mantenimiento no puede ser null");
        }
        if (mantenimiento.getId() == null || mantenimiento.getId().isBlank()) {
            throw new IllegalArgumentException("El mantenimiento debe tener un id");
        }
        for (int i = 0; i < mantenimientos.size(); i++) {
            if (mantenimientos.get(i).getId().equals(mantenimiento.getId())) {
                mantenimientos.set(i, mantenimiento);
                return mantenimiento;
            }
        }
        mantenimientos.add(mantenimiento);
        return mantenimiento;
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Mantenimiento> buscarPorId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (Mantenimiento m : mantenimientos) {
            if (m.getId().equals(id.trim())) {
                return Optional.of(m);
            }
        }
        return Optional.empty();
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Mantenimiento> buscarPorActivo(String activoId) {
        List<Mantenimiento> historial = new ArrayList<>();
        if (activoId == null) {
            return historial;
        }
        for (Mantenimiento m : mantenimientos) {
            if (m.getActivoId().equals(activoId.trim())) {
                historial.add(m);
            }
        }
        return historial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Mantenimiento> listarTodos() {
        return new ArrayList<>(mantenimientos);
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
        for (Mantenimiento m : mantenimientos) {
            try {
                mayor = Math.max(mayor, Integer.parseInt(m.getId()));
            } catch (NumberFormatException e) {
                // id que no es número: no cuenta para el consecutivo
            }
        }
        return String.valueOf(mayor + 1);
    }
}