package com.mototrack.gestion.ui;

import com.mototrack.gestion.exception.ActivoNoEncontradoException;
import com.mototrack.gestion.exception.DatoInvalidoException;
import com.mototrack.gestion.model.TipoMantenimiento;
import java.util.Scanner;

/**
 * Interfaz de línea de comandos para interactuar con el sistema MotoTrack,
 * permitiendo gestionar activos, mantenimientos y consultas desde consola.
 *
 * @author Daniel Morales
 */
public class MenuConsola {

    private final Scanner scanner;

    /**
     * Inicializa el menú de consola con un lector de entrada estándar.
     */
    public MenuConsola() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Inicia el bucle principal del menú en consola hasta que el usuario elija salir.
     */
    public void iniciar() {
        boolean ejecutando = true;

        while (ejecutando) {
            mostrarMenu();
            int opcion = leerEntero("Selecciona una opcion: ");

            try {
                switch (opcion) {
                    case 1 -> registrarActivo();
                    case 2 -> registrarMantenimiento();
                    case 3 -> listarActivos();
                    case 4 -> consultarAlertas();
                    case 0 -> {
                        ejecutando = false;
                        System.out.println("Saliendo de MotoTrack. Hasta luego.");
                    }
                    default -> System.out.println("Opcion no valida. Intenta de nuevo.");
                }
            } catch (DatoInvalidoException | ActivoNoEncontradoException e) {
                System.out.println("Error de validacion o consulta: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Ocurrio un error inesperado: " + e.getMessage());
            }

            System.out.println();
        }
    }

    private void mostrarMenu() {
        System.out.println("=== MOTOTRACK - MENU PRINCIPAL ===");
        System.out.println("1. Registrar vehiculo o maquinaria");
        System.out.println("2. Registrar mantenimiento");
        System.out.println("3. Listar activos registrados");
        System.out.println("4. Consultar alertas de mantenimiento");
        System.out.println("0. Salir");
    }

    private void registrarActivo() throws DatoInvalidoException {
        System.out.println("--- Registro de Activo ---");
        String codigo = leerTexto("Codigo: ");
        String marca = leerTexto("Marca: ");
        String modelo = leerTexto("Modelo: ");

        System.out.println("Datos capturados para [" + codigo + "] - " + marca + " " + modelo);
        System.out.println("(Pendiente conectar con la capa de servicio)");
    }

    private void registrarMantenimiento() throws DatoInvalidoException, ActivoNoEncontradoException {
        System.out.println("--- Registro de Mantenimiento ---");
        String codigo = leerTexto("Codigo del activo: ");
        TipoMantenimiento tipo = leerTipoMantenimiento();
        String descripcion = leerTexto("Descripcion del servicio: ");
        double costo = leerDecimal("Costo: ");

        System.out.println("Mantenimiento preparado para [" + codigo + "] (" + tipo + ", costo: " + costo + ")");
        System.out.println("Detalle: " + descripcion);
        System.out.println("(Pendiente conectar con la capa de servicio)");
    }

    private void listarActivos() {
        System.out.println("--- Listado de Activos ---");
        System.out.println("(Pendiente conectar con la capa de servicio)");
    }

    private void consultarAlertas() {
        System.out.println("--- Alertas de Mantenimiento ---");
        System.out.println("(Pendiente conectar con la capa de servicio)");
    }

    private TipoMantenimiento leerTipoMantenimiento() throws DatoInvalidoException {
        System.out.println("Tipo de mantenimiento: 1) PREVENTIVO  2) CORRECTIVO");
        int tipoOpcion = leerEntero("Elige una opcion: ");

        return switch (tipoOpcion) {
            case 1 -> TipoMantenimiento.PREVENTIVO;
            case 2 -> TipoMantenimiento.CORRECTIVO;
            default -> throw new DatoInvalidoException("Debes elegir 1 para PREVENTIVO o 2 para CORRECTIVO.");
        };
    }

    private String leerTexto(String mensaje) throws DatoInvalidoException {
        System.out.print(mensaje);
        String entrada = scanner.nextLine().trim();
        if (entrada.isEmpty()) {
            throw new DatoInvalidoException("El campo '" + mensaje.replace(":", "").trim() + "' no puede estar vacio.");
        }
        return entrada;
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida. Escribe un numero entero.");
            }
        }
    }

    private double leerDecimal(String mensaje) throws DatoInvalidoException {
        System.out.print(mensaje);
        String linea = scanner.nextLine().trim().replace(",", ".");
        try {
            double valor = Double.parseDouble(linea);
            if (valor < 0) {
                throw new DatoInvalidoException("El valor numerico no puede ser negativo.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("Debes ingresar un numero valido.");
        }
    }
}