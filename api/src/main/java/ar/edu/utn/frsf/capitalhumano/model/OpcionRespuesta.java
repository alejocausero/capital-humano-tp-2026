package ar.edu.utn.frsf.capitalhumano.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa una plantilla o conjunto de opciones de respuesta configurables
 * (por ejemplo, Verdadero/Falso o Escala Likert) compuesta por multiples {@link ItemRespuesta}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see ItemRespuesta
 * @see Pregunta
 */
public class OpcionRespuesta {

    private int idOpcion;
    private String nombre;
    private String descripcion;
    private List<ItemRespuesta> items;

    /**
     * Constructor por defecto que inicializa la lista de items vacia.
     */
    public OpcionRespuesta() {
        this.items = new ArrayList<>();
    }

    /**
     * Constructor parametrizado de OpcionRespuesta.
     *
     * @param idOpcion identificador unico de la opcion de respuesta
     * @param nombre nombre identificatorio de la plantilla
     * @param items lista ordenada de {@link ItemRespuesta} que la componen
     */
    public OpcionRespuesta(int idOpcion, String nombre, List<ItemRespuesta> items) {
        this.idOpcion = idOpcion;
        this.nombre = nombre;
        this.items = items != null ? items : new ArrayList<>();
    }

    /**
     * Obtiene el identificador unico de la opcion de respuesta.
     *
     * @return identificador numerico
     */
    public int getIdOpcion() {
        return idOpcion;
    }

    /**
     * Establece el identificador unico de la opcion de respuesta.
     *
     * @param idOpcion identificador numerico a asignar
     */
    public void setIdOpcion(int idOpcion) {
        this.idOpcion = idOpcion;
    }

    /**
     * Obtiene el nombre de la opcion de respuesta.
     *
     * @return nombre de la opcion de respuesta
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre de la opcion de respuesta.
     *
     * @param nombre nuevo nombre a asignar
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene la descripcion general de la opcion de respuesta.
     *
     * @return descripcion de la plantilla
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Establece la descripcion general de la opcion de respuesta.
     *
     * @param descripcion descripcion a asignar
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la lista de items que conforman la opcion de respuesta.
     *
     * @return lista de {@link ItemRespuesta}
     */
    public List<ItemRespuesta> getItems() {
        return items;
    }

    /**
     * Establece la lista de items que conforman la opcion de respuesta.
     *
     * @param items lista de {@link ItemRespuesta} a asignar
     */
    public void setItems(List<ItemRespuesta> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
}