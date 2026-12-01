package logincomponente;

import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Tests de la clase Configuracion (no necesitan servidor MySQL). */
public class ConfiguracionTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    @Test
    public void valoresPorDefecto() {
        Configuracion c = new Configuracion();
        assertEquals("localhost", c.getHost());
        assertEquals(3306, c.getPuerto());
        assertEquals("employees", c.getBaseDatos());
        assertEquals("first_name", c.getCampoUsuario());
        assertEquals("last_name", c.getCampoPassword());
    }

    @Test
    public void urlContieneServidorPuertoYBaseDeDatos() {
        Configuracion c = new Configuracion();
        c.setHost("192.168.1.20");
        c.setPuerto(3307);
        c.setBaseDatos("empresa");
        assertTrue(c.getUrl().startsWith("jdbc:mysql://192.168.1.20:3307/empresa?"));
    }

    @Test
    public void guardarYCargarConservaLosValores() throws Exception {
        Path archivo = new File(carpeta.getRoot(), "test.properties").toPath();
        Configuracion original = new Configuracion();
        original.setHost("db.ejemplo.com");
        original.setPuerto(3310);
        original.setBaseDatos("tienda");
        original.setUsuarioBd("admin");
        original.setPasswordBd("Clave_123!");
        original.setTabla("clientes");
        original.setCampoUsuario("email");
        original.setCampoPassword("clave");
        original.guardar(archivo);

        Configuracion leida = Configuracion.cargar(archivo);
        assertEquals("db.ejemplo.com", leida.getHost());
        assertEquals(3310, leida.getPuerto());
        assertEquals("tienda", leida.getBaseDatos());
        assertEquals("admin", leida.getUsuarioBd());
        assertEquals("Clave_123!", leida.getPasswordBd());
        assertEquals("clientes", leida.getTabla());
        assertEquals("email", leida.getCampoUsuario());
        assertEquals("clave", leida.getCampoPassword());
    }

    @Test
    public void cargarArchivoInexistenteDevuelveValoresPorDefecto() throws Exception {
        Path archivo = new File(carpeta.getRoot(), "no_existe.properties").toPath();
        Configuracion c = Configuracion.cargar(archivo);
        assertEquals("localhost", c.getHost());
        assertEquals("employees", c.getTabla());
    }

    @Test(expected = IllegalArgumentException.class)
    public void tablaConInyeccionSqlSeRechaza() {
        new Configuracion().setTabla("employees; DROP TABLE employees");
    }

    @Test(expected = IllegalArgumentException.class)
    public void campoConComillaInvertidaSeRechaza() {
        new Configuracion().setCampoUsuario("first_name`");
    }

    @Test(expected = IllegalArgumentException.class)
    public void puertoFueraDeRangoSeRechaza() {
        new Configuracion().setPuerto(70000);
    }

    @Test(expected = IllegalArgumentException.class)
    public void servidorVacioSeRechaza() {
        new Configuracion().setHost(" ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void usuarioMysqlVacioSeRechaza() {
        new Configuracion().setUsuarioBd("");
    }
}
