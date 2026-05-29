package mx.edu.itess.tics;

import java.util.List;

public class BancoController {

    private List<CuentaBancaria> listaCuentas;

    public BancoController() {
        // Al instanciar la controladora, reconstruimos las cuentas guardadas en el archivo .db
        this.listaCuentas = GestorArchivos.cargarCuentas();
    }

    /**
     * Crea una nueva cuenta bancaria, valida que el numero no este duplicado,
     * la agrega a la lista en memoria y registra la accion en el log.
     */
    public boolean crearCuenta(String numeroCuenta, String titular, double saldoInicial) {
        // Validacion de negocio: evitar numeros de cuenta duplicados
        if (buscarCuenta(numeroCuenta) != null) {
            GestorArchivos.registrarLog(numeroCuenta, "FALLO AL CREAR: Numero de cuenta ya existente.");
            return false;
        }

        CuentaBancaria nuevaCuenta = new CuentaBancaria(numeroCuenta, titular, saldoInicial);
        listaCuentas.add(nuevaCuenta);
        
        // Registramos en tiempo real en el archivo log
        GestorArchivos.registrarLog(numeroCuenta, "CUENTA CREADA. Titular: " + titular + " | Saldo Inicial: $" + saldoInicial);
        return true;
    }

    /**
     * Busca una cuenta en la lista de la memoria RAM usando el numero de cuenta.
     */
    public CuentaBancaria buscarCuenta(String numeroCuenta) {
        for (CuentaBancaria cuenta : listaCuentas) {
            if (cuenta.getNumeroCuenta().equals(numeroCuenta)) {
                return cuenta;
            }
        }
        return null;
    }

    /**
     * Realiza un deposito en una cuenta especifica, actualiza la memoria y escribe el log.
     */
    public boolean realizarDeposito(String numeroCuenta, double monto) {
        CuentaBancaria cuenta = buscarCuenta(numeroCuenta);
        if (cuenta != null && cuenta.depositar(monto)) {
            GestorArchivos.registrarLog(numeroCuenta, "DEPOSITO EXITOSO: +$" + monto + " | Nuevo Saldo: $" + cuenta.getSaldo());
            return true;
        }
        GestorArchivos.registrarLog(numeroCuenta != null ? numeroCuenta : "DESCONOCIDA", "FALLO DE DEPOSITO: Monto invalido o cuenta inexistente.");
        return false;
    }

    /**
     * Realiza un retiro validando fondos suficientes, actualiza la memoria y escribe el log.
     */
    public boolean realizarRetiro(String numeroCuenta, double monto) {
        CuentaBancaria cuenta = buscarCuenta(numeroCuenta);
        if (cuenta != null && cuenta.retirar(monto)) {
            GestorArchivos.registrarLog(numeroCuenta, "RETIRO EXITOSO: -$" + monto + " | Nuevo Saldo: $" + cuenta.getSaldo());
            return true;
        }
        GestorArchivos.registrarLog(numeroCuenta != null ? numeroCuenta : "DESCONOCIDA", "FALLO DE RETIRO: Fondos insuficientes o monto invalido.");
        return false;
    }

    /**
     * Devuelve la lista completa de cuentas en memoria (util para mostrarlas en la interfaz).
     */
    public List<CuentaBancaria> obtenerTodasLasCuentas() {
        return this.listaCuentas;
    }

    /**
     * Guarda el estado final de todas las cuentas en el archivo MiBanco.db.
     * Este metodo sera invocado de manera obligatoria cuando el usuario cierre la aplicacion.
     */
    public void cerrarBancoYGuardar() {
        GestorArchivos.guardarCuentas(listaCuentas);
        GestorArchivos.registrarLog("SISTEMA", "Cierre de sesion seguro. Base de datos actualizada de forma exitosa.");
    }
}