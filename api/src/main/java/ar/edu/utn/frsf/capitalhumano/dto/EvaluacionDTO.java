package ar.edu.utn.frsf.capitalhumano.dto;

/**
 * Objeto de transferencia de datos que representa una evaluacion de un candidato
 * para su seleccion en la emision del orden de merito (CU028).
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 */
public class EvaluacionDTO {

    private int idEvaluacion;
    private int nroCandidato;
    private String apellidoCandidato;
    private String nombreCandidato;
    private String tipoDocumento;
    private String nroDocumento;
    private String estado;
    private String fechaFinalizacion;

    /**
     * Constructor por defecto de EvaluacionDTO.
     */
    public EvaluacionDTO() {
    }

    /**
     * Obtiene el identificador de la evaluacion.
     *
     * @return identificador de la evaluacion
     */
    public int getIdEvaluacion() {
        return idEvaluacion;
    }

    /**
     * Establece el identificador de la evaluacion.
     *
     * @param idEvaluacion identificador de la evaluacion
     */
    public void setIdEvaluacion(int idEvaluacion) {
        this.idEvaluacion = idEvaluacion;
    }

    /**
     * Obtiene el numero del candidato evaluado.
     *
     * @return numero de candidato
     */
    public int getNroCandidato() {
        return nroCandidato;
    }

    /**
     * Establece el numero del candidato evaluado.
     *
     * @param nroCandidato numero de candidato
     */
    public void setNroCandidato(int nroCandidato) {
        this.nroCandidato = nroCandidato;
    }

    /**
     * Obtiene el apellido del candidato.
     *
     * @return apellido del candidato
     */
    public String getApellidoCandidato() {
        return apellidoCandidato;
    }

    /**
     * Establece el apellido del candidato.
     *
     * @param apellidoCandidato apellido del candidato
     */
    public void setApellidoCandidato(String apellidoCandidato) {
        this.apellidoCandidato = apellidoCandidato;
    }

    /**
     * Obtiene el nombre del candidato.
     *
     * @return nombre del candidato
     */
    public String getNombreCandidato() {
        return nombreCandidato;
    }

    /**
     * Establece el nombre del candidato.
     *
     * @param nombreCandidato nombre del candidato
     */
    public void setNombreCandidato(String nombreCandidato) {
        this.nombreCandidato = nombreCandidato;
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
     * Obtiene el estado de la evaluacion/cuestionario.
     *
     * @return estado actual
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece el estado de la evaluacion/cuestionario.
     *
     * @param estado estado actual
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Obtiene la fecha de finalizacion formateada.
     *
     * @return fecha de finalizacion o {@code null}
     */
    public String getFechaFinalizacion() {
        return fechaFinalizacion;
    }

    /**
     * Establece la fecha de finalizacion formateada.
     *
     * @param fechaFinalizacion fecha de finalizacion
     */
    public void setFechaFinalizacion(String fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }
}