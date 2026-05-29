package mx.edu.itess.tics;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    private BancoController controlador;

    // Componentes para la Pestaña 1: Registro
    private TextField txtRegNumero, txtRegTitular, txtRegSaldo;
    private Button btnRegistrar;

    // Componentes para la Pestaña 2: Movimientos
    private TextField txtMovNumero, txtMovMonto;
    private Label lblMovInfoCuenta; // Muestra el estado actual al buscar
    private Button btnBuscar, btnDeposito, btnRetiro;

    // Componentes para la Pestaña 3: Reporte
    private TextArea txtReporteCuentas;
    private Button btnRefrescar;

    @Override
    public void start(Stage primaryStage) {
        // Inicializamos el controlador (reconstruye la BD desde MiBanco.db automáticamente)
        controlador = new BancoController();

        primaryStage.setTitle("ITESS - Sistema Bancario MiBanco v1.0");

        // Contenedor principal de Pestañas
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Crear las pestañas individuales
        Tab tabRegistro = new Tab("Registrar Cuenta", crearPanelRegistro());
        Tab tabMovimientos = new Tab("Depósitos / Retiros", crearPanelMovimientos());
        Tab tabReporte = new Tab("Inventario de Cuentas", crearPanelReporte());

        tabPane.getTabs().addAll(tabRegistro, tabMovimientos, tabReporte);

        // CONFIGURACIÓN CRÍTICA DEL EXAMEN: Guardar datos al salir con la "X"
        primaryStage.setOnCloseRequest(e -> {
            System.out.println("Guardando datos de forma segura antes de cerrar...");
            controlador.cerrarBancoYGuardar();
        });

        // Diseño de la escena principal (Colores institucionales oscuros opcionales mediante estilos)
        VBox raiz = new VBox(tabPane);
        Scene escena = new Scene(raiz, 550, 400);
        
        primaryStage.setScene(escena);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    /**
     * PESTAÑA 1: Formulario para el alta de nuevas cuentas
     */
    private VBox crearPanelRegistro() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label("Apertura de Nueva Cuenta Bancaria");
        lblTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        txtRegNumero = new TextField();
        txtRegNumero.setPromptText("Ej. 12345");
        txtRegTitular = new TextField();
        txtRegTitular.setPromptText("Nombre completo del cliente");
        txtRegSaldo = new TextField();
        txtRegSaldo.setPromptText("Monto de apertura ($)");

        btnRegistrar = new Button("Dar de Alta Cuenta");
        btnRegistrar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        // Evento para Registrar
        btnRegistrar.setOnAction(e -> {
            String numero = txtRegNumero.getText().trim();
            String titular = txtRegTitular.getText().trim();
            String saldoTxt = txtRegSaldo.getText().trim();

            if (numero.isEmpty() || titular.isEmpty() || saldoTxt.isEmpty()) {
                mostrarAlerta("Campos Vacíos", "Por favor rellene todos los campos.", Alert.AlertType.WARNING);
                return;
            }

            try {
                double saldoInicial = Double.parseDouble(saldoTxt);
                if (controlador.crearCuenta(numero, titular, saldoInicial)) {
                    mostrarAlerta("Éxito", "Cuenta registrada de forma correcta.", Alert.AlertType.INFORMATION);
                    // Limpiamos los campos
                    txtRegNumero.clear();
                    txtRegTitular.clear();
                    txtRegSaldo.clear();
                    actualizarAreaReporte(); // Refresca los datos en la pestaña de vista
                } else {
                    mostrarAlerta("Error de Duplicado", "El número de cuenta ya existe en el sistema.", Alert.AlertType.ERROR);
                }
            } catch (NumberFormatException ex) {
                mostrarAlerta("Error Numérico", "El saldo de apertura debe ser un número válido.", Alert.AlertType.ERROR);
            }
        });

        layout.getChildren().addAll(
            lblTitulo, 
            new Label("Número de Cuenta:"), txtRegNumero,
            new Label("Titular de la Cuenta:"), txtRegTitular,
            new Label("Saldo Inicial:"), txtRegSaldo,
            btnRegistrar
        );
        return layout;
    }

    /**
     * PESTAÑA 2: Interfaz para realizar Depósitos y Retiros financieros
     */
    private VBox crearPanelMovimientos() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));

        Label lblTitulo = new Label("Módulo de Transacciones Financieras");
        lblTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        txtMovNumero = new TextField();
        txtMovNumero.setPromptText("Ingrese número de cuenta a buscar");
        btnBuscar = new Button("Buscar Cuenta");

        lblMovInfoCuenta = new Label("Estado: Ninguna cuenta seleccionada.");
        lblMovInfoCuenta.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 10; -fx-font-family: monospace;");
        lblMovInfoCuenta.setMaxWidth(Double.MAX_VALUE);

        txtMovMonto = new TextField();
        txtMovMonto.setPromptText("Monto de la operación ($)");
        txtMovMonto.setDisable(true); // Bloqueado hasta que busque una cuenta válida

        btnDeposito = new Button("Efectuar Depósito");
        btnDeposito.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white;");
        btnDeposito.setDisable(true);

        btnRetiro = new Button("Efectuar Retiro");
        btnRetiro.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        btnRetiro.setDisable(true);

        // HBox para alinear los botones transaccionales lado a lado
        HBox panelBotones = new HBox(10, btnDeposito, btnRetiro);

        // Evento Buscar
        btnBuscar.setOnAction(e -> {
            String numero = txtMovNumero.getText().trim();
            CuentaBancaria cuenta = controlador.buscarCuenta(numero);
            if (cuenta != null) {
                lblMovInfoCuenta.setText("TITULAR: " + cuenta.getTitular() + "\nSALDO ACTUAL: $" + cuenta.getSaldo());
                txtMovMonto.setDisable(false);
                btnDeposito.setDisable(false);
                btnRetiro.setDisable(false);
            } else {
                lblMovInfoCuenta.setText("ERROR: La cuenta [" + numero + "] no existe.");
                txtMovMonto.setDisable(true);
                btnDeposito.setDisable(true);
                btnRetiro.setDisable(true);
            }
        });

        // Evento Depósito
        btnDeposito.setOnAction(e -> {
            String numero = txtMovNumero.getText().trim();
            try {
                double monto = Double.parseDouble(txtMovMonto.getText().trim());
                if (controlador.realizarDeposito(numero, monto)) {
                    mostrarAlerta("Transacción Exitosa", "Depósito procesado.", Alert.AlertType.INFORMATION);
                    txtMovMonto.clear();
                    // Refrescar etiquetas
                    CuentaBancaria cuenta = controlador.buscarCuenta(numero);
                    lblMovInfoCuenta.setText("TITULAR: " + cuenta.getTitular() + "\nSALDO ACTUAL: $" + cuenta.getSaldo());
                    actualizarAreaReporte();
                } else {
                    mostrarAlerta("Error", "Monto de depósito inválido.", Alert.AlertType.ERROR);
                }
            } catch (NumberFormatException ex) {
                mostrarAlerta("Error Numérico", "Ingrese un monto numérico válido.", Alert.AlertType.ERROR);
            }
        });

        // Evento Retiro
        btnRetiro.setOnAction(e -> {
            String numero = txtMovNumero.getText().trim();
            try {
                double monto = Double.parseDouble(txtMovMonto.getText().trim());
                if (controlador.realizarRetiro(numero, monto)) {
                    mostrarAlerta("Transacción Exitosa", "Retiro procesado de forma correcta.", Alert.AlertType.INFORMATION);
                    txtMovMonto.clear();
                    CuentaBancaria cuenta = controlador.buscarCuenta(numero);
                    lblMovInfoCuenta.setText("TITULAR: " + cuenta.getTitular() + "\nSALDO ACTUAL: $" + cuenta.getSaldo());
                    actualizarAreaReporte();
                } else {
                    mostrarAlerta("Fondos Insuficientes", "Operación rechazada: Fondos insuficientes o monto incorrecto.", Alert.AlertType.ERROR);
                }
            } catch (NumberFormatException ex) {
                mostrarAlerta("Error Numérico", "Ingrese un monto numérico válido.", Alert.AlertType.ERROR);
            }
        });

        layout.getChildren().addAll(
            lblTitulo,
            new Label("Buscar Número de Cuenta:"), new HBox(10, txtMovNumero, btnBuscar),
            lblMovInfoCuenta,
            new Label("Monto a Transaccionar ($):"), txtMovMonto,
            panelBotones
        );
        return layout;
    }

    /**
     * PESTAÑA 3: Visualizador en tiempo real de los registros del banco
     */
    private VBox crearPanelReporte() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));

        Label lblTitulo = new Label("Base de Datos Activa (Memoria / MiBanco.db)");
        lblTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        txtReporteCuentas = new TextArea();
        txtReporteCuentas.setEditable(false);
        txtReporteCuentas.setStyle("-fx-font-family: monospace;");

        btnRefrescar = new Button("Actualizar Vista");
        btnRefrescar.setOnAction(e -> actualizarAreaReporte());

        // Carga inicial de datos si es que ya existía el archivo .db al abrir
        actualizarAreaReporte();

        layout.getChildren().addAll(lblTitulo, txtReporteCuentas, btnRefrescar);
        return layout;
    }

    /**
     * Lee las cuentas desde el controlador y las escribe de forma bonita en el TextArea
     */
    private void actualizarAreaReporte() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-15s | %-25s | %-15s\n", "NUM. CUENTA", "TITULAR", "SALDO DISPONIBLE"));
        sb.append("-------------------------------------------------------------------\n");
        
        for (CuentaBancaria c : controlador.obtenerTodasLasCuentas()) {
            sb.append(String.format("%-15s | %-25s | $%-14.2f\n", c.getNumeroCuenta(), c.getTitular(), c.getSaldo()));
        }
        txtReporteCuentas.setText(sb.toString());
    }

    /**
     * Utilidad para desplegar mensajes de diálogo emergentes sencillos (Alerts)
     */
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}