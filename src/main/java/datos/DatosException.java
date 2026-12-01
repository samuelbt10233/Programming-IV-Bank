package datos;

/**
 * Error de acceso a datos. El mensaje es apto para mostrarse al usuario.
 */
public class DatosException extends RuntimeException {

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
