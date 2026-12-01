package servicios;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ServContrasenasTest {

    @Test
    public void verificaLaClaveCorrecta() {
        ServContrasenas s = new ServContrasenas();
        String h = s.generarHash("clave-prueba");
        assertTrue(h.startsWith("pbkdf2$120000$"));
        assertTrue(s.verificar("clave-prueba", h));
    }

    @Test
    public void rechazaClaveErradaYFormatoInvalido() {
        ServContrasenas s = new ServContrasenas();
        String h = s.generarHash("clave-prueba");
        assertFalse(s.verificar("otra", h));
        assertFalse(s.verificar("clave-prueba", "texto-plano"));
        assertFalse(s.verificar("clave-prueba", null));
    }

    @Test
    public void cadaHashUsaSalDistinta() {
        ServContrasenas s = new ServContrasenas();
        assertNotEquals(s.generarHash("igual"), s.generarHash("igual"));
    }
}
