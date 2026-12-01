package logincomponente;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal del componente: muestra una ventana de login JavaFX que
 * valida usuarios contra una tabla de una base de datos MySQL local o remota.
 *
 * <p>La ventana tiene dos pestañas:</p>
 * <ul>
 *   <li><b>Iniciar sesión</b>: el usuario introduce su nombre y contraseña.</li>
 *   <li><b>Configuración</b>: servidor, puerto, base de datos, credenciales de
 *       MySQL, tabla y campos de usuario y contraseña. Se guardan en un archivo
 *       de propiedades y se reutilizan en las siguientes ejecuciones.</li>
 * </ul>
 *
 * <p>La aplicación que integra el componente conoce el resultado del login
 * mediante la propiedad observable {@link #isValidated} o el método
 * {@link #isValidado()}.</p>
 *
 * <p>Ejemplo de uso desde el método {@code start} de una aplicación JavaFX:</p>
 * <pre>{@code
 * LoginComponente.isValidated.addListener((obs, antes, ahora) -> {
 *     if (ahora) {
 *         LoginComponente.login_stage.close();
 *         // abrir la ventana principal de la aplicación
 *     }
 * });
 * new LoginComponente().login();
 * }</pre>
 *
 * <p>Todos los métodos deben llamarse desde el hilo de JavaFX.</p>
 *
 * @author Daniel Clavijo
 * @version 1.0
 */
public class LoginComponente {

    /** Ventana del login. Es {@code null} hasta la primera llamada a {@link #login()}. */
    public static Stage login_stage;

    /**
     * Estado del login: pasa a {@code true} cuando el usuario se valida correctamente.
     * Se puede observar con {@code addListener} para reaccionar al login.
     * Vuelve a {@code false} cada vez que se llama a {@link #login()}.
     */
    public static final BooleanProperty isValidated = new SimpleBooleanProperty(false);

    /** Nombre del usuario validado; cadena vacía mientras no haya login correcto. */
    public static final StringProperty usuario = new SimpleStringProperty("");

    /** Archivo del que se lee y en el que se guarda la configuración actual. */
    static Path archivoConfiguracion = Paths.get(Configuracion.ARCHIVO_POR_DEFECTO);

    /** Configuración de base de datos en uso. */
    static Configuracion configuracion = new Configuracion();

    /** Crea el componente. La ventana no se muestra hasta llamar a {@link #login()}. */
    public LoginComponente() {
    }

    /**
     * Muestra la ventana de login usando el archivo de configuración por defecto
     * ({@value Configuracion#ARCHIVO_POR_DEFECTO}) del directorio de trabajo.
     * Si el archivo no existe, se abre directamente la pestaña Configuración.
     *
     * @throws IOException si no se puede cargar la interfaz o leer la configuración
     */
    public void login() throws IOException {
        login(Paths.get(Configuracion.ARCHIVO_POR_DEFECTO));
    }

    /**
     * Muestra la ventana de login usando el archivo de configuración indicado.
     * Si el archivo no existe, se abre directamente la pestaña Configuración
     * y el archivo se crea al guardar.
     *
     * @param archivo ruta del archivo de configuración
     * @throws IOException si no se puede cargar la interfaz o leer la configuración
     * @throws IllegalArgumentException si el archivo contiene valores no válidos
     */
    public void login(Path archivo) throws IOException {
        archivoConfiguracion = archivo;
        configuracion = Configuracion.cargar(archivo);
        isValidated.set(false);
        usuario.set("");

        Parent root = FXMLLoader.load(
                LoginComponente.class.getResource("/logincomponente/Login.fxml"));

        if (login_stage == null) {
            login_stage = new Stage();
        }
        login_stage.setTitle("Login");
        login_stage.setScene(new Scene(root));
        login_stage.setResizable(false);
        login_stage.show();
    }

    /**
     * Indica si el último login ha sido correcto.
     *
     * @return {@code true} si el usuario está validado
     */
    public static boolean isValidado() {
        return isValidated.get();
    }

    /**
     * Devuelve el nombre del usuario validado.
     *
     * @return nombre de usuario, o cadena vacía si no hay login correcto
     */
    public static String getUsuario() {
        return usuario.get();
    }
}
