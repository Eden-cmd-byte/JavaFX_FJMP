package mx.edu.itess.tics;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GestorArchivos {

    private static final String ARCHIVO_DB = "MiBanco.db";
    private static final String ARCHIVO_LOG = "MiBanco.log";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Guarda la lista completa de cuentas en el archivo MiBanco.db.
     * Se invoca principalmente al salir del sistema.
     */
    public static void guardarCuentas(List<CuentaBancaria> cuentas) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO_DB))) {
            for (CuentaBancaria cuenta : cuentas) {
                bw.write(cuenta.toString());
                bw.newLine();
            }
            registrarLog("SISTEMA", "Todas las cuentas fueron respaldadas en " + ARCHIVO_DB);
        } catch (IOException e) {
            System.err.println("Error al guardar en la base de datos: " + e.getMessage());
        }
    }

    /**
     * Lee el archivo MiBanco.db al arrancar el programa y reconstruye
     * la lista de cuentas bancarias en memoria.
     */
    public static List<CuentaBancaria> cargarCuentas() {
        List<CuentaBancaria> cuentas = new ArrayList<>();
        File archivo = new File(ARCHIVO_DB);

        // Si el archivo no existe, significa que es la primera vez que se corre el programa
        if (!archivo.exists()) {
            registrarLog("SISTEMA", "Archivo " + ARCHIVO_DB + " no encontrado. Se creara uno nuevo al guardar.");
            return cuentas;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                
                // Separamos los datos por la coma (numeroCuenta,titular,saldo)
                String[] datos = linea.split(",");
                if (datos.length == 3) {
                    String numero = datos[0];
                    String titular = datos[1];
                    double saldo = Double.parseDouble(datos[2]);
                    
                    // Reconstuimos el objeto CuentaBancaria mediante su constructor
                    cuentas.add(new CuentaBancaria(numero, titular, saldo));
                }
            }
            registrarLog("SISTEMA", "Cuentas reconstruidas con exito desde " + ARCHIVO_DB);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar las cuentas: " + e.getMessage());
        }

        return cuentas;
    }

    /**
     * Escribe un registro en tiempo real dentro de MiBanco.log cada vez que
     * ocurre un movimiento (deposito, retiro, creacion, etc.).
     */
    public static void registrarLog(String numeroCuenta, String accion) {
        String timestamp = LocalDateTime.now().format(FORMATO_FECHA);
        // El true en el FileWriter activa el modo 'append' para no borrar los registros anteriores
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO_LOG, true))) {
            bw.write("[" + timestamp + "] Cuenta: " + numeroCuenta + " | Operacion: " + accion);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error al escribir en el archivo log: " + e.getMessage());
        }
    }
}