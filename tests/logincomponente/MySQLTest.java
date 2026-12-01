package logincomponente;

import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

import java.nio.file.Paths;
import org.junit.Test;

/**
 * Tests de la clase MySQL.
 *
 * <p>Los dos últimos necesitan un servidor MySQL con la base de datos de ejemplo
 * employees. Usan el archivo logincomponente.properties del directorio desde el
 * que se lanzan los tests; si no hay conexión, se omiten (no fallan).</p>
 */
public class MySQLTest {

    @Test
    public void consultaUsaTablaYCamposConfigurados() {
        Configuracion c = new Configuracion();
        c.setTabla("clientes");
        c.setCampoUsuario("email");
        c.setCampoPassword("clave");
        assertEquals("SELECT 1 FROM `clientes` WHERE `email` = ? AND `clave` = ? LIMIT 1",
                new MySQL(c).consultaValidacion());
    }

    @Test
    public void datosVaciosNoSeValidanNiSeConectan() throws Exception {
        // Servidor inexistente: si intentara conectar, lanzaría SQLException
        Configuracion c = new Configuracion();
        c.setHost("servidor.inexistente");
        MySQL mysql = new MySQL(c);
        assertFalse(mysql.validarUsuario("", "clave"));
        assertFalse(mysql.validarUsuario("Georgi", ""));
        assertFalse(mysql.validarUsuario(null, null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void configuracionNullSeRechaza() {
        new MySQL(null);
    }

    @Test
    public void usuarioExistenteSeValida() throws Exception {
        MySQL mysql = conexionDisponible();
        assertTrue(mysql.validarUsuario("Georgi", "Facello"));
    }

    @Test
    public void usuarioInexistenteNoSeValida() throws Exception {
        MySQL mysql = conexionDisponible();
        assertFalse(mysql.validarUsuario("Georg", "Facell"));
    }

    /** Devuelve un MySQL conectable o marca el test como omitido. */
    private MySQL conexionDisponible() throws Exception {
        MySQL mysql = new MySQL(Configuracion.cargar(Paths.get(Configuracion.ARCHIVO_POR_DEFECTO)));
        boolean conecta;
        try {
            conecta = mysql.comprobarConexion();
        } catch (Exception e) {
            conecta = false;
        }
        assumeTrue(conecta);
        return mysql;
    }
}
