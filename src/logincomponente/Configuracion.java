package logincomponente;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Parámetros de acceso a la base de datos MySQL usados por el componente.
 *
 * <p>Se guardan en un archivo de propiedades ({@value #ARCHIVO_POR_DEFECTO}
 * por defecto), de modo que el componente puede apuntar a cualquier servidor,
 * base de datos y tabla sin modificar el código fuente.</p>
 *
 * <p>Los nombres de base de datos, tabla y campos se validan para evitar
 * inyección SQL, ya que no pueden pasarse como parámetros de una consulta
 * preparada.</p>
 *
 * @author Daniel Clavijo
 * @version 1.0
 */
public class Configuracion {

    /** Nombre del archivo de configuración usado si no se indica otro. */
    public static final String ARCHIVO_POR_DEFECTO = "logincomponente.properties";

    private static final String IDENTIFICADOR = "[A-Za-z_][A-Za-z0-9_$]*";
    private static final String HOST = "[A-Za-z0-9._\\-]+";

    private String host = "localhost";
    private int puerto = 3306;
    private String baseDatos = "employees";
    private String usuarioBd = "root";
    private String passwordBd = "";
    private String tabla = "employees";
    private String campoUsuario = "first_name";
    private String campoPassword = "last_name";

    /** Crea una configuración con los valores por defecto (servidor local, base de datos employees). */
    public Configuracion() {
    }

    /**
     * Lee la configuración de un archivo de propiedades.
     * Las claves que falten toman su valor por defecto.
     *
     * @param archivo ruta del archivo
     * @return la configuración leída, o la configuración por defecto si el archivo no existe
     * @throws IOException si el archivo existe pero no se puede leer
     * @throws IllegalArgumentException si algún valor no es válido
     */
    public static Configuracion cargar(Path archivo) throws IOException {
        Configuracion c = new Configuracion();
        if (archivo == null || !Files.exists(archivo)) {
            return c;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(archivo)) {
            p.load(in);
        }
        c.setHost(p.getProperty("host", c.host));
        c.setPuerto(Integer.parseInt(p.getProperty("puerto", String.valueOf(c.puerto)).trim()));
        c.setBaseDatos(p.getProperty("baseDatos", c.baseDatos));
        c.setUsuarioBd(p.getProperty("usuarioBd", c.usuarioBd));
        c.setPasswordBd(p.getProperty("passwordBd", c.passwordBd));
        c.setTabla(p.getProperty("tabla", c.tabla));
        c.setCampoUsuario(p.getProperty("campoUsuario", c.campoUsuario));
        c.setCampoPassword(p.getProperty("campoPassword", c.campoPassword));
        return c;
    }

    /**
     * Guarda la configuración en un archivo de propiedades (lo crea o lo sobrescribe).
     *
     * @param archivo ruta del archivo
     * @throws IOException si no se puede escribir
     */
    public void guardar(Path archivo) throws IOException {
        Properties p = new Properties();
        p.setProperty("host", host);
        p.setProperty("puerto", String.valueOf(puerto));
        p.setProperty("baseDatos", baseDatos);
        p.setProperty("usuarioBd", usuarioBd);
        p.setProperty("passwordBd", passwordBd);
        p.setProperty("tabla", tabla);
        p.setProperty("campoUsuario", campoUsuario);
        p.setProperty("campoPassword", campoPassword);
        try (OutputStream out = Files.newOutputStream(archivo)) {
            p.store(out, "Configuracion de LoginComponente");
        }
    }

    /**
     * Devuelve la URL JDBC de conexión al servidor y la base de datos configurados.
     *
     * @return URL con el formato {@code jdbc:mysql://host:puerto/baseDatos?...}
     */
    public String getUrl() {
        return "jdbc:mysql://" + host + ":" + puerto + "/" + baseDatos
                + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    }

    private static String comprobarIdentificador(String valor, String nombre) {
        if (valor == null || !valor.trim().matches(IDENTIFICADOR)) {
            throw new IllegalArgumentException("Nombre de " + nombre + " no válido: " + valor);
        }
        return valor.trim();
    }

    public String getHost() { return host; }

    /**
     * Cambia el valor de host.
     *
     * @param host nombre o IP del servidor MySQL (letras, números, puntos y guiones)
     */
    public void setHost(String host) {
        if (host == null || !host.trim().matches(HOST)) {
            throw new IllegalArgumentException("Servidor no válido: " + host);
        }
        this.host = host.trim();
    }

    public int getPuerto() { return puerto; }

    /**
     * Cambia el valor de puerto.
     *
     * @param puerto puerto del servidor, entre 1 y 65535
     */
    public void setPuerto(int puerto) {
        if (puerto < 1 || puerto > 65535) {
            throw new IllegalArgumentException("Puerto no válido: " + puerto);
        }
        this.puerto = puerto;
    }

    public String getBaseDatos() { return baseDatos; }

    public void setBaseDatos(String baseDatos) {
        this.baseDatos = comprobarIdentificador(baseDatos, "base de datos");
    }

    public String getUsuarioBd() { return usuarioBd; }

    /**
     * Cambia el valor de usuarioBd.
     *
     * @param usuarioBd usuario de MySQL con permiso de lectura sobre la tabla
     */
    public void setUsuarioBd(String usuarioBd) {
        if (usuarioBd == null || usuarioBd.isBlank()) {
            throw new IllegalArgumentException("El usuario de MySQL no puede estar vacío.");
        }
        this.usuarioBd = usuarioBd.trim();
    }

    public String getPasswordBd() { return passwordBd; }

    public void setPasswordBd(String passwordBd) {
        this.passwordBd = passwordBd == null ? "" : passwordBd;
    }

    public String getTabla() { return tabla; }

    /**
     * Cambia el valor de tabla.
     *
     * @param tabla tabla que contiene los usuarios de la aplicación
     */
    public void setTabla(String tabla) {
        this.tabla = comprobarIdentificador(tabla, "tabla");
    }

    public String getCampoUsuario() { return campoUsuario; }

    /**
     * Cambia el valor de campoUsuario.
     *
     * @param campoUsuario columna de la tabla con el nombre de usuario
     */
    public void setCampoUsuario(String campoUsuario) {
        this.campoUsuario = comprobarIdentificador(campoUsuario, "campo de usuario");
    }

    public String getCampoPassword() { return campoPassword; }

    /**
     * Cambia el valor de campoPassword.
     *
     * @param campoPassword columna de la tabla con la contraseña
     */
    public void setCampoPassword(String campoPassword) {
        this.campoPassword = comprobarIdentificador(campoPassword, "campo de contraseña");
    }
}
