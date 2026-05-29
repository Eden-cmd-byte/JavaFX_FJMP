package mx.edu.itess.tics;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class VistaTaylor extends VistaSerieBase {

    public VistaTaylor() {
        super("Modulo: Series de Taylor y Maclaurin");
    }

    @Override
    protected void agregarControlesEspecificos(VBox layout, LineChart<Number, Number> chart) {
        Label lblInfo = new Label("Aproximación de Funciones (Taylor)");
        lblInfo.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        // Selector para las funciones requeridas en el examen
        ComboBox<String> selectorFuncion = new ComboBox<>();
        selectorFuncion.getItems().addAll("f(x) = e^x", "f(x) = ln(x)");
        selectorFuncion.setValue("f(x) = e^x");
        selectorFuncion.setStyle("-fx-padding: 5;");

        Label lblTerminos = new Label("Número de términos de la serie (n):");
        TextField txtTerminos = new TextField("5");
        txtTerminos.setMaxWidth(80);
        txtTerminos.setStyle("-fx-padding: 6;");

        Button btnCalcular = new Button("Calcular Taylor");
        btnCalcular.setStyle("-fx-padding: 8 15;");

        // Evento que procesa el texto numérico ingresado por el estudiante
        btnCalcular.setOnAction(e -> {
            try {
                int terminos = Integer.parseInt(txtTerminos.getText().trim());
                chart.getData().clear();
                chart.getData().add(calcularSerieTaylor(terminos));
            } catch (NumberFormatException ex) {
                txtTerminos.setText("¡Error!");
            }
        });

        // Agregamos los componentes al diseño común de la ventana
        layout.getChildren().addAll(lblInfo, selectorFuncion, lblTerminos, txtTerminos, btnCalcular, chart);
    }

    // ==========================================
    // LÓGICA MATEMÁTICA DEL POLINOMIO DE TAYLOR
    // ==========================================

    private double calcularFactorial(int n) {
        double resultado = 1.0;
        for (int i = 1; i <= n; i++) {
            resultado *= i;
        }
        return resultado;
    }

    public XYChart.Series<Number, Number> calcularSerieTaylor(int numTerminos) {
        XYChart.Series<Number, Number> serieGrafica = new XYChart.Series<>();
        serieGrafica.setName("Taylor (" + numTerminos + " términos)");

        for (double x = -3.0; x <= 3.0; x += 0.1) {
            double taylorY = 0.0;
            for (int n = 0; n < numTerminos; n++) {
                taylorY += Math.pow(x, n) / calcularFactorial(n);
            }
            serieGrafica.getData().add(new XYChart.Data<>(x, taylorY));
        }
        return serieGrafica;
    }
}