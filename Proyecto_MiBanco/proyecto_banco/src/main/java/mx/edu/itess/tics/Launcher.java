package mx.edu.itess.tics;

public class Launcher {
    public static void main(String[] args) {
        // Este metodo llama al inicio de JavaFX de forma indirecta,
        // burlando la restriccion de modulos de la JVM.
        MainApp.main(args);
    }
}