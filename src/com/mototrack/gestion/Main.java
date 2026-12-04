package com.mototrack.gestion;

import com.mototrack.gestion.exception.DatoInvalidoException;
import com.mototrack.gestion.repository.ActivoRepository;
import com.mototrack.gestion.repository.ArchivoActivoRepository;
import com.mototrack.gestion.repository.ArchivoMantenimientoRepository;
import com.mototrack.gestion.repository.MantenimientoRepository;
import com.mototrack.gestion.service.ActivoService;
import com.mototrack.gestion.service.MantenimientoService;
import com.mototrack.gestion.ui.MenuConsola;

/**
 * Punto de entrada principal del sistema MotoTrack.
 *
 * @author Daniel Morales
 */
public class Main {

    /**
     * Inicializa las dependencias del sistema y ejecuta el menú por consola.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     * @throws DatoInvalidoException si ocurre un error al inicializar dependencias
     */
    public static void main(String[] args) throws DatoInvalidoException {
        ActivoRepository activoRepository = new ArchivoActivoRepository("datos/activos.csv");
        MantenimientoRepository mantenimientoRepository = new ArchivoMantenimientoRepository("datos/mantenimientos.csv");

        ActivoService activoService = new ActivoService(activoRepository);
        MantenimientoService mantenimientoService = new MantenimientoService(mantenimientoRepository, activoRepository);

        MenuConsola menu = new MenuConsola(activoService, mantenimientoService);
        menu.iniciar();
    }
}