package ar.edu.utn.frsf.capitalhumano.exception;

/**
 * Excepcion de dominio utilizada para representar incumplimientos de reglas de negocio
 * y validaciones funcionales dentro de la capa de control de Capit@l Humano.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see RuntimeException
 */
public class NegocioException extends RuntimeException {

    /**
     * Construye una nueva excepcion de negocio con un mensaje descriptivo del error.
     *
     * @param mensaje descripcion detallada de la regla de negocio incumplida
     */
    public NegocioException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye una nueva excepcion de negocio con un mensaje descriptivo y su causa raiz.
     *
     * @param mensaje descripcion detallada de la regla de negocio incumplida
     * @param causa excepcion original que provoco el fallo
     */
    public NegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}