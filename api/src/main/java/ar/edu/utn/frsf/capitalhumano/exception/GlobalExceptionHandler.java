package ar.edu.utn.frsf.capitalhumano.exception;

import ar.edu.utn.frsf.capitalhumano.dto.MensajeDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Manejador centralizado de excepciones REST que traduce las excepciones de negocio
 * y errores inesperados en respuestas {@link MensajeDTO} estandarizadas para el frontend.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see NegocioException
 * @see MensajeDTO
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Constructor por defecto del manejador global de excepciones.
     */
    public GlobalExceptionHandler() {
    }

    /**
     * Captura los pedidos sin autorizacion (por ejemplo, sin el token de sesion del candidato)
     * y retorna HTTP 401 (Unauthorized).
     *
     * @param ex excepcion de acceso denegado
     * @return respuesta HTTP 401 con el detalle del error en {@link MensajeDTO}
     */
    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<MensajeDTO> manejarAccesoDenegado(AccesoDenegadoException ex) {
        MensajeDTO error = new MensajeDTO(HttpStatus.UNAUTHORIZED.value(), false, ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * Captura incumplimientos de reglas de negocio y retorna HTTP 400 (Bad Request)
     * con el mensaje descriptivo para mostrar al usuario.
     *
     * @param ex excepcion de negocio lanzada por la capa de control
     * @return respuesta HTTP 400 con el detalle del error en {@link MensajeDTO}
     */
    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<MensajeDTO> manejarNegocioException(NegocioException ex) {
        MensajeDTO error = new MensajeDTO(HttpStatus.BAD_REQUEST.value(), false, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Captura cualquier error tecnico no controlado y retorna HTTP 500 (Internal Server Error).
     *
     * @param ex excepcion generica producida durante la ejecucion
     * @return respuesta HTTP 500 con mensaje informativo en {@link MensajeDTO}
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<MensajeDTO> manejarErrorGeneral(Exception ex) {
        MensajeDTO error = new MensajeDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                false,
                "Ocurrio un error interno en el servidor: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}