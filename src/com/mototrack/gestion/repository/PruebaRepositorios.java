package com.mototrack.gestion.repository;

import com.mototrack.gestion.model.Activo;
import com.mototrack.gestion.model.Mantenimiento;
import com.mototrack.gestion.model.Maquinaria;
import com.mototrack.gestion.model.TipoMantenimiento;
import com.mototrack.gestion.model.Vehiculo;
import java.io.File;

/**
 * Prueba manual de los repositorios en memoria y en archivo.
 *
 * <p>Al ejecutarla muestra cada caso con {@code OK} o {@code FALLA}
 * y al final indica si todo pasó.</p>
 *
 * @author Leyka Arenas
 * @version 1.0
 */
public class PruebaRepositorios {

    /** Cantidad de verificaciones que fallaron. */
    private static int fallos = 0;

    /** Clase de utilidad; no se instancia. */
    private PruebaRepositorios() {
    }

    /**
     * Ejecuta todas las pruebas.
     *
     * @param args no se usan
     * @throws Exception si el modelo rechaza algún dato de prueba
     */
    public static void main(String[] args) throws Exception {
        probarMemoria();
        probarArchivo();
        System.out.println(fallos == 0 ? "\nTODO OK" : "\nFALLOS: " + fallos);
    }

    /**
     * Prueba los repositorios en memoria: generación de ids, búsquedas,
     * actualización sin duplicados e historial por activo.
     *
     * @throws Exception si el modelo rechaza algún dato de prueba
     */
    private static void probarMemoria() throws Exception {
        System.out.println("== Memoria ==");
        ActivoRepository activos = new MemoriaActivoRepository();
        MantenimientoRepository mants = new MemoriaMantenimientoRepository();

        verificar("primer id es 1", activos.generarId().equals("1"));
        activos.guardar(new Vehiculo(activos.generarId(), "MOT-001", "Honda", "CB190", 12000, 5000));
        activos.guardar(new Maquinaria(activos.generarId(), "GEN-001", "Caterpillar", "C9", 850, 250));

        verificar("ids consecutivos", activos.buscarPorCodigo("GEN-001").get().getId().equals("2"));
        verificar("buscar por código sin importar mayúsculas", activos.buscarPorCodigo("mot-001").isPresent());
        verificar("código inexistente da vacío", activos.buscarPorCodigo("XXX").isEmpty());
        verificar("buscar por id", activos.buscarPorId("2").get().getMarca().equals("Caterpillar"));
        verificar("listar todos", activos.listarTodos().size() == 2);

        // Actualizar: mismo objeto, nuevo kilometraje
        Vehiculo moto = (Vehiculo) activos.buscarPorId("1").get();
        moto.setKilometrajeActual(13000);
        activos.guardar(moto);
        verificar("actualizar no duplica", activos.listarTodos().size() == 2);

        mants.guardar(new Mantenimiento(mants.generarId(), "1", "2026-11-01",
                TipoMantenimiento.PREVENTIVO, "Cambio de aceite", 25.0));
        mants.guardar(new Mantenimiento(mants.generarId(), "1", "2026-12-01",
                TipoMantenimiento.CORRECTIVO, "Cadena", 40.0));
        mants.guardar(new Mantenimiento(mants.generarId(), "2", "2026-12-02",
                TipoMantenimiento.PREVENTIVO, "Filtros", 60.0));

        verificar("historial por activo", mants.buscarPorActivo("1").size() == 2);
        verificar("historial vacío si no hay", mants.buscarPorActivo("99").isEmpty());
        verificar("listar mantenimientos", mants.listarTodos().size() == 3);
        verificar("siguiente id de mantenimiento", mants.generarId().equals("4"));

        boolean rechazado = false;
        try {
            activos.guardar(null);
        } catch (IllegalArgumentException e) {
            rechazado = true;
        }
        verificar("rechaza null", rechazado);
    }

    /**
     * Prueba los repositorios en archivo: guarda datos, crea repositorios nuevos
     * que leen el mismo archivo (como si se reiniciara el programa) y verifica
     * que todo se conserve, incluido el tipo de cada activo.
     *
     * @throws Exception si el modelo rechaza algún dato de prueba
     */
    private static void probarArchivo() throws Exception {
        System.out.println("== Archivo ==");
        String rutaActivos = "datos_prueba/activos.csv";
        String rutaMants = "datos_prueba/mantenimientos.csv";
        new File(rutaActivos).delete();
        new File(rutaMants).delete();

        // "Primera ejecución" del programa
        ActivoRepository activos = new ArchivoActivoRepository(rutaActivos);
        MantenimientoRepository mants = new ArchivoMantenimientoRepository(rutaMants);
        activos.guardar(new Vehiculo(activos.generarId(), "MOT-001", "Yamaha", "FZ;150", 5000.5, 3000));
        Maquinaria planta = new Maquinaria(activos.generarId(), "GEN-001", "Cat", "C9", 120, 250);
        planta.setEnOperacion(false);
        activos.guardar(planta);
        mants.guardar(new Mantenimiento(mants.generarId(), "1", "2026-12-03",
                TipoMantenimiento.PREVENTIVO, "Aceite; filtro y bujía", 35.75));

        // "Segunda ejecución": objetos nuevos que leen lo que quedó en disco
        ActivoRepository activos2 = new ArchivoActivoRepository(rutaActivos);
        MantenimientoRepository mants2 = new ArchivoMantenimientoRepository(rutaMants);

        verificar("activos persisten", activos2.listarTodos().size() == 2);
        Activo a = activos2.buscarPorCodigo("MOT-001").get();
        verificar("vuelve como Vehiculo (polimorfismo)", a instanceof Vehiculo
                && ((Vehiculo) a).getKilometrajeActual() == 5000.5
                && ((Vehiculo) a).getIntervaloKm() == 3000);
        Activo b = activos2.buscarPorId("2").get();
        verificar("vuelve como Maquinaria con su estado", b instanceof Maquinaria
                && ((Maquinaria) b).getIntervaloHoras() == 250
                && !b.isEnOperacion());
        verificar("punto y coma en modelo no rompe", a.getModelo().equals("FZ,150"));
        verificar("próximo mantenimiento se calcula igual", a.calcularProximoMantenimiento() == 8000.5);

        Mantenimiento m = mants2.buscarPorActivo("1").get(0);
        verificar("mantenimiento persiste", m.getCosto() == 35.75
                && m.getTipo() == TipoMantenimiento.PREVENTIVO
                && m.getFecha().equals("2026-12-03"));
        verificar("descripción con ; se conserva", m.getDescripcion().equals("Aceite; filtro y bujía"));

        verificar("id continúa después de recargar", activos2.generarId().equals("3"));
    }

    /**
     * Muestra el resultado de un caso y cuenta los fallos.
     *
     * @param nombre descripción del caso
     * @param condicion {@code true} si el caso pasó
     */
    private static void verificar(String nombre, boolean condicion) {
        System.out.println((condicion ? "  OK    " : "  FALLA ") + nombre);
        if (!condicion) {
            fallos++;
        }
    }
}