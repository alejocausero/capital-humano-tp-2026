package ar.edu.utn.frsf.capitalhumano.exception;

/**
 * Excepcion que indica que quien hace el pedido no esta autorizado para acceder al recurso,
 * por ejemplo un pedido sobre un cuestionario sin el token de sesion del candidato que se
 * autentico (CU026). El {@link GlobalExceptionHandler} la traduce a HTTP 401.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see NegocioException
 */
public class AccesoDenegadoException extends NegocioException {

    /**
     * Construye la excepcion con el mensaje que se muestra al usuario.
     *
     * @param mensaje descripcion del motivo por el que se deniega el acceso
     */
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
