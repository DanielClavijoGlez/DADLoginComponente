/*
 * Ejemplo de integración de LoginComponente en una aplicación JavaFX.
 * Muestra el login y, cuando el usuario se valida, abre la ventana principal.
 *
 * Compilar (desde la carpeta raíz del repositorio):
 *   javac --module-path $FX --add-modules javafx.controls,javafx.fxml \
 *         -cp logincomponente.jar -sourcepath ejemplo -d ejemplo ejemplo/EjemploApp.java
 *
 * Ejecutar:
 *   java --module-path $FX --add-modules javafx.controls,javafx.fxml \
 *        -cp logincomponente.jar:lib/mysql-connector-j-9.4.0.jar:ejemplo EjemploApp
 *
 * $FX es la carpeta lib del JavaFX SDK. En Windows, separar el classpath con ';'.
 */

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import logincomponente.LoginComponente;

public class EjemploApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // 1. Reaccionar al login correcto
        LoginComponente.isValidated.addListener((obs, antes, validado) -> {
            if (validado) {
                abrirVentanaPrincipal(stage);
                LoginComponente.login_stage.close();
            }
        });

        // 2. Mostrar la ventana de login
        new LoginComponente().login();
    }

    private void abrirVentanaPrincipal(Stage stage) {
        Label bienvenida = new Label("Bienvenido, " + LoginComponente.getUsuario());
        stage.setScene(new Scene(new StackPane(bienvenida), 320, 180));
        stage.setTitle("Mi aplicación");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
