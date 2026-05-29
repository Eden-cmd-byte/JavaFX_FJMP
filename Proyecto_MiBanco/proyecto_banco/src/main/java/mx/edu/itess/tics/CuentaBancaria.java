package mx.edu.itess.tics;

public class CuentaBancaria {
    private String numeroCuenta;
    private String titular;
    private double saldo;

    // Constructor para inicializar una nueva cuenta o reconstruirla desde el archivo .db
    public CuentaBancaria(String numeroCuenta, String titular, double saldo) {
        this.numeroCuenta = numeroCuenta;
        this.titular = titular;
        this.saldo = saldo;
    }

    // Metodo para depositar dinero (Encapsula la validacion logica)
    public boolean depositar(double monto) {
        if (monto > 0) {
            this.saldo += monto;
            return true;
        }
        return false;
    }

    // Metodo para retirar dinero (Valida fondos suficientes)
    public boolean retirar(double monto) {
        if (monto > 0 && monto <= this.saldo) {
            this.saldo -= monto;
            return true;
        }
        return false;
    }

    // Metodos Getter y Setter (Encapsulamiento)
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public String getTitular() {
        return titular;
    }

    public double getSaldo() {
        return saldo;
    }

    // Formato de texto plano para guardar comodamente en el archivo MiBanco.db
    @Override
    public String toString() {
        return numeroCuenta + "," + titular + "," + saldo;
    }
}