package ar.edu.utn.frsf.capitalhumano.dto;

import java.time.LocalDateTime;

/**
 * Objeto de transferencia de datos estandarizado para respuestas informativas,
 * confirmaciones de operacion y mensajes de error de la API REST.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 */
public class MensajeDTO {

    private String timestamp;
    private int estado;
    private boolean valido;
    private String mensaje;

    /**
     * Constructor por defecto de MensajeDTO.
     */
    public MensajeDTO() {
        this.timestamp = LocalDateTime.now().toString();
    }

    /**
     * Constructor parametrizado para respuestas de confirmacion o validacion.
     *
     * @param estado codigo de estado HTTP
     * @param valido indicador de exito o validez de la operacion
     * @param mensaje descripcion legible para el usuario
     */
    public MensajeDTO(int estado, boolean valido, String mensaje) {
        this.timestamp = LocalDateTime.now().toString();
        this.estado = estado;
        this.valido = valido;
        this.mensaje = mensaje;
    }

    /**
     * Obtiene la marca temporal de la respuesta.
     *
     * @return fecha y hora en formato ISO
     */
    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Establece la marca temporal de la respuesta.
     *
     * @param timestamp fecha y hora en formato ISO
     */
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Obtiene el codigo de estado HTTP asociado.
     *
     * @return codigo numerico HTTP
     */
    public int getEstado() {
        return estado;
    }

    /**
     * Establece el codigo de estado HTTP asociado.
     *
     * @param estado codigo numerico HTTP
     */
    public void setEstado(int estado) {
        this.estado = estado;
    }

    /**
     * Indica si la operacion o validacion resulto exitosa.
     *
     * @return {@code true} si fue exitosa; {@code false} en caso contrario
     */
    public boolean isValido() {
        return valido;
    }

    /**
     * Establece el indicador de exito o validez.
     *
     * @param valido indicador booleano
     */
    public void setValido(boolean valido) {
        this.valido = valido;
    }

    /**
     * Obtiene el mensaje descriptivo de la respuesta.
     *
     * @return texto del mensaje
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Establece el mensaje descriptivo de la respuesta.
     *
     * @param mensaje texto del mensaje
     */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}