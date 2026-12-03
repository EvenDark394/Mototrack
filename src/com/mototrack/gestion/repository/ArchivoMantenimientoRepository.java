package com.mototrack.gestion.repository;

import com.mototrack.gestion.exception.DatoInvalidoException;
import com.mototrack.gestion.model.Mantenimiento;
import com.mototrack.gestion.model.TipoMantenimiento;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de {@link MantenimientoRepository} que guarda el historial en un archivo CSV (Fase 2).
 *
 * <p>Formato de cada línea, separada por punto y coma:</p>
 * <pre>
 * id;activoId;fecha;tipo;costo;descripcion
 * 1;1;2026-12-03;PREVENTIVO;35.75;Cambio de aceite
 * </pre>
 * <p>La descripción va al final para que pueda contener punto y coma sin
 * romper la lectura.</p>
 *
 * <p>Al crearse, lee todo el archivo y lo carga en memoria. Cada vez que se
 * guarda un mantenimiento, el archivo se vuelve a escribir completo.</p>
 *
 * @author Leyka Arenas
 * @version 1.0
 */
public class ArchivoMantenimientoRepository implements MantenimientoRepository {

    /** Carácter que separa los campos de cada línea. */
    private static final String SEPARADOR = ";";

    /** Cantidad de campos que debe tener cada línea. */
    private static final int CAMPOS = 6;

    /** Primera línea del archivo; describe las columnas y se ignora al leer. */
    private static final String ENCABEZADO = "#id;activoId;fecha;tipo;costo;descripcion";

    /** Archivo donde se guardan los mantenimientos. */
    private final File archivo;

    /** Copia en memoria de los datos; se reutiliza para no repetir la lógica de búsqueda. */
    private final MemoriaMantenimientoRepository memoria = new MemoriaMantenimientoRepository();

    /**
     * Crea el repositorio y carga los mantenimientos que ya existan en el archivo.
     * Si el archivo no existe, se empieza vacío y se crea al guardar el primer registro.
     *
     * @param rutaArchivo ruta del archivo CSV (por ejemplo, {@code "datos/mantenimientos.csv"})
     * @throws PersistenciaException si el archivo existe pero no se puede leer
     *         o tiene alguna línea con formato inválido
     */
    public ArchivoMantenimientoRepository(String rutaArchivo) {
        this.archivo = new File(rutaArchivo);
        cargarDesdeArchivo();
    }

    /**
     * {@inheritDoc}
     *
     * <p>Después de guardar en memoria, reescribe el archivo completo.</p>
     */
    @Override
    public Mantenimiento guardar(Mantenimiento mantenimiento) {
        Mantenimiento guardado = memoria.guardar(mantenimiento);
        escribirArchivo();
        return guardado;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Mantenimiento> buscarPorId(String id) {
        return memoria.buscarPorId(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Mantenimiento> buscarPorActivo(String activoId) {
        return memoria.buscarPorActivo(activoId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Mantenimiento> listarTodos() {
        return memoria.listarTodos();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String generarId() {
        return memoria.generarId();
    }

    // ---------- Lectura ----------

    /**
     * Lee el archivo línea por línea y carga cada mantenimiento en memoria.
     * Ignora las líneas vacías y las que empiezan con {@code #}.
     *
     * @throws PersistenciaException si no se puede leer el archivo o una línea es inválida
     */
    private void cargarDesdeArchivo() {
        if (!archivo.exists()) {
            return;
        }
        try (BufferedReader lector = new BufferedReader(
                new FileReader(archivo, StandardCharsets.UTF_8))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (linea.isBlank() || linea.startsWith("#")) {
                    continue;
                }
                try {
                    memoria.guardar(convertirLinea(linea));
                } catch (DatoInvalidoException | RuntimeException e) {
                    throw new PersistenciaException("Línea " + numeroLinea
                            + " inválida en " + archivo.getName() + ": " + linea, e);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + archivo.getPath(), e);
        }
    }

    /**
     * Convierte una línea del archivo en un objeto {@link Mantenimiento}.
     *
     * <p>Se usa {@code split} con límite 6 para que cualquier punto y coma
     * extra quede dentro de la descripción.</p>
     *
     * @param linea línea del archivo con 6 campos
     * @return el mantenimiento creado a partir de la línea
     * @throws DatoInvalidoException si los datos no pasan las validaciones del modelo
     * @throws IllegalArgumentException si faltan campos o el tipo no existe
     * @throws NumberFormatException si el costo no se puede convertir
     */
    private Mantenimiento convertirLinea(String linea) throws DatoInvalidoException {
        String[] partes = linea.split(SEPARADOR, CAMPOS);
        if (partes.length != CAMPOS) {
            throw new IllegalArgumentException("Se esperaban " + CAMPOS
                    + " campos y hay " + partes.length);
        }
        String id = partes[0].trim();
        String activoId = partes[1].trim();
        String fecha = partes[2].trim();
        TipoMantenimiento tipo = TipoMantenimiento.valueOf(partes[3].trim());
        double costo = Double.parseDouble(partes[4].trim());
        String descripcion = partes[5];

        return new Mantenimiento(id, activoId, fecha, tipo, descripcion, costo);
    }

    // ---------- Escritura ----------

    /**
     * Escribe todos los mantenimientos en el archivo, reemplazando su contenido.
     * Crea la carpeta del archivo si todavía no existe.
     *
     * @throws PersistenciaException si no se puede escribir el archivo
     */
    private void escribirArchivo() {
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(
                new FileWriter(archivo, StandardCharsets.UTF_8))) {
            escritor.println(ENCABEZADO);
            for (Mantenimiento m : memoria.listarTodos()) {
                escritor.println(convertirMantenimiento(m));
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo escribir " + archivo.getPath(), e);
        }
    }

    /**
     * Convierte un mantenimiento en una línea de texto con el formato del archivo.
     *
     * @param m mantenimiento que se va a convertir
     * @return línea lista para escribir en el archivo
     */
    private String convertirMantenimiento(Mantenimiento m) {
        return limpiar(m.getId()) + SEPARADOR
                + limpiar(m.getActivoId()) + SEPARADOR
                + limpiar(m.getFecha()) + SEPARADOR
                + m.getTipo().name() + SEPARADOR
                + m.getCosto() + SEPARADOR
                + quitarSaltos(m.getDescripcion());
    }

    /**
     * Prepara un campo intermedio: cambia el punto y coma por coma
     * y quita los saltos de línea.
     *
     * @param texto texto original; puede ser {@code null}
     * @return texto seguro para escribir, o cadena vacía si era {@code null}
     */
    private String limpiar(String texto) {
        return quitarSaltos(texto).replace(SEPARADOR, ",");
    }

    /**
     * Reemplaza los saltos de línea por espacios, porque un salto dentro
     * del texto partiría el registro en dos líneas.
     *
     * @param texto texto original; puede ser {@code null}
     * @return texto sin saltos de línea, o cadena vacía si era {@code null}
     */
    private String quitarSaltos(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\n", " ").replace("\r", " ");
    }
}