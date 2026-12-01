package logincomponente;

import static org.junit.Assert.*;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.After;
import org.junit.Test;

/** Tests del acceso público al estado del login (no necesitan abrir ventanas). */
public class LoginComponenteTest {

    @After
    public void reiniciarEstado() {
        LoginComponente.isValidated.set(false);
        LoginComponente.usuario.set("");
    }

    @Test
    public void inicialmenteNoHayUsuarioValidado() {
        assertFalse(LoginComponente.isValidado());
        assertEquals("", LoginComponente.getUsuario());
    }

    @Test
    public void isValidadoReflejaLaPropiedad() {
        LoginComponente.usuario.set("Georgi");
        LoginComponente.isValidated.set(true);
        assertTrue(LoginComponente.isValidado());
        assertEquals("Georgi", LoginComponente.getUsuario());
    }

    @Test
    public void listenerRecibeElCambioDeEstado() {
        AtomicBoolean avisado = new AtomicBoolean(false);
        LoginComponente.isValidated.addListener((obs, antes, ahora) -> avisado.set(ahora));
        LoginComponente.isValidated.set(true);
        assertTrue(avisado.get());
    }
}
