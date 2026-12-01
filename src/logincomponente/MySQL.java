package logincomponente;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a la base de datos MySQL: conexión y validación de usuarios.
 *
 * <p>Usa los parámetros de una {@link Configuracion}. La validación se hace
 * con una consulta preparada, así que los datos introducidos por el usuario
 * no pueden alterar la consulta.</p>
 *
 * @author Daniel Clavijo
 * @version 1.0
 */
public class MySQL {

    private final Configuracion config;

    /**
     * Crea el acceso a la base de datos.
     *
     * @param config parámetros de conexión que se usarán
     */
    public MySQL(Configuracion config) {
        if (config == null) {
            throw new IllegalArgumentException("La configuración no puede ser null.");
        }
        this.config = config;
    }

    /**
     * Abre una conexión nueva con el servidor configurado.
     * Quien la llama debe cerrarla.
     *
     * @return conexión abierta
     * @throws SQLException si no se puede conectar
     */
    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                config.getUrl(), config.getUsuarioBd(), config.getPasswordBd());
    }

    /**
     * Comprueba que se puede conectar con el servidor y la base de datos.
     *
     * @return {@code true} si la conexión es válida
     * @throws SQLException si no se puede conectar
     */
    public boolean comprobarConexion() throws SQLException {
        try (Connection conexion = conectar()) {
            return conexion.isValid(3);
        }
    }

    /**
     * Comprueba si existe en la tabla configurada un registro con ese usuario y contraseña.
     *
     * @param usuario nombre de usuario introducido
     * @param password contraseña introducida
     * @return {@code true} si el usuario es válido; {@code false} si no existe
     *         o si algún dato está vacío
     * @throws SQLException si falla la conexión o la consulta
     */
    public boolean validarUsuario(String usuario, String password) throws SQLException {
        if (usuario == null || usuario.isBlank() || password == null || password.isEmpty()) {
            return false;
        }
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(consultaValidacion())) {
            sentencia.setString(1, usuario.trim());
            sentencia.setString(2, password);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    /**
     * Consulta SQL usada para validar usuarios, con la tabla y los campos configurados.
     *
     * @return consulta con dos parámetros: usuario y contraseña
     */
    String consultaValidacion() {
        return "SELECT 1 FROM `" + config.getTabla() + "` WHERE `"
                + config.getCampoUsuario() + "` = ? AND `"
                + config.getCampoPassword() + "` = ? LIMIT 1";
    }
}
