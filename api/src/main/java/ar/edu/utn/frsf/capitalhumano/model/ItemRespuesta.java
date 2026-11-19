package ar.edu.utn.frsf.capitalhumano.model;

/**
 * Representa cada una de las alternativas individuales que componen una
 * {@link OpcionRespuesta}, incluyendo su orden de presentacion y ponderacion.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see OpcionRespuesta
 */
public class ItemRespuesta {

    private int orden;
    private String descripcion;
    private double ponderacion;

    /**
     * Constructor por defecto de ItemRespuesta.
     */
    public ItemRespuesta() {
    }

    /**
     * Constructor parametrizado de ItemRespuesta.
     *
     * @param orden numero de orden consecutivo de visualizacion
     * @param descripcion texto visible de la alternativa
     * @param ponderacion puntaje asignado al seleccionar este item
     */
    public ItemRespuesta(int orden, String descripcion, double ponderacion) {
        this.orden = orden;
        this.descripcion = descripcion;
        this.ponderacion = ponderacion;
    }

    /**
     * Obtiene el orden de visualizacion del item.
     *
     * @return numero de orden
     */
    public int getOrden() {
        return orden;
    }

    /**
     * Establece el orden de visualizacion del item.
     *
     * @param orden numero de orden a asignar
     */
    public void setOrden(int orden) {
        this.orden = orden;
    }

    /**
     * Obtiene la descripcion textual del item.
     *
     * @return texto de la opcion de respuesta
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Establece la descripcion textual del item.
     *
     * @param descripcion texto a asignar
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la ponderacion asignada al item.
     *
     * @return valor numerico de la ponderacion
     */
    public double getPonderacion() {
        return ponderacion;
    }

    /**
     * Establece la ponderacion asignada al item.
     *
     * @param p nuevo valor de ponderacion
     */
    public void setPonderacion(double p) {
        this.ponderacion = p;
    }
}