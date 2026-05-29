package mx.edu.itess.tics;

import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Clase base abstracta utilizando el pilar de HERENCIA
public abstract class VistaSerieBase {
    protected Stage stage;
    protected String titulo;

    public VistaSerieBase(String titulo) {
        this.titulo = titulo;
        this.stage = new Stage();
    }

    // Método común encargado de estructurar y desplegar cualquier ventana secundaria
    public void mostrar() {
        stage.setTitle(titulo);

        // Configuración estándar de los ejes cartesianos para las funciones matemáticas
        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Gráfica de la Aproximación");
        lineChart.setCreateSymbols(false); // Elimina los círculos en cada punto de la línea

        // Botón estándar para regresar al menú anterior
        Button btnVolver = new Button("Volver al Menú");
        btnVolver.setStyle("-fx-padding: 8 15;");
        btnVolver.setOnAction(e -> stage.close());

        VBox layout = new VBox(15);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: #ffffff;");
        
        // POLIMORFISMO: Se delega a las subclases el añadir sus controles específicos
        agregarControlesEspecificos(layout, lineChart);
        
        layout.getChildren().add(btnVolver);

        Scene scene = new Scene(layout, 850, 650);
        stage.setScene(scene);
        stage.show();
    }

    // Método abstracto obligatorio que implementará cada ventana de forma única
    protected abstract void agregarControlesEspecificos(VBox layout, LineChart<Number, Number> chart);
}