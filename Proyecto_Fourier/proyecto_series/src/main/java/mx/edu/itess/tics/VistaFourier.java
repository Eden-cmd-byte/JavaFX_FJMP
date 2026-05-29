package mx.edu.itess.tics;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField; // <- Cambiado Slider por TextField
import javafx.scene.layout.VBox;

public class VistaFourier extends VistaSerieBase {

    public VistaFourier() {
        super("Módulo: Series de Fourier");
    }

    @Override
    protected void agregarControlesEspecificos(VBox layout, LineChart<Number, Number> chart) {
        Label lblInfo = new Label("Visualizador de Ondas (Fourier)");
        lblInfo.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        ComboBox<String> selectorOnda = new ComboBox<>();
        selectorOnda.getItems().addAll("Onda Cuadrada");
        selectorOnda.setValue("Onda Cuadrada");
        selectorOnda.setStyle("-fx-padding: 5;");

        // NUEVO: Reemplazo de la línea por cuadro de texto numérico
        Label lblArmonicos = new Label("Número de armónicos (N):");
        TextField txtArmonicos = new TextField("10"); // Valor por defecto
        txtArmonicos.setMaxWidth(80);
        txtArmonicos.setStyle("-fx-padding: 6;");

        Button btnCalcular = new Button("Calcular Fourier");
        btnCalcular.setStyle("-fx-padding: 8 15;");
        
        btnCalcular.setOnAction(e -> {
            try {
                // Leemos el número ingresado a mano
                int terminos = Integer.parseInt(txtArmonicos.getText().trim());
                chart.getData().clear(); 
                chart.getData().add(calcularSerieFourierExacta(terminos)); 
            } catch (NumberFormatException ex) {
                txtArmonicos.setText("¡Error!");
            }
        });

        layout.getChildren().addAll(lblInfo, selectorOnda, lblArmonicos, txtArmonicos, btnCalcular, chart);
    }

    /**
     * Calcula la Serie de Fourier usando la fórmula analítica exacta de la hoja.
     * f(t) = (4/pi) * SUMATORIA( sin(n*t) / n ) solo para n impares.
     */
    public XYChart.Series<Number, Number> calcularSerieFourierExacta(int numTerminos) {
        XYChart.Series<Number, Number> serieGrafica = new XYChart.Series<>();
        serieGrafica.setName("Onda Cuadrada Exacta (" + numTerminos + " armónicos)");

        // Graficamos de -PI a PI para cubrir el periodo completo de la imagen
        for (double t = -Math.PI; t <= Math.PI; t += 0.05) {
            double fourierY = 0.0;

            // Sumatoria desde n = 1 hasta el número de armónicos pedido
            for (int n = 1; n <= numTerminos; n++) {
                // Según la hoja: si 'n' es impar, se calcula; si es par, vale 0
                if (n % 2 != 0) { 
                    double bn = 4.0 / (n * Math.PI); // Coeficiente bn de la imagen
                    fourierY += bn * Math.sin(n * t); // bn * sen(nwt), donde w=1
                }
            }

            // Guardamos el punto coordenado para la línea de la gráfica
            serieGrafica.getData().add(new XYChart.Data<>(t, fourierY));
        }

        return serieGrafica;
    }
}