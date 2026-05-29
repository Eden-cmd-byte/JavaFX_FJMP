package mx.edu.itess.tics;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Sistema de Cálculo Integral - ITESS");

        // Título del menú principal
        Label lblTitulo = new Label("Menú Principal - Aplicaciones de Series");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Botón 1: Serie de Fourier con un emoji simulando el icono requerido
        Button btnFourier = new Button("📊 Serie Fourier");
        btnFourier.setStyle("-fx-font-size: 14px; -fx-padding: 15 25; -fx-cursor: hand;");
        btnFourier.setOnAction(e -> {
            VistaFourier fourierWindow = new VistaFourier();
            fourierWindow.mostrar();
        });

        // Botón 2: Series de Taylor/Maclaurin
        Button btnSeries = new Button("📈 Series (Taylor)");
        btnSeries.setStyle("-fx-font-size: 14px; -fx-padding: 15 25; -fx-cursor: hand;");
        btnSeries.setOnAction(e -> {
            VistaTaylor taylorWindow = new VistaTaylor();
            taylorWindow.mostrar();
        });

        // Distribución horizontal para los botones del menú
        HBox contenedorBotones = new HBox(25, btnFourier, btnSeries);
        contenedorBotones.setAlignment(Pos.CENTER);

        // Contenedor principal de la vista
        VBox root = new VBox(35, lblTitulo, contenedorBotones);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 40; -fx-background-color: #f8f9fa;");

        Scene scene = new Scene(root, 550, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}