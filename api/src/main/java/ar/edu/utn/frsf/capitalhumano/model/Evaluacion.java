package ar.edu.utn.frsf.capitalhumano.model;

import java.util.Date;

/**
 * Representa la instancia de evaluacion asignada a un {@link Candidato} para un
 * {@link Puesto} de una {@link Empresa}, vinculando su {@link Cuestionario}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Candidato
 * @see Puesto
 * @see Cuestionario
 */
public class Evaluacion {

    private int idEvaluacion;
    private Date fechaFinalizacion;
    private String estado;
    private Candidato candidato;
    private Puesto puesto;
    private Empresa empresa;
    private Cuestionario cuestionario;

    /**
     * Constructor por defecto de la entidad Evaluacion.
     */
    public Evaluacion() {
    }

    /**
     * Obtiene el identificador unico de la evaluacion.
     *
     * @return identificador numerico de la evaluacion
     */
    public int getIdEvaluacion() {
        return idEvaluacion;
    }

    /**
     * Establece el identificador unico de la evaluacion.
     *
     * @param idEvaluacion identificador numerico a asignar
     */
    public void setIdEvaluacion(int idEvaluacion) {
        this.idEvaluacion = idEvaluacion;
    }

    /**
     * Obtiene la fecha de finalizacion de la evaluacion.
     *
     * @return fecha de finalizacion o {@code null} si aun no finalizo
     */
    public Date getFechaFinalizacion() {
        return fechaFinalizacion;
    }

    /**
     * Establece la fecha de finalizacion de la evaluacion.
     *
     * @param fechaFinalizacion fecha de finalizacion a asignar
     */
    public void setFechaFinalizacion(Date fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }

    /**
     * Obtiene el estado actual de la evaluacion.
     *
     * @return estado de la evaluacion
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece el estado actual de la evaluacion.
     *
     * @param estado nuevo estado de la evaluacion
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Obtiene el candidato evaluado.
     *
     * @return instancia de {@link Candidato}
     */
    public Candidato getCandidato() {
        return candidato;
    }

    /**
     * Establece el candidato evaluado.
     *
     * @param candidato instancia de {@link Candidato} a asignar
     */
    public void setCandidato(Candidato candidato) {
        this.candidato = candidato;
    }

    /**
     * Obtiene el puesto para el cual se realiza la evaluacion.
     *
     * @return instancia de {@link Puesto}
     */
    public Puesto getPuesto() {
        return puesto;
    }

    /**
     * Establece el puesto para el cual se realiza la evaluacion.
     *
     * @param puesto instancia de {@link Puesto} a asignar
     */
    public void setPuesto(Puesto puesto) {
        this.puesto = puesto;
    }

    /**
     * Obtiene la empresa solicitante de la evaluacion.
     *
     * @return instancia de {@link Empresa}
     */
    public Empresa getEmpresa() {
        return empresa;
    }

    /**
     * Establece la empresa solicitante de la evaluacion.
     *
     * @param empresa instancia de {@link Empresa} a asignar
     */
    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    /**
     * Obtiene el cuestionario asociado a la evaluacion.
     *
     * @return instancia de {@link Cuestionario}
     */
    public Cuestionario getCuestionario() {
        return cuestionario;
    }

    /**
     * Establece el cuestionario asociado a la evaluacion.
     *
     * @param c instancia de {@link Cuestionario} a asignar
     */
    public void setCuestionario(Cuestionario c) {
        this.cuestionario = c;
    }
}