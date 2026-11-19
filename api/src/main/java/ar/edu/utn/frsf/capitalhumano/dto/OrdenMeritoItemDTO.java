package ar.edu.utn.frsf.capitalhumano.dto;

/**
 * Representa cada fila o candidato incluido dentro del reporte de Orden de Merito (CU028),
 * conteniendo datos personales, estado, puntaje obtenido (si corresponde) y auditoria de accesos.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see OrdenMeritoDTO
 */
public class OrdenMeritoItemDTO {

    private Integer posicion;
    private int nroCandidato;
    private String tipoDocumento;
    private String nroDocumento;
    private String apellido;
    private String nombre;
    private String estado;
    private Double puntajeTotal;
    private String fechaInicio;
    private String fechaFin;
    private String ultimoIngreso;
    private int cantidadAccesos;

    /**
     * Constructor por defecto de OrdenMeritoItemDTO.
     */
    public OrdenMeritoItemDTO() {
    }

    /**
     * Obtiene la posicion en el ranking (solo aplicable a candidatos aprobados).
     *
     * @return posicion ordinal o {@code null} si no aplica
     */
    public Integer getPosicion() {
        return posicion;
    }

    /**
     * Establece la posicion en el ranking.
     *
     * @param posicion posicion ordinal
     */
    public void setPosicion(Integer posicion) {
        this.posicion = posicion;
    }

    /**
     * Obtiene el numero identificador del candidato.
     *
     * @return numero de candidato
     */
    public int getNroCandidato() {
        return nroCandidato;
    }

    /**
     * Establece el numero identificador del candidato.
     *
     * @param nroCandidato numero de candidato
     */
    public void setNroCandidato(int nroCandidato) {
        this.nroCandidato = nroCandidato;
    }

    /**
     * Obtiene el tipo de documento del candidato.
     *
     * @return tipo de documento
     */
    public String getTipoDocumento() {
        return tipoDocumento;
    }

    /**
     * Establece el tipo de documento del candidato.
     *
     * @param tipoDocumento tipo de documento
     */
    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    /**
     * Obtiene el numero de documento del candidato.
     *
     * @return numero de documento
     */
    public String getNroDocumento() {
        return nroDocumento;
    }

    /**
     * Establece el numero de documento del candidato.
     *
     * @param nroDocumento numero de documento
     */
    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    /**
     * Obtiene el apellido del candidato.
     *
     * @return apellido del candidato
     */
    public String getApellido() {
        return apellido;
    }

    /**
     * Establece el apellido del candidato.
     *
     * @param apellido apellido del candidato
     */
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    /**
     * Obtiene el nombre del candidato.
     *
     * @return nombre del candidato
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre del candidato.
     *
     * @param nombre nombre del candidato
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el estado del cuestionario del candidato.
     *
     * @return estado del cuestionario
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece el estado del cuestionario del candidato.
     *
     * @param estado estado del cuestionario
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Obtiene el puntaje total obtenido (solo visible si el cuestionario esta Completo).
     *
     * @return puntaje obtenido o {@code null} si el cuestionario no esta completo
     */
    public Double getPuntajeTotal() {
        return puntajeTotal;
    }

    /**
     * Establece el puntaje total obtenido.
     *
     * @param puntajeTotal puntaje obtenido
     */
    public void setPuntajeTotal(Double puntajeTotal) {
        this.puntajeTotal = puntajeTotal;
    }

    /**
     * Obtiene la fecha y hora de inicio del cuestionario.
     *
     * @return fecha y hora de inicio formateada
     */
    public String getFechaInicio() {
        return fechaInicio;
    }

    /**
     * Establece la fecha y hora de inicio del cuestionario.
     *
     * @param fechaInicio fecha y hora de inicio
     */
    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /**
     * Obtiene la fecha y hora de finalizacion del cuestionario.
     *
     * @return fecha y hora de finalizacion formateada
     */
    public String getFechaFin() {
        return fechaFin;
    }

    /**
     * Establece la fecha y hora de finalizacion del cuestionario.
     *
     * @param fechaFin fecha y hora de finalizacion
     */
    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    /**
     * Obtiene la fecha y hora del ultimo ingreso registrado.
     *
     * @return fecha y hora de ultimo ingreso formateada
     */
    public String getUltimoIngreso() {
        return ultimoIngreso;
    }

    /**
     * Establece la fecha y hora del ultimo ingreso registrado.
     *
     * @param ultimoIngreso fecha y hora de ultimo ingreso
     */
    public void setUltimoIngreso(String ultimoIngreso) {
        this.ultimoIngreso = ultimoIngreso;
    }

    /**
     * Obtiene la cantidad de accesos realizados por el candidato.
     *
     * @return cantidad de accesos
     */
    public int getCantidadAccesos() {
        return cantidadAccesos;
    }

    /**
     * Establece la cantidad de accesos realizados por el candidato.
     *
     * @param cantidadAccesos cantidad de accesos
     */
    public void setCantidadAccesos(int cantidadAccesos) {
        this.cantidadAccesos = cantidadAccesos;
    }
}