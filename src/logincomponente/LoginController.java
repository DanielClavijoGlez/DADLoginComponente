package logincomponente;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;

/**
 * Controlador de {@code Login.fxml}: gestiona el inicio de sesión y la
 * pestaña de configuración de la base de datos.
 * Uso interno del componente.
 *
 * @author Daniel Clavijo
 * @version 1.0
 */
public class LoginController {

    @FXML private TabPane tabs;
    @FXML private Tab tabConfiguracion;

    @FXML private TextField txtNombreLogin;
    @FXML private PasswordField txtPassword;

    @FXML private TextField txtHost;
    @FXML private TextField txtPuerto;
    @FXML private TextField txtBaseDatos;
    @FXML private TextField txtUsuarioBdd;
    @FXML private PasswordField txtPasswordBdd;
    @FXML private TextField txtTabla;
    @FXML private TextField txtCampoUsuario;
    @FXML private TextField txtCampoPassword;

    /** Rellena la pestaña Configuración y la selecciona si aún no hay archivo de configuración. */
    @FXML
    private void initialize() {
        Configuracion c = LoginComponente.configuracion;
        txtHost.setText(c.getHost());
        txtPuerto.setText(String.valueOf(c.getPuerto()));
        txtBaseDatos.setText(c.getBaseDatos());
        txtUsuarioBdd.setText(c.getUsuarioBd());
        txtPasswordBdd.setText(c.getPasswordBd());
        txtTabla.setText(c.getTabla());
        txtCampoUsuario.setText(c.getCampoUsuario());
        txtCampoPassword.setText(c.getCampoPassword());

        if (!Files.exists(LoginComponente.archivoConfiguracion)) {
            tabs.getSelectionModel().select(tabConfiguracion);
        }
    }

    /** Valida el usuario contra la base de datos y actualiza el estado del componente. */
    @FXML
    private void iniciarSesion() {
        String nombre = txtNombreLogin.getText().trim();
        String password = txtPassword.getText();

        if (nombre.isEmpty() || password.isEmpty()) {
            mostrarMensaje(Alert.AlertType.WARNING, "Campos incompletos",
                    "Introduce el nombre y la contraseña.");
            return;
        }

        try {
            if (new MySQL(LoginComponente.configuracion).validarUsuario(nombre, password)) {
                mostrarMensaje(Alert.AlertType.INFORMATION, "Acceso correcto",
                        "Has iniciado sesión correctamente.");
                LoginComponente.usuario.set(nombre);
                LoginComponente.isValidated.set(true);
            } else {
                txtPassword.clear();
                mostrarMensaje(Alert.AlertType.ERROR, "Acceso denegado",
                        "El nombre o la contraseña son incorrectos.");
            }
        } catch (SQLException e) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudo acceder a la base de datos. Revisa la pestaña Configuración.\n\n"
                    + e.getMessage());
        }
    }

    /** Comprueba la conexión con los datos introducidos y, si funciona, los guarda. */
    @FXML
    private void guardarConfiguracion() {
        Configuracion nueva = new Configuracion();
        try {
            nueva.setHost(txtHost.getText());
            nueva.setPuerto(Integer.parseInt(txtPuerto.getText().trim()));
            nueva.setBaseDatos(txtBaseDatos.getText());
            nueva.setUsuarioBd(txtUsuarioBdd.getText());
            nueva.setPasswordBd(txtPasswordBdd.getText());
            nueva.setTabla(txtTabla.getText());
            nueva.setCampoUsuario(txtCampoUsuario.getText());
            nueva.setCampoPassword(txtCampoPassword.getText());
        } catch (NumberFormatException e) {
            mostrarMensaje(Alert.AlertType.WARNING, "Datos no válidos", "El puerto debe ser un número.");
            return;
        } catch (IllegalArgumentException e) {
            mostrarMensaje(Alert.AlertType.WARNING, "Datos no válidos", e.getMessage());
            return;
        }

        try {
            new MySQL(nueva).comprobarConexion();
        } catch (SQLException e) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error de conexión",
                    "No se ha guardado la configuración.\n\n" + e.getMessage());
            return;
        }

        try {
            nueva.guardar(LoginComponente.archivoConfiguracion);
        } catch (IOException e) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error al guardar",
                    "La conexión funciona, pero no se pudo guardar el archivo: " + e.getMessage());
            return;
        }

        LoginComponente.configuracion = nueva;
        mostrarMensaje(Alert.AlertType.INFORMATION, "Conexión correcta",
                "Configuración guardada en " + LoginComponente.archivoConfiguracion.toAbsolutePath());
        tabs.getSelectionModel().selectFirst();
    }

    private void mostrarMensaje(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
