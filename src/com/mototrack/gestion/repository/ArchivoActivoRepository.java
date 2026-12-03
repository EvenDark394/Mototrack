package com.mototrack.gestion.repository;

import com.mototrack.gestion.exception.DatoInvalidoException;
import com.mototrack.gestion.model.Activo;
import com.mototrack.gestion.model.Maquinaria;
import com.mototrack.gestion.model.Vehiculo;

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
 * Implementación de {@link ActivoRepository} que guarda los datos en un archivo CSV (Fase 2).
 *
 * <p>Formato de cada línea, separada por punto y coma:</p>
 * <pre>
 * TIPO;id;codigo;marca;modelo;enOperacion;valorActual;intervalo
 * VEHICULO;1;MOT-001;Honda;CB190;true;12000.0;5000.0
 * MAQUINARIA;2;GEN-001;Caterpillar;C9;true;850.0;250.0
 * </pre>
 * <p>Para un vehículo, {@code valorActual} e {@code intervalo} son kilómetros;
 * para la maquinaria son horas de operación.</p>
 *
 * <p>Al crearse, lee todo el archivo y lo carga en memoria. Cada vez que se
 * guarda un activo, el archivo se vuelve a escribir completo.</p>
 *
 * @author Leyka Arenas
 * @version 1.0
 */
public class ArchivoActivoRepository implements ActivoRepository {

    /** Carácter que separa los campos de cada línea. */
    private static final String SEPARADOR = ";";

    /** Cantidad de campos que debe tener cada línea. */
    private static final int CAMPOS = 8;

    /** Primera línea del archivo; describe las columnas y se ignora al leer. */
    private static final String ENCABEZADO =
            "#tipo;id;codigo;marca;modelo;enOperacion;valorActual;intervalo";

    /** Archivo donde se guardan los activos. */
    private final File archivo;

    /** Copia en memoria de los datos; se reutiliza para no repetir la lógica de búsqueda. */
    private final MemoriaActivoRepository memoria = new MemoriaActivoRepository();

    /**
     * Crea el repositorio y carga los activos que ya existan en el archivo.
     * Si el archivo no existe, se empieza vacío y se crea al guardar el primer activo.
     *
     * @param rutaArchivo ruta del archivo CSV (por ejemplo, {@code "datos/activos.csv"})
     * @throws PersistenciaException si el archivo existe pero no se puede leer
     *         o tiene alguna línea con formato inválido
     */
    public ArchivoActivoRepository(String rutaArchivo) {
        this.archivo = new File(rutaArchivo);
        cargarDesdeArchivo();
    }
    /**
     * {@inheritDoc}
     *
     * <p>Después de guardar en memoria, reescribe el archivo completo.</p>
     */
    @Override
    public Activo guardar(Activo activo) {
        Activo guardado = memoria.guardar(activo);
        escribirArchivo();
        return guardado;
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Activo> buscarPorId(String id) {
        return memoria.buscarPorId(id);
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Activo> buscarPorCodigo(String codigo) {
        return memoria.buscarPorCodigo(codigo);
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Activo> listarTodos() {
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
     * Lee el archivo línea por línea y carga cada activo en memoria.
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
     * Convierte una línea del archivo en un objeto {@link Vehiculo} o {@link Maquinaria}.
     *
     * @param linea línea del archivo con 8 campos separados por {@code ;}
     * @return el activo creado a partir de la línea
     * @throws DatoInvalidoException si los datos no pasan las validaciones del modelo
     * @throws IllegalArgumentException si la cantidad de campos o el tipo no son válidos
     * @throws NumberFormatException si algún valor numérico no se puede convertir
     */
    private Activo convertirLinea(String linea) throws DatoInvalidoException {
        String[] partes = linea.split(SEPARADOR, -1);
        if (partes.length != CAMPOS) {
            throw new IllegalArgumentException("Se esperaban " + CAMPOS
                    + " campos y hay " + partes.length);
        }
        String tipo = partes[0].trim();
        String id = partes[1].trim();
        String codigo = partes[2];
        String marca = partes[3];
        String modelo = partes[4];
        boolean enOperacion = Boolean.parseBoolean(partes[5].trim());
        double valorActual = Double.parseDouble(partes[6].trim());
        double intervalo = Double.parseDouble(partes[7].trim());

        Activo activo;
        switch (tipo) {
            case "VEHICULO":
                activo = new Vehiculo(id, codigo, marca, modelo, valorActual, intervalo);
                break;
            case "MAQUINARIA":
                activo = new Maquinaria(id, codigo, marca, modelo, valorActual, intervalo);
                break;
            default:
                throw new IllegalArgumentException("Tipo de activo desconocido: " + tipo);
        }
        // El constructor siempre lo deja en operación; se restaura el valor guardado
        activo.setEnOperacion(enOperacion);
        return activo;
    }

    // ---------- Escritura ----------

    /**
     * Escribe todos los activos en el archivo, reemplazando su contenido.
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
            for (Activo activo : memoria.listarTodos()) {
                escritor.println(convertirActivo(activo));
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo escribir " + archivo.getPath(), e);
        }
    }

    /**
     * Convierte un activo en una línea de texto con el formato del archivo.
     *
     * @param activo activo que se va a convertir
     * @return línea lista para escribir en el archivo
     * @throws IllegalArgumentException si el activo no es {@link Vehiculo} ni {@link Maquinaria}
     */
    private String convertirActivo(Activo activo) {
        String tipo;
        double valorActual;
        double intervalo;
        if (activo instanceof Vehiculo) {
            Vehiculo v = (Vehiculo) activo;
            tipo = "VEHICULO";
            valorActual = v.getKilometrajeActual();
            intervalo = v.getIntervaloKm();
        } else if (activo instanceof Maquinaria) {
            Maquinaria m = (Maquinaria) activo;
            tipo = "MAQUINARIA";
            valorActual = m.getHorasOperacion();
            intervalo = m.getIntervaloHoras();
        } else {
            throw new IllegalArgumentException("Tipo de activo no soportado: "
                    + activo.getClass().getSimpleName());
        }
        return tipo + SEPARADOR
                + limpiar(activo.getId()) + SEPARADOR
                + limpiar(activo.getCodigo()) + SEPARADOR
                + limpiar(activo.getMarca()) + SEPARADOR
                + limpiar(activo.getModelo()) + SEPARADOR
                + activo.isEnOperacion() + SEPARADOR
                + valorActual + SEPARADOR
                + intervalo;
    }

    /**
     * Reemplaza los caracteres que romperían el formato del archivo:
     * el punto y coma se cambia por coma y los saltos de línea por espacios.
     *
     * @param texto texto original; puede ser {@code null}
     * @return texto seguro para escribir, o cadena vacía si era {@code null}
     */
    private String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(SEPARADOR, ",").replace("\n", " ").replace("\r", " ");
    }
}